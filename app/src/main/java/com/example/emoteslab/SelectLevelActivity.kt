package com.example.emoteslab

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import com.addsdemo.mysdk.utils.UtilsClass
import com.example.emoteslab.ads.ListNativeAdHelper
import com.example.emoteslab.databinding.ActivitySelectLevelBinding

/**
 * Select Level — same list-ad rhythm as iEmotes grids:
 * first native after 1 row, next after 2 more rows.
 */
class SelectLevelActivity : BaseActivity() {

    private lateinit var binding: ActivitySelectLevelBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySelectLevelBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvToolbarTitle.setText(R.string.select_level_title)
        binding.toolbar.btnBack.setOnClickListener { finish() }

        ListNativeAdHelper.enqueueExisting(binding.llAd)
        ListNativeAdHelper.enqueueExisting(binding.llAd1)
        ListNativeAdHelper.finishInsertions(this)

        val chips = listOf(
            binding.chipLevel025,
            binding.chipLevel2640,
            binding.chipLevel4150,
            binding.chipLevel5160,
            binding.chipLevel6170,
            binding.chipLevel7180,
            binding.chipLevel80Plus
        )
        val goNext = View.OnClickListener {
            UtilsClass.startSpecialActivity(
                this,
                SelectionFlow.detailIntent(this, intent),
                false
            )
        }
        chips.forEach { it.setOnClickListener(goNext) }
    }

    companion object {
        fun intentFrom(context: Context, source: Intent): Intent =
            Intent(context, SelectLevelActivity::class.java).putExtras(source)
    }
}
