package com.manmeet.unifiedstream

import android.content.Context
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin
import com.lagradost.cloudstream3.plugins.Plugin

@CloudstreamPlugin
class UnifiedStreamPlugin : Plugin() {
    override fun load(context: Context) {
        registerMainAPI(UnifiedStreamProvider())
        CineStreamRegistrar.register(this, context)
    }
}
