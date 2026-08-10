package com.example.emoteslab

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.addsdemo.mysdk.utils.UtilsClass
import com.example.emoteslab.databinding.ActivityTileGridBinding

class MapLocationsActivity : BaseActivity() {

    private lateinit var binding: ActivityTileGridBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTileGridBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val mapId = intent.getStringExtra(EXTRA_MAP_ID).orEmpty()
        val map = MapCatalog.byId(mapId)
        if (map == null) {
            finish()
            return
        }

        binding.toolbar.tvToolbarTitle.setText(map.titleRes)
        binding.toolbar.btnBack.setOnClickListener { finish() }

        val gap = resources.getDimensionPixelSize(R.dimen.home_grid_gap)
        // Same as iEmotes / catalog grids: list natives only (no sticky).
        GridBuilder.fill(
            this,
            binding.containerGrid,
            map.locations.map { location ->
                TileSpec(location.imageRes, location.titleRes, RATIO_MAP) {
                    UtilsClass.startSpecialActivity(
                        this,
                        ImageDetailActivity.intentFor(
                            this,
                            location.titleRes,
                            location.imageRes,
                            0,
                            RATIO_MAP
                        ),
                        false
                    )
                }
            },
            gap,
            this,
            insertListAds = true
        )
    }

    companion object {
        private const val EXTRA_MAP_ID = "extra_map_id"
        private const val RATIO_MAP = "H,471:471"

        fun intentFor(context: Context, mapId: String): Intent =
            Intent(context, MapLocationsActivity::class.java).putExtra(EXTRA_MAP_ID, mapId)
    }
}
