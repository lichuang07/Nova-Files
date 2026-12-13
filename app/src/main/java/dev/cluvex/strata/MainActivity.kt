package dev.cluvex.strata

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.cluvex.strata.core.data.SettingsRepository
import dev.cluvex.strata.core.data.StrataSettings
import dev.cluvex.strata.core.i18n.L10n
import dev.cluvex.strata.core.sound.UiSounds
import dev.cluvex.strata.core.util.Haptics
import dev.cluvex.strata.core.util.Formatters
import dev.cluvex.strata.feature.pdf.ReaderSource
import dev.cluvex.strata.ui.AppShell
import dev.cluvex.strata.ui.LocalSettings
import dev.cluvex.strata.ui.LocalUiDensity
import dev.cluvex.strata.ui.i18n.AndroidStrings
import dev.cluvex.strata.ui.i18n.AppLocales
import dev.cluvex.strata.ui.security.AppLock
import dev.cluvex.strata.ui.security.AppLockGate
import dev.cluvex.strata.ui.security.DeviceAuth
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import dev.cluvex.strata.ui.theme.StrataTheme

class MainActivity : FragmentActivity() {

    companion object {
        const val EXTRA_PATH = "path"
        const val EXTRA_PATH_OTHER = "path2"
    }

    private fun incomingPdf(intent: Intent?): ReaderSource? {
        if (intent?.action != Intent.ACTION_VIEW) return null
        val uri = intent.data ?: return null
        val type = intent.type ?: runCatching { contentResolver.getType(uri) }.getOrNull()
        val named = uri.lastPathSegment?.endsWith(".pdf", ignoreCase = true) == true
        if (type != "application/pdf" && !named) return null
        return when (uri.scheme) {
            "file" -> uri.path?.let { ReaderSource(it, null) }
            "content" -> ReaderSource(null, uri.toString())
            else -> null
        }
    }

    private fun incomingFile(intent: Intent?): Uri? {
        if (intent?.action != Intent.ACTION_VIEW) return null
        return intent.data?.takeIf { it.scheme == "file" || it.scheme == "content" }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocales.wrap(newBase))
    }

    @Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
    override fun startActivityForResult(intent: Intent, requestCode: Int, options: Bundle?) {
        AppLock.leavingForResult()
        super.startActivityForResult(intent, requestCode, options)
    }

    private fun applySecurity(appLock: Boolean) {
        if (Build.VERSION.SDK_INT >= 33) setRecentsScreenshotEnabled(!appLock)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        DeviceAuth.attach(this)
        Formatters.locale = resources.configuration.locales[0]
        L10n.source = AndroidStrings(applicationContext.createConfigurationContext(resources.configuration))

        val settingsRepo = SettingsRepository(applicationContext)
        // v4.0：先做一次性外观迁移，确保升级用户也能看到 Nova 浅色蓝青新外观
        runBlocking { settingsRepo.migrateNovaV4() }
        // v5.0：一次性工具栏迁移，把旧版常驻的一大排按钮收进「更多」菜单
        runBlocking { settingsRepo.migrateNovaV5() }
        // v5.7：一次性迁移，默认视图改为网格（每行 4 个）
        runBlocking { settingsRepo.migrateNovaV57() }
        // v5.9：一次性迁移，把「粘贴」提到浏览态底栏一级
        runBlocking { settingsRepo.migrateNovaV59() }
        val startPath = if (BuildConfig.DEBUG) intent?.getStringExtra(EXTRA_PATH) else null
        val startPath2 = if (BuildConfig.DEBUG) intent?.getStringExtra(EXTRA_PATH_OTHER) else null

        val settingsFlow = settingsRepo.settings.catch { emit(StrataSettings()) }
        val initial = runBlocking { withTimeoutOrNull(500) { settingsFlow.first() } } ?: StrataSettings()
        if (initial.security.secureScreen) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        AppLock.apply(initial.security)
        applySecurity(initial.security.appLock)
        Formatters.solarHijri = initial.list.persianCalendar
        UiSounds.enabled = initial.appearance.sounds
        UiSounds.inSilent = initial.appearance.soundsInSilent
        Haptics.enabled = initial.appearance.haptics
        val incoming = incomingPdf(intent)
        val incomingFile = if (incoming == null && savedInstanceState == null) incomingFile(intent) else null
        setContent {
            val settings by settingsFlow.collectAsStateWithLifecycle(initialValue = initial)
            val sounds = settings.appearance.sounds
            LaunchedEffect(sounds) { UiSounds.enabled = sounds }
            val inSilent = settings.appearance.soundsInSilent
            LaunchedEffect(inSilent) { UiSounds.inSilent = inSilent }
            val haptics = settings.appearance.haptics
            LaunchedEffect(haptics) { Haptics.enabled = haptics }
            val secure = settings.security.secureScreen
            LaunchedEffect(secure) {
                if (secure) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE) else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
            val security = settings.security
            LaunchedEffect(security) {
                AppLock.apply(security)
                applySecurity(security.appLock)
            }
            Formatters.solarHijri = settings.list.persianCalendar
            val scope = rememberCoroutineScope()
            StrataTheme(appearance = settings.appearance) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    CompositionLocalProvider(LocalUiDensity provides settings.uiDensity, LocalSettings provides settings) {
                        AppLockGate(onTurnOff = { scope.launch { settingsRepo.editSecurity { it.copy(appLock = false) } } }) {
                            AppShell(
                                settings = settings,
                                settingsRepo = settingsRepo,
                                startPath = startPath,
                                startPathOther = startPath2,
                                incoming = incoming,
                                incomingFile = incomingFile,
                                onIncomingDone = { finish() },
                            )
                        }
                    }
                }
            }
        }
    }
}
