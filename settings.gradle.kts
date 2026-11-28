rootProject.name = "Phone"
pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { setUrl("https://www.jitpack.io") }
        mavenLocal()
    }
}
// Shared library lives next to this repo (see REBRAND.md and ROADMAP.md).
if (!file("../commons").exists()) {
    throw GradleException("Missing ../commons. Clone it next to this repo: git clone https://github.com/n1th1n-19/commons ../commons")
}
includeBuild("../commons") {
    dependencySubstitution {
        substitute(module("org.daystack:commons")).using(project(":commons"))
    }
}
include(":app")
