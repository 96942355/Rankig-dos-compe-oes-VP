buildscript {
    dependencies {
        classpath(libs.plugins.android.application)
        classpath(libs.plugins.kotlin.android)
        classpath(libs.plugins.kotlin.compose)
        classpath(libs.plugins.ksp)
        classpath(libs.plugins.google.services)
        classpath(libs.plugins.hilt)
    }
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}