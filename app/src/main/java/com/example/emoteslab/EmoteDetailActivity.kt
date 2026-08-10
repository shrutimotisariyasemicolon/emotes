package com.example.emoteslab

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.example.emoteslab.databinding.ActivityEmoteDetailBinding

class EmoteDetailActivity : BaseActivity() {

    private lateinit var binding: ActivityEmoteDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEmoteDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        showNativeAd(binding.llAd, "large")

        val imageRes = intent.getIntExtra(EXTRA_IMAGE_RES, R.drawable.img_emote_street_star)
        val nameRes = intent.getIntExtra(EXTRA_NAME_RES, R.string.emote_street_star)
        val descRes = intent.getIntExtra(EXTRA_DESC_RES, R.string.emote_street_star_desc)

        binding.toolbar.tvToolbarTitle.setText(R.string.emotes_title)
        binding.toolbar.btnBack.setOnClickListener { finish() }

        binding.imgEmote.setImageResource(imageRes)
        binding.imgEmote.contentDescription = getString(nameRes)
        binding.tvEmoteDesc.setText(descRes)
    }

    companion object {
        const val EXTRA_IMAGE_RES = "extra_image_res"
        const val EXTRA_NAME_RES = "extra_name_res"
        const val EXTRA_DESC_RES = "extra_desc_res"

        fun intentFor(context: Context, imageRes: Int, nameRes: Int, descRes: Int): Intent =
            Intent(context, EmoteDetailActivity::class.java)
                .putExtra(EXTRA_IMAGE_RES, imageRes)
                .putExtra(EXTRA_NAME_RES, nameRes)
                .putExtra(EXTRA_DESC_RES, descRes)

        fun intentFrom(context: Context, source: Intent): Intent =
            Intent(context, EmoteDetailActivity::class.java).putExtras(source)

        fun streetStarIntent(context: Context): Intent = intentFor(
            context,
            R.drawable.img_emote_street_star,
            R.string.emote_street_star,
            R.string.emote_street_star_desc
        )
    }
}
