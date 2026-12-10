package io.github.wifi_password_manager.navigation

import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
class DetailOnlyListDetailSceneStrategy<T : Any>(private val delegate: ListDetailSceneStrategy<T>) :
    SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        if (entries.lastOrNull()?.metadata?.containsKey(DETAIL_KEY) != true) return null
        return with(delegate) { calculateScene(entries) }
    }

    companion object {
        private const val DETAIL_KEY = "DetailOnlyListDetailSceneStrategy.detail"

        fun detailPane(sceneKey: Any = Unit): Map<String, Any> =
            ListDetailSceneStrategy.detailPane(sceneKey) + (DETAIL_KEY to true)

        fun extraPane(sceneKey: Any = Unit): Map<String, Any> =
            ListDetailSceneStrategy.extraPane(sceneKey) + (DETAIL_KEY to true)
    }
}
