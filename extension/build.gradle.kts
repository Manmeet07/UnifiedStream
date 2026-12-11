version = 1

fun buildConfigValue(key: String): String =
    providers.gradleProperty(key)
        .orElse(providers.environmentVariable(key))
        .getOrElse("")
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")

android {
    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "SIMKL_API", "\"\${buildConfigValue("SIMKL_API")}\"")
        buildConfigField("String", "TMDB_KEY", "\"\${buildConfigValue("TMDB_KEY")}\"")
        buildConfigField("String", "CASTLE_KEY", "\"\${buildConfigValue("CASTLE_KEY")}\"")
        buildConfigField("String", "MOVIEBLAST_TOKEN", "\"\${buildConfigValue("MOVIEBLAST_TOKEN")}\"")
        buildConfigField("String", "MOVIEBLAST_API", "\"\${buildConfigValue("MOVIEBLAST_API")}\"")
        buildConfigField("String", "MOVIEBLAST_KEY", "\"\${buildConfigValue("MOVIEBLAST_KEY")}\"")
    }

    sourceSets {
        getByName("main") {
            java.srcDir("../vendor/CSX/CineStream/src/main/kotlin")
            java.exclude("com/megix/CineStream.kt")
            manifest.srcFile("../vendor/CSX/CineStream/src/main/AndroidManifest.xml")
        }
    }
}

cloudstream {
    language = "en"
    description = "UnifiedStream: CineStream metadata, discovery and playback with a unified provider framework."
    authors = listOf("Manmeet Singh", "megix")
    status = 1
    tvTypes = listOf("Movie", "TvSeries", "Anime", "AsianDrama", "Torrent")
    iconUrl = "https://github.com/SaurabhKaperwan/CSX/raw/refs/heads/master/CineStream/icon.png"
}
