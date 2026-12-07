pluginManagement {
    repositories {
        maven { url = uri("/home/appuser/m2") }
        google()
        mavenCentral()
    }
}
dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        maven { url = uri("/home/appuser/m2") }
        google()
        mavenCentral()
    }
}
rootProject.name = "Diary"
include(":app")
