package com.example.emoteslab

import android.os.Bundle
import com.addsdemo.mysdk.utils.UtilsClass
import com.example.emoteslab.databinding.ActivitySelectRankBinding

/**
 * Select Rank — same ad format as iEmotes: between-row list natives only (no sticky).
 */
class SelectRankActivity : BaseActivity() {

    private lateinit var binding: ActivitySelectRankBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySelectRankBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvToolbarTitle.setText(R.string.select_rank_title)
        binding.toolbar.btnBack.setOnClickListener { finish() }

        val gap = resources.getDimensionPixelSize(R.dimen.home_grid_gap)
        GridBuilder.fill(
            this,
            binding.containerGrid,
            RankCatalog.all.map { rank ->
                TileSpec(rank.imageRes, rank.titleRes) {
                    UtilsClass.startSpecialActivity(
                        this,
                        ImageDetailActivity.intentFor(
                            this,
                            rank.titleRes,
                            rank.imageRes,
                            rank.descRes,
                            "H,471:510"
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
}
