plugins {
  id("net.fabricmc.fabric-loom") version "1.16-SNAPSHOT"
  id("maven-publish")
}

val mod_version: String by project
val group_id: String by project
val mod_id: String by project
val archives_base_name: String by project
val minecraft_version: String by project
val loader_version: String by project
val fabric_version: String by project
val roundalib_version: String by project
val mod_menu_version: String by project

version = mod_version
group = group_id

base {
  archivesName = archives_base_name
}

loom {
  mods {
    create(mod_id) {
      sourceSet(sourceSets["main"])
    }
  }
}

repositories {
  mavenCentral()
  maven("https://maven.fabricmc.net/")
  mavenLocal()
}

dependencies {
  minecraft("com.mojang:minecraft:${minecraft_version}")
  implementation("net.fabricmc:fabric-loader:${loader_version}")
  implementation("net.fabricmc.fabric-api:fabric-api:${fabric_version}")

  // RoundaLib modules — resolved via composite build (../mc-fabric-roundalib)
  // include() nests them as Jar-in-Jar so users only need to install one mod.
  implementation("me.roundaround:roundalib-core:${roundalib_version}")
  implementation("me.roundaround:roundalib-gui:${roundalib_version}")
  implementation("me.roundaround:roundalib-config:${roundalib_version}")
  implementation("me.roundaround:roundalib-config-gui:${roundalib_version}")
  implementation("me.roundaround:roundalib-network:${roundalib_version}")
  implementation("me.roundaround:roundalib-observables:${roundalib_version}")

  include("me.roundaround:roundalib-core:${roundalib_version}")
  include("me.roundaround:roundalib-gui:${roundalib_version}")
  include("me.roundaround:roundalib-config:${roundalib_version}")
  include("me.roundaround:roundalib-config-gui:${roundalib_version}")
  include("me.roundaround:roundalib-network:${roundalib_version}")
  include("me.roundaround:roundalib-observables:${roundalib_version}")

  // ModMenu — compile-only, not required at runtime; pom is broken on Terraformers maven so use local jar
  compileOnly(files("libs/modmenu-${mod_menu_version}.jar"))
}

tasks.processResources {
  inputs.property("version", version)
  filteringCharset = "UTF-8"
  filesMatching("fabric.mod.json") {
    expand("version" to version)
  }
}

java {
  sourceCompatibility = JavaVersion.VERSION_25
  targetCompatibility = JavaVersion.VERSION_25
  withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
  options.encoding = "UTF-8"
  options.release.set(25)
}

tasks.jar {
  from("LICENSE") {
    rename { "${it}_${archives_base_name}" }
  }
}

publishing {
  publications {
    create<MavenPublication>("mavenJava") {
      artifactId = archives_base_name
      from(components["java"])
    }
  }
}
