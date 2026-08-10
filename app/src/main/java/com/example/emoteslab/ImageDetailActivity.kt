package com.example.emoteslab

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import com.example.emoteslab.databinding.ActivityImageDetailBinding

class ImageDetailActivity : BaseActivity() {

    private lateinit var binding: ActivityImageDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImageDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        showNativeAd(binding.llAd, "large2")

        val titleRes = intent.getIntExtra(EXTRA_TITLE, R.string.app_name)
        val imageRes = intent.getIntExtra(EXTRA_IMAGE, R.drawable.img_map_nexterra)
        val descRes = intent.getIntExtra(EXTRA_DESC, 0)

        binding.toolbar.tvToolbarTitle.setText(titleRes)
        binding.toolbar.btnBack.setOnClickListener { finish() }
        binding.imgDetail.setImageResource(imageRes)
        binding.imgDetail.contentDescription = getString(titleRes)

        if (descRes != 0) {
            binding.tvDetailDesc.setText(descRes)
            binding.tvDetailDesc.visibility = View.VISIBLE
        } else {
            binding.tvDetailDesc.visibility = View.GONE
        }
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_IMAGE = "extra_image"
        const val EXTRA_DESC = "extra_desc"
        const val EXTRA_RATIO = "extra_ratio"

        fun intentFor(
            context: Context,
            titleRes: Int,
            imageRes: Int,
            descRes: Int = 0,
            ratio: String = "H,1:1"
        ): Intent = Intent(context, ImageDetailActivity::class.java)
            .putExtra(EXTRA_TITLE, titleRes)
            .putExtra(EXTRA_IMAGE, imageRes)
            .putExtra(EXTRA_DESC, descRes)
            .putExtra(EXTRA_RATIO, ratio)

        fun intentFrom(context: Context, source: Intent): Intent =
            Intent(context, ImageDetailActivity::class.java).putExtras(source)
    }
}
