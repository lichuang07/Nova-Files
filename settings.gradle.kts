pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io") {
            // v6.0：放行 libsu 与 Docxion（文档预览库）
            content {
                includeGroup("com.github.topjohnwu.libsu")
                includeGroup("com.github.MJrFusion")
            }
        }
    }
}

rootProject.name = "NovaFiles"
include(":app")
