package com.example.emoteslab

import android.os.Bundle
import com.addsdemo.mysdk.utils.UtilsClass
import com.example.emoteslab.databinding.ActivityFffToolsBinding
import com.example.emoteslab.databinding.IncludeTileCardBinding

class FffToolsActivity : BaseActivity() {

    private lateinit var binding: ActivityFffToolsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFffToolsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        showNativeAd(binding.llAd, "large2")

        binding.toolbar.tvToolbarTitle.setText(R.string.fff_tools_title)
        binding.toolbar.btnBack.setOnClickListener { finish() }

        bindTile(binding.cardBestEmotes, R.drawable.img_card_best_emotes, R.string.cd_card_best_emotes) {
            UtilsClass.startSpecialActivity(this, TileGridActivity.emotesIntent(this), false)
        }
        bindTile(binding.cardSkinTools, R.drawable.img_card_skin_tools_second, R.string.cd_card_skin_tools) {
            UtilsClass.startSpecialActivity(
                this,
                android.content.Intent(this, SkinToolsActivity::class.java),
                false
            )
        }
        bindTile(binding.cardTrendingTips, R.drawable.img_card_trending_tips, R.string.cd_card_trending_tips) {
            UtilsClass.startSpecialActivity(this, TileGridActivity.trendingIntent(this), false)
        }
    }

    private fun bindTile(
        tile: IncludeTileCardBinding,
        drawableRes: Int,
        contentDescriptionRes: Int,
        onClick: () -> Unit
    ) {
        tile.imgTile.setImageResource(drawableRes)
        tile.imgTile.contentDescription = getString(contentDescriptionRes)
        tile.imgTile.setOnClickListener { onClick() }
    }
}
