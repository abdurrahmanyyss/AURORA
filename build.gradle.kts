buildscript {
    ext {
        composeBomVersion = "2024.07.00"
        hiltVersion = "2.48"
        roomVersion = "2.6.1"
        kotlinxCoroutinesVersion = "1.8.1"
        lifecycleVersion = "2.7.0"
        navigationVersion = "2.7.7"
    }
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("com.google.dagger:hilt-android-gradle-plugin:$hiltVersion")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.hilt) apply false
}