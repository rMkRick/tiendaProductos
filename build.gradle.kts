plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.ksp) apply false  // corresponde al alias de TOML
    alias(libs.plugins.compose.compiler) apply false  // ✅ importante
    alias(libs.plugins.google.services) apply false
}
