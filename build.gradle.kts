plugins {
    java
    `maven-publish`
}

group = "dev.lu15"
version = "0.3.0-SNAPSHOT"

var minestomCommit = "2026.08.28-26.2"

// -----------------------------------------------------------------------
// Repositories
// -----------------------------------------------------------------------

repositories {
    mavenCentral()
}

dependencies {
    // --- Minestom ---
    // Matches the lobby in WorldOfKingdoms (gradle/libs.versions.toml).
    // Check https://github.com/Minestom/Minestom/releases for the newest.
    compileOnly("net.minestom:minestom:$minestomCommit")
    // Maven Central Minestom only has slf4j at runtime; the jitpack build exposed it.
    compileOnly("org.slf4j:slf4j-api:2.0.17")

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
