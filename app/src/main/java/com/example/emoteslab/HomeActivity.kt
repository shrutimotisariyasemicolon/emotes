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

/**
 * Home — all feature views live directly on Home (banner + grid).
 * Header settings icon opens Settings (Rate Us / Share / Privacy).
 * Back shows exit dialog (no back interstitial).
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

        binding.brandBar.btnSettings.setOnClickListener {
            UtilsClass.startSpecialActivity(this, Intent(this, SettingsActivity::class.java), false)
        }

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
}
