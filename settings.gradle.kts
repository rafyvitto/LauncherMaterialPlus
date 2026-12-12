pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        maven {
            url = uri("/data/data/com.itsaky.androidide/files/home/maven/localMvnRepository")
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven {
            url = uri("/data/data/com.itsaky.androidide/files/home/maven/localMvnRepository")
        }
    }
}

rootProject.name = "MotoFoldcher"
include(":app")
