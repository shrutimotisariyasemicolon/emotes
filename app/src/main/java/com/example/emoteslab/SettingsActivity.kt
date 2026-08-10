package com.example.emoteslab

import android.content.Intent
import android.os.Bundle
import com.addsdemo.mysdk.ADPrefrences.MyApp
import com.addsdemo.mysdk.utils.CustomTabLinkOpen
import com.example.emoteslab.databinding.ActivitySettingsBinding

/**
 * Settings — Rate Us / Share App / Privacy Policy.
 * No ads on this screen (company policy).
 */
class SettingsActivity : BaseActivity() {

    override val enableBackInterstitial: Boolean = false

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.tvToolbarTitle.setText(R.string.settings_title)
        binding.toolbar.btnBack.setOnClickListener { finish() }
        binding.tvVersion.text = getString(
            R.string.settings_version_footer,
            runCatching { packageManager.getPackageInfo(packageName, 0).versionName }
                .getOrNull() ?: "1.0"
        )

        bindRow(
            binding.rowRate,
            R.drawable.bg_chip_icon_rate,
            R.drawable.ic_star_filled,
            R.string.settings_rate,
            R.string.settings_rate_desc
        ) {
            openLink("https://play.google.com/store/apps/details?id=$packageName")
        }

        bindRow(
            binding.rowShare,
            R.drawable.bg_chip_icon_share,
            R.drawable.ic_share,
            R.string.settings_share,
            R.string.settings_share_desc
        ) {
            shareApp()
        }

        bindRow(
            binding.rowPrivacy,
            R.drawable.bg_chip_icon_privacy,
            R.drawable.ic_shield,
            R.string.settings_privacy,
            R.string.settings_privacy_desc
        ) {
            val url = MyApp.ad_preferences
                ?.getRemoteConfig()
                ?.privacyPolicy
                ?.takeIf { it.isNotBlank() }
            openLink(url ?: "https://sites.google.com/view/emoteslab-privacy/home")
        }
    }

    private fun bindRow(
        row: com.example.emoteslab.databinding.IncludeSettingsRowBinding,
        chipRes: Int,
        iconRes: Int,
        titleRes: Int,
        subtitleRes: Int,
        onClick: () -> Unit
    ) {
        row.tvTitle.setText(titleRes)
        row.tvSubtitle.setText(subtitleRes)
        row.containerIcon.setBackgroundResource(chipRes)
        row.imgIcon.setImageResource(iconRes)
        row.root.setOnClickListener { onClick() }
    }

    private fun openLink(url: String) {
        CustomTabLinkOpen.openLink(this, url, "settings_click")
    }

    private fun shareApp() {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                getString(R.string.app_name) + " — https://play.google.com/store/apps/details?id=" + packageName
            )
        }
        startActivity(Intent.createChooser(sendIntent, getString(R.string.settings_share)))
    }
}
