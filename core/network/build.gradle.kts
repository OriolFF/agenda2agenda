plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.uriolus.agenda2agenda.core.network"
    compileSdk {
        version = release(36) { minorApiLevel = 1 }
    }

    defaultConfig {
        minSdk = 28
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(project(":core:domain"))
    
    // Ktor
    api(libs.ktor.client.core)
    api(libs.ktor.client.android)
    api(libs.ktor.client.content.negotiation)
    api(libs.ktor.serialization.kotlinx.json)
    
    // Ksoup
    implementation(libs.ksoup)
    
    // OpenAI Client
    api(libs.openai.client)
    
    // Serialization
    api(libs.kotlinx.serialization.json)
    
    // Koin
    implementation(libs.koin.android)
}
