package com.samarth.storyloomtv.data.assets

object SceneAssetMapper {
    private val sceneMap = mapOf(
        "dark_forest_night"   to "scene_horror_dark_forest",
        "abandoned_hospital"  to "scene_horror_hospital",
        "haunted_mansion"     to "scene_horror_mansion",
        "graveyard_fog"       to "scene_horror_graveyard",
        "dark_corridor"       to "scene_horror_corridor",
        "basement_dim"        to "scene_horror_hospital", // Hospital often has basements
        "storm_outside"       to "scene_horror_mansion", // Use mansion as exterior base
        "candlelit_room"      to "scene_horror_mansion",
        "shadow_figure"       to "scene_horror_corridor", 
        "empty_road_night"    to "scene_horror_dark_forest",
        "detective_office"    to "scene_horror_corridor",
        "crime_scene"         to "scene_horror_hospital"
    )

    fun getSceneDrawableName(sceneTag: String): String {
        return sceneMap[sceneTag] ?: "scene_horror_dark_forest"
    }
}
