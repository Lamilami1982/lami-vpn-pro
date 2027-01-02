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
        ivy {
            url = uri("https://github.com/heiher/hev-socks5-tunnel/releases/download/")
            patternLayout {
                artifact("[revision]/[module]-[revision].[ext]")
            }
            metadataSources {
                artifact()
            }
        }
        mavenCentral()
    }
}

rootProject.name = "LamiVpnPro"
include(":app")
