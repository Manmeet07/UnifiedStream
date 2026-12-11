package com.manmeet.unifiedstream

import android.content.Context
import com.lagradost.cloudstream3.CloudStreamApp.Companion.getKey
import com.lagradost.cloudstream3.MainActivity
import com.lagradost.cloudstream3.plugins.Plugin
import com.megix.*
import com.megix.settings.Settings
import kotlinx.coroutines.runBlocking

/**
 * Registers the CineStream APIs and extractors inside the single UnifiedStream package.
 * The upstream CineStream plugin entry point is excluded to avoid a second plugin class.
 */
object CineStreamRegistrar {
    fun register(plugin: Plugin, context: Context) {
        runBlocking { init() }
        Settings.initSeenProviders()

        if (getKey<Boolean>(Settings.PROVIDER_CINESTREAM) ?: true) {
            plugin.registerMainAPI(CineStreamProvider())
        }
        if (BuildConfig.SIMKL_API.isNotBlank() && (getKey<Boolean>(Settings.PROVIDER_SIMKL) ?: true)) {
            plugin.registerMainAPI(CineSimklProvider())
        }
        if (BuildConfig.TMDB_KEY.isNotBlank() && (getKey<Boolean>(Settings.PROVIDER_TMDB) ?: true)) {
            plugin.registerMainAPI(CineTmdbProvider())
        }

        plugin.registerExtractorAPI(HubCloud())
        plugin.registerExtractorAPI(VCloud())
        plugin.registerExtractorAPI(GDLink())
        plugin.registerExtractorAPI(GDFlixApp())
        plugin.registerExtractorAPI(GdFlix1())
        plugin.registerExtractorAPI(GdFlix2())
        plugin.registerExtractorAPI(GDFlixNet())
        plugin.registerExtractorAPI(GDFlix())
        plugin.registerExtractorAPI(fastdlserver())
        plugin.registerExtractorAPI(Hubdrive())
        plugin.registerExtractorAPI(Driveseed())
        plugin.registerExtractorAPI(Driveleech())
        plugin.registerExtractorAPI(Howblogs())
        plugin.registerExtractorAPI(Wootly())
        plugin.registerExtractorAPI(Gofile())
        plugin.registerExtractorAPI(Videostr())
        plugin.registerExtractorAPI(Streameeeeee())
        plugin.registerExtractorAPI(PpzjYoutube())
        plugin.registerExtractorAPI(Asianload())
        plugin.registerExtractorAPI(Embedload())
        plugin.registerExtractorAPI(FlixCloud())
        plugin.registerExtractorAPI(VibePlayer())
        plugin.registerExtractorAPI(Bibiemb())
        plugin.registerExtractorAPI(Vivibebe())
        plugin.registerExtractorAPI(Playmogo())
        plugin.registerExtractorAPI(Otakuvid())
        plugin.registerExtractorAPI(Otakuhg())
        plugin.registerExtractorAPI(MegaPlay())
        plugin.registerExtractorAPI(Vidtube())
        plugin.registerExtractorAPI(Vidwish())
        plugin.registerExtractorAPI(Modiplay())
        plugin.registerExtractorAPI(Iqsmartgames())
        plugin.registerExtractorAPI(Minochinos())
        plugin.registerExtractorAPI(Hblinks())
        plugin.registerExtractorAPI(HdStream4u())
        plugin.registerExtractorAPI(Hubstream())

        plugin.openSettings = { ctx: Context ->
            Settings.showSettingsDialog(ctx) {
                MainActivity.reloadHomeEvent.invoke(true)
            }
        }
    }
}
