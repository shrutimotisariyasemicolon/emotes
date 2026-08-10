package com.example.emoteslab

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import com.addsdemo.mysdk.utils.UtilsClass
import com.example.emoteslab.databinding.ActivitySelectCategoryBinding
import com.example.emoteslab.databinding.IncludeCategoryRowBinding

class SelectCategoryActivity : BaseActivity() {

    private lateinit var binding: ActivitySelectCategoryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySelectCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        showNativeAd(binding.llAd, "large")

        binding.toolbar.tvToolbarTitle.setText(R.string.select_category_title)
        binding.toolbar.btnBack.setOnClickListener { finish() }

        bindRow(binding.rowPro, R.string.category_pro, PRO_STARS)
        bindRow(binding.rowMix, R.string.category_mix, MIX_STARS)
        bindRow(binding.rowCasual, R.string.category_casual, CASUAL_STARS)
    }

    private fun bindRow(row: IncludeCategoryRowBinding, titleRes: Int, starCount: Int) {
        row.tvCategoryTitle.setText(titleRes)
        addStars(row.containerStars, starCount)
        row.root.setOnClickListener {
            UtilsClass.startSpecialActivity(
                this,
                SelectLevelActivity.intentFrom(this, intent),
                false
            )
        }
    }

    private fun addStars(container: LinearLayout, count: Int) {
        container.removeAllViews()
        val size = resources.getDimensionPixelSize(R.dimen.select_star_size)
        val gap = resources.getDimensionPixelSize(R.dimen.spacing_4)
        repeat(count) { index ->
            val star = ImageView(this)
            val params = LinearLayout.LayoutParams(size, size)
            if (index > 0) params.marginStart = gap
            star.layoutParams = params
            star.setImageResource(R.drawable.ic_star)
            container.addView(star)
        }
    }

    companion object {
        private const val PRO_STARS = 5
        private const val MIX_STARS = 3
        private const val CASUAL_STARS = 2

        fun intentFrom(context: Context, source: Intent): Intent =
            Intent(context, SelectCategoryActivity::class.java).putExtras(source)
    }
}
