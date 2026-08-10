package com.example.emoteslab

import android.os.Bundle
import com.addsdemo.mysdk.utils.UtilsClass
import com.example.emoteslab.databinding.ActivitySelectModeBinding
import com.example.emoteslab.databinding.IncludeTileCardBinding

class SelectModeActivity : BaseActivity() {

    private lateinit var binding: ActivitySelectModeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySelectModeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        showNativeAd(binding.llAd, "large")

        binding.toolbar.tvToolbarTitle.setText(R.string.select_mode_title)
        binding.toolbar.btnBack.setOnClickListener { finish() }

        bindTile(binding.cardBrRanked, R.drawable.img_card_br_ranked, R.string.cd_mode_br_ranked)
        bindTile(binding.cardCsRanked, R.drawable.img_card_cs_ranked, R.string.cd_mode_cs_ranked)
        bindTile(binding.cardCasualMode, R.drawable.img_card_casual_mode, R.string.cd_mode_casual)
        bindTile(binding.cardNoPreference, R.drawable.img_card_no_preference, R.string.cd_mode_no_preference)
    }

    private fun bindTile(tile: IncludeTileCardBinding, drawableRes: Int, contentDescriptionRes: Int) {
        tile.imgTile.setImageResource(drawableRes)
        tile.imgTile.contentDescription = getString(contentDescriptionRes)
        tile.imgTile.setOnClickListener {
            UtilsClass.startSpecialActivity(
                this,
                SelectCategoryActivity.intentFrom(this, intent),
                false
            )
        }
    }
}
