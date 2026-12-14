// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    // Pertemuan 2: plugin untuk modul :shared (KMP) dan :desktopApp (Compose Desktop)
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.android.kotlin.multiplatform.library) apply false
    alias(libs.plugins.compose.multiplatform) apply false
    // Pertemuan 4: Hilt + KSP
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
    // Pertemuan 5: Apollo Kotlin (GraphQL)
    alias(libs.plugins.apollo) apply false
}