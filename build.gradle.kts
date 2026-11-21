buildscript {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:9.1.1")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.2.10")
        classpath("com.google.devtools.ksp:com.google.devtools.ksp.gradle.plugin:2.2.10-2.0.2")
        classpath("com.google.dagger:hilt-android-gradle-plugin:2.60.1")
        classpath("com.google.gms:google-services:4.4.3")
    }
}

tasks.register("clean") {
    delete(rootProject.buildDir)
}
