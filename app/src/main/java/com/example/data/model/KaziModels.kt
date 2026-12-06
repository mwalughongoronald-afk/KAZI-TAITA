package com.example.data.model

enum class PostType(val value: String, val labelSwahili: String, val labelEnglish: String) {
    FUNDI_REQUEST("FUNDI_REQUEST", "Natafuta Fundi", "Need a Worker"),
    WORKER_OFFER("WORKER_OFFER", "Natafuta Kazi", "Looking for Work");

    companion object {
        fun fromValue(value: String): PostType =
            entries.firstOrNull { it.value == value } ?: FUNDI_REQUEST
    }
}

enum class TaitaTown(val displayName: String) {
    VOI("Voi"),
    WUNDANYI("Wundanyi"),
    MWATATE("Mwatate"),
    TAVETA("Taveta");

    companion object {
        val allNames: List<String> = entries.map { it.displayName }
    }
}

object WorkCategories {
    val workerSkills = listOf(
        "Mama Fua",
        "Fundi Maji",
        "Fundi Umeme",
        "Kubeba Mizigo",
        "Kuosha Gari",
        "Kufua",
        "Shamba"
    )

    val fundiQuickJobs = listOf(
        "Fundi Maji",
        "Fundi Umeme",
        "Mama Fua",
        "Fundi Ujenzi",
        "Kubeba Mizigo",
        "Kuosha Gari",
        "Shamba",
        "Fundi Seremala"
    )
}
