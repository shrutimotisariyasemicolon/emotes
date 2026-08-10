package com.example.emoteslab

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import com.addsdemo.mysdk.utils.UtilsClass
import com.example.emoteslab.ads.ListNativeAdHelper
import com.example.emoteslab.databinding.ActivityTipListBinding
import com.example.emoteslab.databinding.IncludeTipRowBinding

/**
 * Tips list — 1-col rhythm: ad after 1 row, then after every 2 more rows.
 */
class TipListActivity : BaseActivity() {

    private lateinit var binding: ActivityTipListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTipListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val catalog = intent.getStringExtra(EXTRA_CATALOG).orEmpty()
        val tips = tipsFor(catalog)
        binding.toolbar.tvToolbarTitle.setText(titleFor(catalog))
        binding.toolbar.btnBack.setOnClickListener { finish() }

        val inflater = LayoutInflater.from(this)
        val gap = resources.getDimensionPixelSize(R.dimen.spacing_12)
        tips.forEachIndexed { index, tip ->
            val row = IncludeTipRowBinding.inflate(inflater, binding.containerTips, false)
            row.tvTipTitle.setText(tip.titleRes)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            if (index > 0) params.topMargin = gap
            row.root.layoutParams = params
            row.root.setOnClickListener {
                UtilsClass.startSpecialActivity(
                    this,
                    TipDetailActivity.intentFor(this, tip.titleRes, tip.bodyRes, catalog),
                    false
                )
            }
            binding.containerTips.addView(row.root)

            if (ListNativeAdHelper.shouldInsertAfterCard(
                    index,
                    tips.size,
                    ListNativeAdHelper.LIST_AD_INTERVAL,
                    ListNativeAdHelper.LIST_FIRST_AD_AFTER
                )
            ) {
                ListNativeAdHelper.insertInLinearList(binding.containerTips, inflater, gap)
            }
        }
        ListNativeAdHelper.finishInsertions(this)
    }

    private fun titleFor(catalog: String): Int = when (catalog) {
        CATALOG_BEGINNERS -> R.string.beginners_tips_title
        CATALOG_ADVANCE -> R.string.advance_tips_title
        CATALOG_TOP_PRO -> R.string.top_pro_tips_title
        else -> R.string.tips_tricks_title
    }

    private fun tipsFor(catalog: String): List<TipCatalog.Tip> = when (catalog) {
        CATALOG_BEGINNERS -> TipCatalog.beginners()
        CATALOG_ADVANCE -> TipCatalog.advance()
        CATALOG_TOP_PRO -> TipCatalog.topPro()
        else -> TipCatalog.tipsAndTricks()
    }

    companion object {
        private const val EXTRA_CATALOG = "extra_catalog"
        const val CATALOG_TIPS_TRICKS = "tips_tricks"
        const val CATALOG_BEGINNERS = "beginners"
        const val CATALOG_ADVANCE = "advance"
        const val CATALOG_TOP_PRO = "top_pro"

        private fun intentFor(context: Context, catalog: String): Intent =
            Intent(context, TipListActivity::class.java).putExtra(EXTRA_CATALOG, catalog)

        fun tipsTricksIntent(context: Context) = intentFor(context, CATALOG_TIPS_TRICKS)
        fun beginnersIntent(context: Context) = intentFor(context, CATALOG_BEGINNERS)
        fun advanceIntent(context: Context) = intentFor(context, CATALOG_ADVANCE)
        fun topProIntent(context: Context) = intentFor(context, CATALOG_TOP_PRO)
    }
}
