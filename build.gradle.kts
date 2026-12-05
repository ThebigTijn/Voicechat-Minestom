plugins {
    java
    `maven-publish`
}

group = providers.gradleProperty("group").getOrElse("dev.lu15")
version = providers.gradleProperty("version").getOrElse("0.2.0-SNAPSHOT")

val minestomVersion = "2026.12.05a-26.2"

repositories {
    mavenCentral()
}

dependencies {
    compileOnly("net.minestom:minestom:$minestomVersion")
    compileOnly("org.slf4j:slf4j-api:2.0.20")

    implementation("io.github.jaredmdobson:concentus:1.0.2")

    testImplementation("net.minestom:minestom:$minestomVersion")
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
    withSourcesJar()
    withJavadocJar()
}

tasks.test {
    useJUnitPlatform()
}

if (file("testserver.gradle.kts").exists()) apply(from = "testserver.gradle.kts")

publishing {
    publications {
        create<MavenPublication>("maven") {
            artifactId = "Voicechat-Minestom"
            from(components["java"])
            pom {
                name = "simple-voice-chat-minestom"
                description = "Minestom port of Simple Voice Chat"
                url = "https://github.com/LooFifteen/simple-voice-chat-minestom"
                licenses {
                    license {
                        name = "MIT License"
                        url = "https://opensource.org/licenses/MIT"
                    }
                }
            }
        }
    }
    repositories {
        maven {
            val releasesUrl = "https://repo.hypera.dev/releases/"
            val snapshotsUrl = "https://repo.hypera.dev/snapshots/"
            url = uri(if (version.toString().endsWith("-SNAPSHOT")) snapshotsUrl else releasesUrl)
            credentials {
                username = System.getenv("HYPERA_USERNAME")
                password = System.getenv("HYPERA_TOKEN")
            }
        }
    }
}
