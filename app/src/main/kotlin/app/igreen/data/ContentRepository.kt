package app.igreen.data

import android.content.res.AssetManager
import app.igreen.core.content.ContentLoader
import app.igreen.core.content.Level
import app.igreen.core.placement.PlacementItem

class ContentRepository(private val assets: AssetManager) {
    private val cache = mutableMapOf<Int, Level>()

    fun levelCount(): Int = assets.list("content")!!.count { it.startsWith("level") }

    fun level(n: Int): Level = cache.getOrPut(n) {
        ContentLoader.parseLevel(assets.open("content/level$n.json").bufferedReader().use { it.readText() })
    }

    fun placementItems(): List<PlacementItem> =
        ContentLoader.parsePlacement(assets.open("content/placement.json").bufferedReader().use { it.readText() })
}
