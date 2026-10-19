package com.plantogether.domain

// Original general templates; no venue, weather, travel-time or live-price claims.
object Catalogue {
    private fun activity(
        id: String, title: String, description: String, minutes: Int, cents: Long,
        setting: Setting, intensity: Intensity, tags: Set<Interest>, category: Category,
        vararg steps: String, extraCategories: Set<Category> = emptySet()
    ) = ActivityTemplate(id, title, description, minutes, cents, setting, intensity,
        tags, extraCategories + category, category, steps.toList())

    val photographyWalk = activity("photo-walk", "Photography walk",
        "Photograph five interesting details on a familiar route. Use a phone you already have; no purchases needed.",
        45, 0, Setting.OUTDOORS, Intensity.LIGHT, setOf(Interest.PHOTOGRAPHY, Interest.OUTDOORS), Category.WALKING,
        "Choose a familiar nearby route that fits the time available.",
        "Walk together and photograph five details that catch your eye.",
        "Share your favourite photo and say what you noticed.")

    val demonstration = listOf(photographyWalk,
        activity("observation-game", "Observation challenge",
            "Take turns spotting colours, shapes and surprising details outside. All you need is your attention.",
            30, 0, Setting.OUTDOORS, Intensity.LIGHT, setOf(Interest.CREATIVITY, Interest.OUTDOORS, Interest.GAMES), Category.GAMES,
            "Pick a familiar nearby walking area and three things to look for.",
            "Take turns setting a small observation challenge as you walk.",
            "Compare your most unexpected finds.", extraCategories = setOf(Category.WALKING)),
        activity("sketch-walk", "Sketch walk",
            "Pause on a short walk to sketch one detail together. Bring paper and a pencil you already own.",
            40, 0, Setting.OUTDOORS, Intensity.LIGHT, setOf(Interest.CREATIVITY, Interest.OUTDOORS), Category.ART,
            "Bring existing paper and pencils; choose a short familiar route.",
            "Find a comfortable stopping place and sketch a detail for ten minutes.",
            "Show each other your sketches and walk back.", extraCategories = setOf(Category.WALKING)))

    // Begin with the representative activity; extend after the end-to-end flow builds.
    val all: List<ActivityTemplate> = listOf(photographyWalk)
}
