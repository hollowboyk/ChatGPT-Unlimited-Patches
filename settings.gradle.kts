rootProject.name = "ChatGPT-Unlimited-Patches"

pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/MorpheApp/registry")

            // Empty GitHub Actions secrets are empty strings, not null.
            // Ignore blanks so the standard GITHUB_TOKEN fallback still works.
            val packageUser = providers.gradleProperty("gpr.user").orNull
                ?.takeIf { it.isNotBlank() }
                ?: System.getenv("MORPHE_GPR_USER")?.takeIf { it.isNotBlank() }
                ?: System.getenv("GITHUB_ACTOR")?.takeIf { it.isNotBlank() }

            val packageToken = providers.gradleProperty("gpr.key").orNull
                ?.takeIf { it.isNotBlank() }
                ?: System.getenv("MORPHE_GPR_TOKEN")?.takeIf { it.isNotBlank() }
                ?: System.getenv("GITHUB_TOKEN")?.takeIf { it.isNotBlank() }

            credentials {
                username = packageUser
                password = packageToken
            }
        }
        maven { url = uri("https://jitpack.io") }
    }
}

plugins {
    id("app.morphe.patches") version "2.1.2"
}

configure<app.morphe.patches.gradle.SettingsExtension> {
    extensions {
        proguardFiles(rootProject.projectDir.resolve("extensions/proguard-rules.pro").toString())
    }
}
