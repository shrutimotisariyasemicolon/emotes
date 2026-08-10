package com.example.emoteslab

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import com.addsdemo.mysdk.utils.UtilsClass
import com.example.emoteslab.ads.ListNativeAdHelper
import com.example.emoteslab.databinding.ActivityTipDetailBinding
import com.example.emoteslab.databinding.IncludeTipRowBinding

/**
 * Tip detail — related tip rows use same list rhythm:
 * ad after 1 row, then after every 2 more rows.
 */
class TipDetailActivity : BaseActivity() {

    private lateinit var binding: ActivityTipDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTipDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val titleRes = intent.getIntExtra(EXTRA_TITLE, R.string.tip_landing_point)
        val bodyRes = intent.getIntExtra(EXTRA_BODY, R.string.tip_body_landing_point)
        val catalog = intent.getStringExtra(EXTRA_CATALOG).orEmpty()
        val textOnly = intent.getBooleanExtra(EXTRA_TEXT_ONLY, false)

        binding.toolbar.tvToolbarTitle.setText(titleRes)
        binding.toolbar.btnBack.setOnClickListener { finish() }
        binding.tvBody1.setText(bodyRes)
        binding.tvBody2.visibility = View.GONE

        val inflater = LayoutInflater.from(this)
        val gap = resources.getDimensionPixelSize(R.dimen.spacing_12)

        if (textOnly) {
            binding.containerPoints.visibility = View.GONE
            // Body counts as the first "row" — place one native under it.
            ListNativeAdHelper.insertInLinearList(binding.contentColumn, inflater, gap)
            ListNativeAdHelper.finishInsertions(this)
            return
        }

        val related = when (catalog) {
            TipListActivity.CATALOG_ADVANCE -> TipCatalog.advance()
            TipListActivity.CATALOG_TOP_PRO -> TipCatalog.topPro()
            TipListActivity.CATALOG_BEGINNERS -> TipCatalog.beginners()
            else -> TipCatalog.tipsAndTricks()
        }
        related.forEachIndexed { index, tip ->
            val row = IncludeTipRowBinding.inflate(inflater, binding.containerPoints, false)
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
                    intentFor(this, tip.titleRes, tip.bodyRes, catalog, false),
                    false
                )
                finish()
            }
            binding.containerPoints.addView(row.root)

            if (ListNativeAdHelper.shouldInsertAfterCard(
                    index,
                    related.size,
                    ListNativeAdHelper.LIST_AD_INTERVAL,
                    ListNativeAdHelper.LIST_FIRST_AD_AFTER
                )
            ) {
                ListNativeAdHelper.insertInLinearList(binding.containerPoints, inflater, gap)
            }
        }
        ListNativeAdHelper.finishInsertions(this)
    }

    companion object {
        private const val EXTRA_TITLE = "extra_title"
        private const val EXTRA_BODY = "extra_body"
        private const val EXTRA_CATALOG = "extra_catalog"
        private const val EXTRA_TEXT_ONLY = "extra_text_only"

        fun intentFor(
            context: Context,
            titleRes: Int,
            bodyRes: Int,
            catalog: String = TipListActivity.CATALOG_TIPS_TRICKS,
            textOnly: Boolean = false
        ): Intent = Intent(context, TipDetailActivity::class.java)
            .putExtra(EXTRA_TITLE, titleRes)
            .putExtra(EXTRA_BODY, bodyRes)
            .putExtra(EXTRA_CATALOG, catalog)
            .putExtra(EXTRA_TEXT_ONLY, textOnly)
    }
}
