package com.example.emoteslab

import android.content.Intent
import android.os.Bundle
import android.view.View
import com.addsdemo.mysdk.utils.UtilsClass
import com.example.emoteslab.databinding.ActivityGetStartedBinding

class GetStartedActivity : BaseActivity() {

    private lateinit var binding: ActivityGetStartedBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGetStartedBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.brandBar.btnBack.visibility = View.VISIBLE
        binding.brandBar.btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        val gap = resources.getDimensionPixelSize(R.dimen.home_grid_gap)
        GridBuilder.fill(
            this,
            binding.containerGrid,
            listOf(
                TileSpec(R.drawable.img_card_skin_tools, R.string.cd_card_skin_tools, "H,628:680") {
                    UtilsClass.startSpecialActivity(
                        this,
                        Intent(this, FffToolsActivity::class.java),
                        false
                    )
                },
                TileSpec(R.drawable.img_card_emotes, R.string.cd_card_emotes, "H,628:680") {
                    UtilsClass.startSpecialActivity(
                        this,
                        TileGridActivity.emotesIntent(this),
                        false
                    )
                },
                TileSpec(R.drawable.img_card_maps, R.string.cd_card_maps, "H,628:680") {
                    UtilsClass.startSpecialActivity(
                        this,
                        TileGridActivity.mapsIntent(this),
                        false
                    )
                },
                TileSpec(R.drawable.img_card_diamond_calculat, R.string.cd_card_diamond_calculator, "H,628:680") {
                    UtilsClass.startSpecialActivity(
                        this,
                        Intent(this, CalculatorTypesActivity::class.java),
                        false
                    )
                },
                TileSpec(R.drawable.img_card_tips, R.string.cd_card_tips, "H,628:680") {
                    UtilsClass.startSpecialActivity(
                        this,
                        Intent(this, TipListActivity::class.java),
                        false
                    )
                },
                TileSpec(R.drawable.img_card_rank, R.string.cd_card_rank, "H,628:680") {
                    UtilsClass.startSpecialActivity(
                        this,
                        Intent(this, SelectRankActivity::class.java),
                        false
                    )
                },
                TileSpec(R.drawable.img_card_tips_tricks, R.string.cd_card_tips_tricks, "H,628:680") {
                    UtilsClass.startSpecialActivity(
                        this,
                        TipListActivity.tipsTricksIntent(this),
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
