package com.example.emoteslab

import android.os.Bundle
import com.addsdemo.mysdk.utils.UtilsClass
import com.example.emoteslab.databinding.ActivityTileGridBinding

class SkinToolsActivity : BaseActivity() {

    private lateinit var binding: ActivityTileGridBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTileGridBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvToolbarTitle.setText(R.string.skin_tools_title)
        binding.toolbar.btnBack.setOnClickListener { finish() }

        val gap = resources.getDimensionPixelSize(R.dimen.home_grid_gap)
        // Same as iEmotes / catalog grids: list natives only (no sticky).
        GridBuilder.fill(
            this,
            binding.containerGrid,
            listOf(
                TileSpec(R.drawable.img_card_weapons_tips, R.string.cd_weapons_tips) {
                    UtilsClass.startSpecialActivity(
                        this,
                        TileGridActivity.weaponsIntent(this),
                        false
                    )
                },
                TileSpec(R.drawable.img_card_characters_tips, R.string.cd_characters_tips) {
                    UtilsClass.startSpecialActivity(
                        this,
                        TileGridActivity.charactersIntent(this),
                        false
                    )
                },
                TileSpec(R.drawable.img_card_vehicles_tips, R.string.cd_vehicles_tips) {
                    UtilsClass.startSpecialActivity(
                        this,
                        TileGridActivity.vehiclesIntent(this),
                        false
                    )
                },
                TileSpec(R.drawable.img_card_exclusive_maps, R.string.cd_exclusive_maps) {
                    UtilsClass.startSpecialActivity(
                        this,
                        TileGridActivity.mapsIntent(this),
                        false
                    )
                },
                TileSpec(R.drawable.img_card_daily_diamond_tips, R.string.cd_daily_diamond_tips) {
                    UtilsClass.startSpecialActivity(
                        this,
                        TipDetailActivity.intentFor(
                            this,
                            R.string.daily_diamond_tips_title,
                            R.string.daily_diamond_tips_body,
                            textOnly = true
                        ),
                        false
                    )
                },
                TileSpec(R.drawable.img_card_tips_tricks_second, R.string.cd_card_tips_tricks) {
                    UtilsClass.startSpecialActivity(
                        this,
                        TipListActivity.tipsTricksIntent(this),
                        false
                    )
                },
                TileSpec(R.drawable.img_card_parachute_tips, R.string.cd_parachute_tips) {
                    UtilsClass.startSpecialActivity(
                        this,
                        TileGridActivity.parachuteIntent(this),
                        false
                    )
                },
                TileSpec(R.drawable.img_card_pets_tips, R.string.cd_pets_tips) {
                    UtilsClass.startSpecialActivity(
                        this,
                        TileGridActivity.petsIntent(this),
                        false
                    )
                }
            ),
            gap,
            this,
            insertListAds = true
        )
    }
}
