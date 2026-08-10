package com.example.emoteslab

import android.app.Dialog
import android.content.Intent
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.activity.OnBackPressedCallback
import com.addsdemo.mysdk.utils.UtilsClass
import com.example.emoteslab.databinding.ActivityHomeBinding
import com.example.emoteslab.databinding.DialogExitBinding
import com.example.emoteslab.databinding.IncludeHomeCardBinding

/**
 * Home — SkinLab pattern: 2 mid-scroll natives; feature nav with interstitial;
 * back shows exit dialog (no back interstitial).
 */
class HomeActivity : BaseActivity() {

    override val enableBackInterstitial: Boolean = false

    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        showNativeAd(binding.llAd, 0)
        showNativeAd(binding.llAd1, 1)

        bindCard(binding.cardRate, R.drawable.img_card_rate_us, R.string.cd_card_rate) {
            // Rate Us — store listing not configured yet
        }
        bindCard(binding.cardShare, R.drawable.img_card_share_app, R.string.cd_card_share) { shareApp() }
        bindCard(binding.cardPrivacy, R.drawable.img_card_privacy_policy, R.string.cd_card_privacy) {
            // Privacy — plain navigation / no interstitial (Settings-style)
        }

        binding.imgBannerLetsStart.setOnClickListener {
            UtilsClass.startSpecialActivity(
                this,
                Intent(this, GetStartedActivity::class.java),
                false
            )
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showExitDialog()
            }
        })
    }

    private fun showExitDialog() {
        val dialogBinding = DialogExitBinding.inflate(layoutInflater)
        val dialog = Dialog(this, R.style.Theme_EmotesLab_BlurDialog)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(dialogBinding.root)
        dialog.setCancelable(true)

        dialog.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            setBackgroundDrawableResource(android.R.color.transparent)
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            setDimAmount(0.55f)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                setBackgroundBlurRadius(48)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            binding.root.setRenderEffect(
                RenderEffect.createBlurEffect(28f, 28f, Shader.TileMode.CLAMP)
            )
        }

        dialog.setOnDismissListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                binding.root.setRenderEffect(null)
            }
        }

        dialogBinding.exitBlurScrim.setOnClickListener { dialog.dismiss() }
        dialogBinding.btnExitNo.setOnClickListener { dialog.dismiss() }
        dialogBinding.btnExitYes.setOnClickListener {
            dialog.dismiss()
            finishAffinity()
        }
        dialog.show()
    }

    private fun bindCard(
        card: IncludeHomeCardBinding,
        drawableRes: Int,
        contentDescriptionRes: Int,
        onClick: () -> Unit
    ) {
        card.imgCard.setImageResource(drawableRes)
        card.imgCard.contentDescription = getString(contentDescriptionRes)
        card.imgCard.setOnClickListener { onClick() }
    }

    private fun shareApp() {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                getString(R.string.app_name) + " — https://play.google.com/store/apps/details?id=" + packageName
            )
        }
        startActivity(Intent.createChooser(sendIntent, getString(R.string.cd_card_share)))
    }
}
