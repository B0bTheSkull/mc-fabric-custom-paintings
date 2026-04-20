pluginManagement {
  repositories {
    gradlePluginPortal()
    maven("https://maven.fabricmc.net/")
    mavenLocal()
  }
}

includeBuild("../mc-fabric-roundalib") {
  dependencySubstitution {
    substitute(module("me.roundaround:roundalib-core")).using(project(":core"))
    substitute(module("me.roundaround:roundalib-gui")).using(project(":gui"))
    substitute(module("me.roundaround:roundalib-config")).using(project(":config"))
    substitute(module("me.roundaround:roundalib-config-gui")).using(project(":config-gui"))
    substitute(module("me.roundaround:roundalib-network")).using(project(":network"))
    substitute(module("me.roundaround:roundalib-observables")).using(project(":observables"))
  }
}
