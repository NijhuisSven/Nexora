import net.minecrell.pluginyml.paper.PaperPluginDescription

plugins {
    id("java")
    id("com.gradleup.shadow") version "9.3.0"
    id("io.freefair.lombok") version "9.1.0"
    id("de.eldoria.plugin-yml.paper") version "0.7.1"
}

group = "wtf.svnex"
version = "1.0"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

configurations.all {
    resolutionStrategy {
        force("com.google.code.gson:gson:2.10.1")
        force("com.google.guava:guava:32.1.3-jre")
        force("it.unimi.dsi:fastutil:8.5.12")
    }
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")

    implementation("org.jetbrains:annotations:24.0.0")

    implementation("io.github.revxrsal:lamp.common:4.0.0-rc.14")
    implementation("io.github.revxrsal:lamp.bukkit:4.0.0-rc.14")
    implementation("org.mongodb:mongodb-driver-reactivestreams:5.5.1")
    implementation("io.projectreactor:reactor-core:3.7.11")
    compileOnly("org.spongepowered:configurate-yaml:4.1.2")

    implementation("net.dv8tion:JDA:5.2.2") {
        exclude(module = "opus-java")
        exclude(module = "commons-collections4")
    }

    compileOnly("net.luckperms:api:5.4")
}

paper {
    name = "Nexora"
    version = project.version.toString()
    apiVersion = "1.21"
    main = "wtf.svnex.Nexora"
    authors = listOf("svnex")
    foliaSupported = true

    serverDependencies {
        register("LuckPerms") {
            load = PaperPluginDescription.RelativeLoadOrder.BEFORE
            required = true
        }
    }
}

tasks {
    shadowJar {
        archiveClassifier.set("")
        minimize {
            exclude(dependency("net.dv8tion:JDA:.*"))
        }
        relocate("net.dv8tion.jda", "wtf.svnex.libs.jda")
    }

    compileJava {
        options.release = 25
        options.compilerArgs.add("-parameters")
        options.isFork = true
    }
}
