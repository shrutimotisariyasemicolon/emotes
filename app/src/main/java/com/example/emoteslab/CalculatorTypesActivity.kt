package com.example.emoteslab

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.updateLayoutParams
import com.addsdemo.mysdk.utils.UtilsClass
import com.example.emoteslab.databinding.ActivityCalculatorTypesBinding
import com.example.emoteslab.databinding.IncludeTileCardBinding

class CalculatorTypesActivity : BaseActivity() {

    private lateinit var binding: ActivityCalculatorTypesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCalculatorTypesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        showNativeAd(binding.llAd, "large2")

        binding.toolbar.tvToolbarTitle.setText(R.string.calculator_types_title)
        binding.toolbar.btnBack.setOnClickListener { finish() }

        bindCard(binding.cardBasic, R.drawable.img_calc_basic, R.string.calc_basic) {
            UtilsClass.startSpecialActivity(
                this,
                DiamondCalculatorActivity.intentFor(this, MODE_BASIC),
                false
            )
        }
        bindCard(binding.cardNormal, R.drawable.img_calc_normal, R.string.calc_normal) {
            UtilsClass.startSpecialActivity(
                this,
                DiamondCalculatorActivity.intentFor(this, MODE_NORMAL),
                false
            )
        }
        bindCard(binding.cardAdvance, R.drawable.img_calc_advance, R.string.calc_advance) {
            UtilsClass.startSpecialActivity(
                this,
                DiamondCalculatorActivity.intentFor(this, MODE_ADVANCE),
                false
            )
        }
    }

    private fun bindCard(
        tile: IncludeTileCardBinding,
        drawableRes: Int,
        contentDescriptionRes: Int,
        onClick: () -> Unit
    ) {
        tile.imgTile.setImageResource(drawableRes)
        tile.imgTile.contentDescription = getString(contentDescriptionRes)
        tile.imgTile.updateLayoutParams<ConstraintLayout.LayoutParams> {
            dimensionRatio = "H,471:510"
        }
        tile.imgTile.setOnClickListener { onClick() }
    }

    companion object {
        const val MODE_BASIC = "basic"
        const val MODE_NORMAL = "normal"
        const val MODE_ADVANCE = "advance"
    }
}

class DiamondCalculatorActivity : BaseActivity() {

    private lateinit var binding: com.example.emoteslab.databinding.ActivityDiamondCalculatorBinding
    private var rate = RATE_BASIC

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = com.example.emoteslab.databinding.ActivityDiamondCalculatorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        showNativeAd(binding.llAd, "large2")

        val mode = intent.getStringExtra(EXTRA_MODE).orEmpty()
        when (mode) {
            CalculatorTypesActivity.MODE_NORMAL -> {
                binding.toolbar.tvToolbarTitle.setText(R.string.calc_normal_title)
                rate = RATE_NORMAL
            }
            CalculatorTypesActivity.MODE_ADVANCE -> {
                binding.toolbar.tvToolbarTitle.setText(R.string.calc_advance_title)
                rate = RATE_ADVANCE
            }
            else -> {
                binding.toolbar.tvToolbarTitle.setText(R.string.calc_basic_title)
                rate = RATE_BASIC
            }
        }
        binding.toolbar.btnBack.setOnClickListener { finish() }

        binding.btnCalculate.setOnClickListener {
            val amount = binding.etDiamondAmount.text?.toString()?.toDoubleOrNull() ?: 0.0
            val cost = amount * rate
            binding.tvCalcResult.text = getString(R.string.calc_result_format, String.format("%.4f", cost))
        }
    }

    companion object {
        private const val EXTRA_MODE = "extra_mode"
        private const val RATE_BASIC = 0.01
        private const val RATE_NORMAL = 0.012
        private const val RATE_ADVANCE = 0.015

        fun intentFor(context: Context, mode: String): Intent =
            Intent(context, DiamondCalculatorActivity::class.java).putExtra(EXTRA_MODE, mode)
    }
}
