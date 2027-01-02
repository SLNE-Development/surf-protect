import dev.slne.surf.api.gradle.util.registerRequired
import dev.slne.surf.api.gradle.util.registerSoft

plugins {
    id("dev.slne.surf.api.gradle.paper-plugin")
}

surfPaperPluginApi {
    mainClass("dev.slne.surf.protect.paper.PaperMain")
    foliaSupported(true)
    generateLibraryLoader(true)

    authors.addAll("Ammo", "twisti", "red")

    serverDependencies {
        registerRequired("surf-core-paper")
        registerRequired("WorldGuard")
        registerRequired("LuckPerms")
        registerSoft("surf-hud-paper")
    }
}

dependencies {
    // Newer than the Paper API that the surf-api plugin adds (26.3), which has no brittle ice
    compileOnly(libs.paper.api)
    compileOnly(libs.com.sk89q.worldguard.worldguard.bukkit) {
        isTransitive = true
        exclude("com.google.guava", "guava")
        exclude("com.google.code.gson", "gson")
        exclude("it.unimi.dsi", "fastutil")
    }
    compileOnly(libs.surf.core.api.paper)
    paperLibrary("pl.allegro.finance:tradukisto:4.3.3")
    compileOnly("dev.slne.surf.hud:surf-hud-api:1.0.1")
    compileOnly("net.luckperms:api:5.5")

    testImplementation(libs.surf.core.i18n)
    testImplementation(kotlin("test"))
}

sourceSets.test {
    // TranslationFilesTest needs surf-api (snakeyaml, adventure), which is compileOnly here
    runtimeClasspath += sourceSets.main.get().compileClasspath
}

tasks.test {
    useJUnitPlatform()
}

group = "dev.slne.surf.protect"
version = findProperty("version") as String
