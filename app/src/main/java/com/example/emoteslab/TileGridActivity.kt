package com.example.emoteslab

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.addsdemo.mysdk.utils.UtilsClass
import com.example.emoteslab.databinding.ActivityTileGridBinding

class TileGridActivity : BaseActivity() {

    private lateinit var binding: ActivityTileGridBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTileGridBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val catalog = intent.getStringExtra(EXTRA_CATALOG).orEmpty()
        binding.toolbar.tvToolbarTitle.text = titleFor(catalog)
        binding.toolbar.btnBack.setOnClickListener { finish() }

        val gap = resources.getDimensionPixelSize(R.dimen.home_grid_gap)
        // Same format as iEmotes: between-row list natives only (no sticky bottom).
        GridBuilder.fill(this, binding.containerGrid, itemsFor(catalog), gap, this, insertListAds = true)
    }

    private fun titleFor(catalog: String): String = getString(
        when (catalog) {
            CATALOG_EMOTES -> R.string.emotes_title
            CATALOG_WEAPONS -> R.string.weapons_tips_title
            CATALOG_CHARACTERS -> R.string.characters_tips_title
            CATALOG_VEHICLES -> R.string.vehicles_tips_title
            CATALOG_MAPS -> R.string.maps_title
            CATALOG_PARACHUTE -> R.string.parachute_tips_title
            CATALOG_PETS -> R.string.pets_tips_title
            CATALOG_TRENDING -> R.string.trending_tips_title
            else -> R.string.app_name
        }
    )

    private fun itemsFor(catalog: String): List<TileSpec> = when (catalog) {
        CATALOG_EMOTES -> emoteItems()
        CATALOG_WEAPONS -> weaponItems()
        CATALOG_CHARACTERS -> characterItems()
        CATALOG_VEHICLES -> vehicleItems()
        CATALOG_MAPS -> mapItems()
        CATALOG_PARACHUTE -> parachuteItems()
        CATALOG_PETS -> petItems()
        CATALOG_TRENDING -> trendingItems()
        else -> emptyList()
    }

    private fun emoteItems(): List<TileSpec> = listOf(
        Triple(R.drawable.img_emote_street_star, R.string.emote_street_star, R.string.emote_street_star_desc),
        Triple(R.drawable.img_emote_street_star_pose, R.string.emote_street_stare, R.string.emote_street_stare_desc),
        Triple(R.drawable.img_emote_victory_sip, R.string.emote_victory_sip, R.string.emote_victory_sip_desc),
        Triple(R.drawable.img_emote_boss_lounge, R.string.emote_boss_lounge, R.string.emote_boss_lounge_desc),
        Triple(R.drawable.img_emote_tech_reader, R.string.emote_tech_reader, R.string.emote_tech_reader_desc),
        Triple(R.drawable.img_emote_urban_glide, R.string.emote_urban_glide, R.string.emote_urban_glide_desc),
        Triple(R.drawable.img_emote_party_wave, R.string.emote_party_wave, R.string.emote_party_wave_desc),
        Triple(R.drawable.img_emote_pulse_strike, R.string.emote_pulse_strike, R.string.emote_pulse_strike_desc),
        Triple(R.drawable.img_emote_clap_master, R.string.emote_clap_master, R.string.emote_clap_master_desc),
        Triple(R.drawable.img_emote_ready_move, R.string.emote_ready_move, R.string.emote_ready_move_desc),
        Triple(R.drawable.img_emote_open_arms, R.string.emote_open_arms, R.string.emote_open_arms_desc),
        Triple(R.drawable.img_emote_music_flow, R.string.emote_music_flow, R.string.emote_music_flow_desc),
        Triple(R.drawable.img_emote_rose_honor, R.string.emote_rose_honor, R.string.emote_rose_honor_desc),
        Triple(R.drawable.img_emote_double_peace, R.string.emote_double_peace, R.string.emote_double_peace_desc),
        Triple(R.drawable.img_emote_cool_sign, R.string.emote_cool_sign, R.string.emote_cool_sign_desc),
        Triple(R.drawable.img_emote_shadow_vibe, R.string.emote_shadow_vibe, R.string.emote_shadow_vibe_desc),
        Triple(R.drawable.img_emote_sky_kick, R.string.emote_sky_kick, R.string.emote_sky_kick_desc),
        Triple(R.drawable.img_emote_guitar_jam, R.string.emote_guitar_jam, R.string.emote_guitar_jam_desc)
    ).map { (drawable, name, desc) ->
        TileSpec(drawable, name) {
            UtilsClass.startSpecialActivity(
                this,
                SelectionFlow.startEmote(this, drawable, name, desc),
                false
            )
        }
    }

    private fun weaponItems(): List<TileSpec> = listOf(
        Triple(R.drawable.img_weapon_venomspire, R.string.weapon_venomspire, R.string.weapon_venomspire_desc),
        Triple(R.drawable.img_weapon_skytalon, R.string.weapon_skytalon, R.string.weapon_skytalon_desc),
        Triple(R.drawable.img_weapon_abyssmaw, R.string.weapon_abyssmaw, R.string.weapon_abyssmaw_desc),
        Triple(R.drawable.img_weapon_prismcoil, R.string.weapon_prismcoil, R.string.weapon_prismcoil_desc),
        Triple(R.drawable.img_weapon_razorclash, R.string.weapon_razorclash, R.string.weapon_razorclash_desc),
        Triple(R.drawable.img_weapon_voidkraken, R.string.weapon_voidkraken, R.string.weapon_voidkraken_desc),
        Triple(R.drawable.img_weapon_bladeleaf, R.string.weapon_bladeleaf, R.string.weapon_bladeleaf_desc),
        Triple(R.drawable.img_weapon_strikeline, R.string.weapon_strikeline, R.string.weapon_strikeline_desc)
    ).map { (drawable, name, desc) ->
        TileSpec(drawable, name) {
            UtilsClass.startSpecialActivity(
                this,
                SelectionFlow.startImage(this, name, drawable, desc),
                false
            )
        }
    }

    private fun characterItems(): List<TileSpec> = listOf(
        Triple(R.drawable.img_character_nova, R.string.character_nova, R.string.character_nova_desc),
        Triple(R.drawable.img_character_ryden, R.string.character_ryden, R.string.character_ryden_desc),
        Triple(R.drawable.img_character_haze, R.string.character_haze, R.string.character_haze_desc),
        Triple(R.drawable.img_character_ivy, R.string.character_ivy, R.string.character_ivy_desc),
        Triple(R.drawable.img_character_jax, R.string.character_jax, R.string.character_jax_desc),
        Triple(R.drawable.img_character_kaizen, R.string.character_kaizen, R.string.character_kaizen_desc),
        Triple(R.drawable.img_character_luna, R.string.character_luna, R.string.character_luna_desc),
        Triple(R.drawable.img_character_leon, R.string.character_leon, R.string.character_leon_desc),
        Triple(R.drawable.img_character_nero, R.string.character_nero, R.string.character_nero_desc),
        Triple(R.drawable.img_character_theo, R.string.character_theo, R.string.character_theo_desc),
        Triple(R.drawable.img_character_orion, R.string.character_orion, R.string.character_orion_desc),
        Triple(R.drawable.img_character_takumi, R.string.character_takumi, R.string.character_takumi_desc)
    ).map { (drawable, name, desc) ->
        TileSpec(drawable, name) {
            UtilsClass.startSpecialActivity(
                this,
                SelectionFlow.startImage(this, name, drawable, desc),
                false
            )
        }
    }

    private fun vehicleItems(): List<TileSpec> = listOf(
        Triple(R.drawable.img_vehicle_turbo_racer, R.string.vehicle_turbo_racer, R.string.vehicle_turbo_racer_desc),
        Triple(R.drawable.img_vehicle_beast_rider, R.string.vehicle_beast_rider, R.string.vehicle_beast_rider_desc),
        Triple(R.drawable.img_vehicle_speed_bike, R.string.vehicle_speed_bike, R.string.vehicle_speed_bike_desc),
        Triple(R.drawable.img_vehicle_aqua_rover, R.string.vehicle_aqua_rover, R.string.vehicle_aqua_rover_desc),
        Triple(R.drawable.img_vehicle_combat_cruiser, R.string.vehicle_combat_cruiser, R.string.vehicle_combat_cruiser_desc),
        Triple(R.drawable.img_vehicle_city_rider, R.string.vehicle_city_rider, R.string.vehicle_city_rider_desc),
        Triple(R.drawable.img_vehicle_cargo_vanx, R.string.vehicle_cargo_vanx, R.string.vehicle_cargo_vanx_desc)
    ).map { (drawable, name, desc) ->
        TileSpec(drawable, name) {
            UtilsClass.startSpecialActivity(
                this,
                SelectionFlow.startImage(this, name, drawable, desc),
                false
            )
        }
    }

    private fun mapItems(): List<TileSpec> = MapCatalog.all.map { map ->
        TileSpec(map.imageRes, map.titleRes, "H,471:471") {
            UtilsClass.startSpecialActivity(
                this,
                MapLocationsActivity.intentFor(this, map.id),
                false
            )
        }
    }

    private fun parachuteItems(): List<TileSpec> = listOf(
        Triple(R.drawable.img_parachute_blazefury, R.string.parachute_blazefury, R.string.parachute_blazefury_desc),
        Triple(R.drawable.img_parachute_glacier_edge, R.string.parachute_glacier_edge, R.string.parachute_glacier_edge_desc),
        Triple(R.drawable.img_parachute_technova, R.string.parachute_technova, R.string.parachute_technova_desc),
        Triple(R.drawable.img_parachute_voidwalker, R.string.parachute_voidwalker, R.string.parachute_voidwalker_desc),
        Triple(R.drawable.img_parachute_sandstorm, R.string.parachute_sandstorm, R.string.parachute_sandstorm_desc),
        Triple(R.drawable.img_parachute_thunderclaw, R.string.parachute_thunderclaw, R.string.parachute_thunderclaw_desc)
    ).map { (drawable, name, desc) ->
        TileSpec(drawable, name) {
            UtilsClass.startSpecialActivity(
                this,
                SelectionFlow.startImage(this, name, drawable, desc),
                false
            )
        }
    }

    private fun petItems(): List<TileSpec> = listOf(
        Triple(R.drawable.img_pet_shadow_bunny, R.string.pet_shadow_bunny, R.string.pet_shadow_bunny_desc),
        Triple(R.drawable.img_pet_rocko, R.string.pet_rocko, R.string.pet_rocko_desc),
        Triple(R.drawable.img_pet_cyber_panda, R.string.pet_cyber_panda, R.string.pet_cyber_panda_desc),
        Triple(R.drawable.img_pet_captain_quack, R.string.pet_captain_quack, R.string.pet_captain_quack_desc),
        Triple(R.drawable.img_pet_draco, R.string.pet_draco, R.string.pet_draco_desc),
        Triple(R.drawable.img_pet_talon, R.string.pet_talon, R.string.pet_talon_desc),
        Triple(R.drawable.img_pet_blaze_wolf, R.string.pet_blaze_wolf, R.string.pet_blaze_wolf_desc),
        Triple(R.drawable.img_pet_glowbyte, R.string.pet_glowbit, R.string.pet_glowbit_desc),
        Triple(R.drawable.img_pet_sparky, R.string.pet_sparky, R.string.pet_sparky_desc),
        Triple(R.drawable.img_pet_night_crow, R.string.pet_night_crow, R.string.pet_night_crow_desc),
        Triple(R.drawable.img_pet_aqua_puff, R.string.pet_aqua_puff, R.string.pet_aqua_puff_desc),
        Triple(R.drawable.img_pet_captain_paws, R.string.pet_captain_paws, R.string.pet_captain_paws_desc),
        Triple(R.drawable.img_pet_shadow_lynx, R.string.pet_shadow_lynx, R.string.pet_shadow_lynx_desc),
        Triple(R.drawable.img_pet_astro_bot, R.string.pet_astro_bot, R.string.pet_astro_bot_desc),
        Triple(R.drawable.img_pet_mini_droid, R.string.pet_med_robot, R.string.pet_med_robot_desc),
        Triple(R.drawable.img_pet_flame_spirit, R.string.pet_flame_spirit, R.string.pet_flame_spirit_desc),
        Triple(R.drawable.img_pet_mystic_axolotl, R.string.pet_mystic_axolotl, R.string.pet_mystic_axolotl_desc),
        Triple(R.drawable.img_pet_ninja_mouse, R.string.pet_ninja_mouse, R.string.pet_ninja_mouse_desc),
        Triple(R.drawable.img_pet_phantom_kitune, R.string.pet_phantom_kitune, R.string.pet_phantom_kitune_desc),
        Triple(R.drawable.img_pet_frost_horn, R.string.pet_frost_horn, R.string.pet_frost_horn_desc)
    ).map { (drawable, name, desc) ->
        TileSpec(drawable, name) {
            UtilsClass.startSpecialActivity(
                this,
                SelectionFlow.startImage(this, name, drawable, desc),
                false
            )
        }
    }

    private fun trendingItems(): List<TileSpec> = listOf(
        TileSpec(R.drawable.img_tip_beginners, R.string.tip_beginners) {
            UtilsClass.startSpecialActivity(this, TipListActivity.beginnersIntent(this), false)
        },
        TileSpec(R.drawable.img_tip_advanced, R.string.tip_advance) {
            UtilsClass.startSpecialActivity(this, TipListActivity.advanceIntent(this), false)
        },
        TileSpec(R.drawable.img_tip_top_pro, R.string.tip_top_pro) {
            UtilsClass.startSpecialActivity(this, TipListActivity.topProIntent(this), false)
        }
    )

    companion object {
        private const val EXTRA_CATALOG = "extra_catalog"
        const val CATALOG_EMOTES = "emotes"
        const val CATALOG_WEAPONS = "weapons"
        const val CATALOG_CHARACTERS = "characters"
        const val CATALOG_VEHICLES = "vehicles"
        const val CATALOG_MAPS = "maps"
        const val CATALOG_PARACHUTE = "parachute"
        const val CATALOG_PETS = "pets"
        const val CATALOG_TRENDING = "trending"

        private fun intentFor(context: Context, catalog: String): Intent =
            Intent(context, TileGridActivity::class.java).putExtra(EXTRA_CATALOG, catalog)

        fun emotesIntent(context: Context) = intentFor(context, CATALOG_EMOTES)
        fun weaponsIntent(context: Context) = intentFor(context, CATALOG_WEAPONS)
        fun charactersIntent(context: Context) = intentFor(context, CATALOG_CHARACTERS)
        fun vehiclesIntent(context: Context) = intentFor(context, CATALOG_VEHICLES)
        fun mapsIntent(context: Context) = intentFor(context, CATALOG_MAPS)
        fun parachuteIntent(context: Context) = intentFor(context, CATALOG_PARACHUTE)
        fun petsIntent(context: Context) = intentFor(context, CATALOG_PETS)
        fun trendingIntent(context: Context) = intentFor(context, CATALOG_TRENDING)
    }
}
