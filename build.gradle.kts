import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.jvm.toolchain.JavaToolchainService

plugins {
    java
    id("com.gradleup.shadow") version "9.4.1"
    id("xyz.jpenilla.run-paper") version "3.0.2"
    id("xyz.jpenilla.run-waterfall") version "3.0.2"
    id("xyz.jpenilla.run-velocity") version "3.0.2"
    `maven-publish`
}

// Add -SNAPSHOT at the end so the stable versions won't see this as an update
val LoginToVersion = "4.2.1-SNAPSHOT"

val javaVersion = JavaVersion.VERSION_17

allprojects {
    group = "com.github.yager400.loginto"
    version = LoginToVersion
}

subprojects {
    apply(plugin = "java")
    apply(plugin = "maven-publish")

    java {
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
    }

    dependencies {
        implementation("com.google.zxing:core:3.5.3")
        implementation("com.warrenstrange:googleauth:1.5.0")
        implementation("com.github.Yager400:MinecraftUpdateChecker:1.0.0")
    }

    tasks.withType<ProcessResources>().configureEach {
        val ver = project.version.toString()
        inputs.property("version", ver)
        filesMatching("**/*.*") {
            expand("version" to ver)
        }
    }
}

dependencies {
    implementation(project(":api"))
    implementation(project(":common", "shadow"))
    implementation(project(":bukkit", "shadow"))
    implementation(project(":bungeecord", "shadow"))
    implementation(project(":velocity", "shadow"))
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("**/*.*") {
        expand("version" to project.version)
    }
}

tasks {
    jar { enabled = false }
    
    shadowJar {
        archiveBaseName.set("LoginTo")
        archiveVersion.set(LoginToVersion)
        archiveClassifier.set("")

        relocate("net.byteflux.libby", "com.github.yager400.loginto.libs.libby")
        relocate("org.mindrot.jbcrypt", "com.github.yager400.loginto.libs.jbcrypt")
        relocate("org.bstats", "com.github.yager400.loginto.libs.bstats")
        relocate("com.zaxxer.hikari", "com.github.yager400.loginto.libs.hikari")
        relocate("com.mysql", "com.github.yager400.loginto.libs.mysql")
        relocate("com.google.zxing", "com.github.yager400.loginto.libs.zxing")
        relocate("com.warrenstrange.googleauth", "com.github.yager400.loginto.libs.googleauth")
        relocate("org.codehaus.plexus.util", "com.github.yager400.loginto.libs.plexus.util")
        relocate("org.apache", "com.github.yager400.loginto.libs.apache")
        relocate("com.github.yager400.minecraftupdatechecker", "com.github.yager400.loginto.libs.minecraftupdatechecker")
        relocate("org.bouncycastle", "com.github.yager400.loginto.libs.bouncycastle")
        exclude("mozilla/**")

        dependsOn(processResources)
    }

    build {
        dependsOn(shadowJar)
    }

}

tasks {
    runServer {
        minecraftVersion("26.4")
        runDirectory(file("run-paper"))
        val toolchains = project.extensions.getByType<JavaToolchainService>()
        javaLauncher.set(
            toolchains.launcherFor {
                languageVersion.set(JavaLanguageVersion.of(25))
            }
        )
    }
    runPaper.folia.registerTask {
        runDirectory(file("run-folia"))
        minecraftVersion("26.1.2")
        val toolchains = project.extensions.getByType<JavaToolchainService>()
        javaLauncher.set(
            toolchains.launcherFor {
                languageVersion.set(JavaLanguageVersion.of(25))
            }
        )
    }
    runWaterfall {
        waterfallVersion("1.21")
        runDirectory(file("run-waterfall"))
    }
    runVelocity {
        velocityVersion("4.1.0")
        runDirectory(file("run-velocity"))
        val toolchains = project.extensions.getByType<JavaToolchainService>()
        javaLauncher.set(
            toolchains.launcherFor {
                languageVersion.set(JavaLanguageVersion.of(25))
            }
        )
    }
}