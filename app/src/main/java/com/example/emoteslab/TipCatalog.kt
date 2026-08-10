package com.example.emoteslab

object TipCatalog {

    data class Tip(
        val titleRes: Int,
        val bodyRes: Int
    )

    val allTips: List<Tip> = listOf(
        Tip(R.string.tip_landing_point, R.string.tip_body_landing_point),
        Tip(R.string.landing_point_1, R.string.tip_body_get_device),
        Tip(R.string.landing_point_2, R.string.tip_body_military),
        Tip(R.string.landing_point_3, R.string.tip_body_safe),
        Tip(R.string.landing_point_4, R.string.tip_body_minimap),
        Tip(R.string.landing_point_5, R.string.tip_body_cover),
        Tip(R.string.landing_point_6, R.string.tip_body_vehicle)
    )

    fun beginners(): List<Tip> = allTips
    fun advance(): List<Tip> = allTips.drop(1)
    fun topPro(): List<Tip> = allTips.drop(2)
    fun tipsAndTricks(): List<Tip> = allTips
}

object RankCatalog {
    data class Rank(
        val imageRes: Int,
        val titleRes: Int,
        val descRes: Int
    )

    val all: List<Rank> = listOf(
        Rank(R.drawable.img_rank_bronze, R.string.rank_bronze_title, R.string.rank_bronze_desc),
        Rank(R.drawable.img_rank_silver, R.string.rank_silver_title, R.string.rank_silver_desc),
        Rank(R.drawable.img_rank_platinum, R.string.rank_platinum_title, R.string.rank_platinum_desc),
        Rank(R.drawable.img_rank_gold, R.string.rank_gold_title, R.string.rank_gold_desc),
        Rank(R.drawable.img_rank_diamond, R.string.rank_diamond_title, R.string.rank_diamond_desc),
        Rank(R.drawable.img_rank_heroic, R.string.rank_heroic_title, R.string.rank_heroic_desc)
    )
}
