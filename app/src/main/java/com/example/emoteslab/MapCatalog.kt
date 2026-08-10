package com.example.emoteslab

object MapCatalog {

    data class Location(
        val imageRes: Int,
        val titleRes: Int
    )

    data class MapEntry(
        val id: String,
        val imageRes: Int,
        val titleRes: Int,
        val locations: List<Location>
    )

    const val ID_NEXTERRA = "nexterra"
    const val ID_ALPINE = "alpine"
    const val ID_PURGATORY = "purgatory"
    const val ID_BERMUDA = "bermuda"
    const val ID_BERMUDA_REMASTERED = "bermuda_remastered"
    const val ID_KALAHARI = "kalahari"

    val all: List<MapEntry> = listOf(
        MapEntry(
            ID_NEXTERRA,
            R.drawable.img_map_nexterra,
            R.string.map_nexterra,
            listOf(
                Location(R.drawable.img_map_nexterra_intellect_centre, R.string.loc_intellect_centre),
                Location(R.drawable.img_map_nexterra_twin_bridge, R.string.loc_twin_bridge),
                Location(R.drawable.img_map_nexterra_mortar_ruins, R.string.loc_mortar_ruins),
                Location(R.drawable.img_map_nexterra_turbine, R.string.loc_turbine),
                Location(R.drawable.img_map_nexterra_farmtopia, R.string.loc_farmtopia),
                Location(R.drawable.img_map_nexterra_zipway, R.string.loc_zipway),
                Location(R.drawable.img_map_nexterra_rust_town, R.string.loc_rust_town),
                Location(R.drawable.img_map_nexterra_grav_labs, R.string.loc_grav_labs),
                Location(R.drawable.img_map_nexterra_deca_square, R.string.loc_deca_square)
            )
        ),
        MapEntry(
            ID_ALPINE,
            R.drawable.img_map_alpine,
            R.string.map_alpine,
            listOf(
                Location(R.drawable.img_map_alpine_dock, R.string.loc_alpine_dock),
                Location(R.drawable.img_map_alpine_fusion, R.string.loc_alpine_fusion),
                Location(R.drawable.img_map_alpine_river_mouth, R.string.loc_alpine_river_mouth),
                Location(R.drawable.img_map_alpine_snowfall, R.string.loc_alpine_snowfall),
                Location(R.drawable.img_map_alpine_vantage, R.string.loc_alpine_vantage)
            )
        ),
        MapEntry(
            ID_PURGATORY,
            R.drawable.img_map_purgatory,
            R.string.map_purgatory,
            listOf(
                Location(R.drawable.img_map_purgatory_central, R.string.loc_purgatory_central),
                Location(R.drawable.img_map_purgatory_forge, R.string.loc_purgatory_forge),
                Location(R.drawable.img_map_purgatory_golf_course, R.string.loc_purgatory_golf),
                Location(R.drawable.img_map_purgatory_moathouse, R.string.loc_purgatory_moathouse),
                Location(R.drawable.img_map_purgatory_mt_vilia, R.string.loc_purgatory_mt_vilia),
                Location(R.drawable.img_map_purgatory_ski_lodge, R.string.loc_purgatory_ski_lodge)
            )
        ),
        MapEntry(
            ID_BERMUDA,
            R.drawable.img_map_bermuda,
            R.string.map_bermuda,
            listOf(
                Location(R.drawable.img_map_bermuda_clock_tower, R.string.loc_bermuda_clock_tower),
                Location(R.drawable.img_map_bermuda_factory, R.string.loc_bermuda_factory),
                Location(R.drawable.img_map_bermuda_graveyard, R.string.loc_bermuda_graveyard),
                Location(R.drawable.img_map_bermuda_mars_electric, R.string.loc_bermuda_mars_electric),
                Location(R.drawable.img_map_bermuda_peak, R.string.loc_bermuda_peak),
                Location(R.drawable.img_map_bermuda_rim_nam_village, R.string.loc_bermuda_rim_nam),
                Location(R.drawable.img_map_barmuda_shipyard, R.string.loc_bermuda_shipyard)
            )
        ),
        MapEntry(
            ID_BERMUDA_REMASTERED,
            R.drawable.img_map_bermuda_remastered,
            R.string.map_bermuda_remastered,
            listOf(
                Location(R.drawable.img_map_bermuda_remasterd_hanger, R.string.loc_br_hanger),
                Location(R.drawable.img_map_bermuda_remasterd_mill, R.string.loc_br_mill),
                Location(R.drawable.img_map_bermuda_remasterd_nurek_dam, R.string.loc_br_nurek_dam),
                Location(R.drawable.img_map_bermuda_remasterd_observatory, R.string.loc_br_observatory),
                Location(R.drawable.img_map_bermuda_remastered_samurais_garden, R.string.loc_br_samurai),
                Location(R.drawable.img_map_bermuda_remastered_the_circuit, R.string.loc_br_circuit)
            )
        ),
        MapEntry(
            ID_KALAHARI,
            R.drawable.img_map_kalahari,
            R.string.map_kalahari,
            listOf(
                Location(R.drawable.img_map_kalahari_command_post, R.string.loc_kalahari_command),
                Location(R.drawable.img_map_kalahari_confinement, R.string.loc_kalahari_confinement),
                Location(R.drawable.img_map_kalahari_council_hall, R.string.loc_kalahari_council),
                Location(R.drawable.img_map_kalahari_mammoth, R.string.loc_kalahari_mammoth),
                Location(R.drawable.img_map_kalahari_refinery, R.string.loc_kalahari_refinery),
                Location(R.drawable.img_map_kalahari_santa_catarina, R.string.loc_kalahari_santa),
                Location(R.drawable.img_map_kalahari_shrines, R.string.loc_kalahari_shrines)
            )
        )
    )

    fun byId(id: String): MapEntry? = all.firstOrNull { it.id == id }
}
