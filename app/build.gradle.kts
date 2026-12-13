import java.util.Properties

// Chave da API Spoonacular: lida de local.properties (ficheiro ignorado pelo git).
// Sem chave, a app usa receitas de exemplo.
val propriedadesLocais = Properties().apply {
    val ficheiro = rootProject.file("local.properties")
    if (ficheiro.exists()) ficheiro.inputStream().use { load(it) }
}
val chaveSpoonacular: String = propriedadesLocais.getProperty("SPOONACULAR_API_KEY", "")

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "pt.ubi.di.pdm.projetofinal"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "pt.ubi.di.pdm.projetofinal"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "SPOONACULAR_API_KEY", "\"$chaveSpoonacular\"")
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.credentials)
    implementation(libs.credentials.play.services.auth)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.database)
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.storage)
    implementation(libs.googleid)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    implementation("androidx.camera:camera-core:1.4.2")
    implementation("androidx.camera:camera-camera2:1.4.2")
    implementation("androidx.camera:camera-lifecycle:1.4.2")
    implementation("androidx.camera:camera-view:1.4.2")
    implementation("com.google.mlkit:barcode-scanning:17.3.0")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    // Alertas de validade em background (WorkManager)
    implementation("androidx.work:work-runtime:2.10.0")
    // Receitas (Spoonacular), imagens e JSON
    implementation("com.google.code.gson:gson:2.11.0")
    implementation("com.github.bumptech.glide:glide:4.16.0")
    // Reconhecer alimentos pela imagem (ML Kit Image Labeling)
    implementation("com.google.mlkit:image-labeling:17.0.9")

}