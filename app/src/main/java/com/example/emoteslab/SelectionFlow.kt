package com.example.emoteslab

import android.content.Context
import android.content.Intent

/**
 * Shared funnel: item tap → Select Mode → Select Category → Select Level → detail.
 */
object SelectionFlow {
    const val EXTRA_DEST = "extra_selection_dest"
    const val DEST_EMOTE = "emote"
    const val DEST_IMAGE = "image"

    fun startEmote(
        context: Context,
        imageRes: Int,
        nameRes: Int,
        descRes: Int
    ): Intent = Intent(context, SelectModeActivity::class.java)
        .putExtra(EXTRA_DEST, DEST_EMOTE)
        .putExtra(EmoteDetailActivity.EXTRA_IMAGE_RES, imageRes)
        .putExtra(EmoteDetailActivity.EXTRA_NAME_RES, nameRes)
        .putExtra(EmoteDetailActivity.EXTRA_DESC_RES, descRes)

    fun startImage(
        context: Context,
        titleRes: Int,
        imageRes: Int,
        descRes: Int = 0,
        ratio: String = "H,471:510"
    ): Intent = Intent(context, SelectModeActivity::class.java)
        .putExtra(EXTRA_DEST, DEST_IMAGE)
        .putExtra(ImageDetailActivity.EXTRA_TITLE, titleRes)
        .putExtra(ImageDetailActivity.EXTRA_IMAGE, imageRes)
        .putExtra(ImageDetailActivity.EXTRA_DESC, descRes)
        .putExtra(ImageDetailActivity.EXTRA_RATIO, ratio)

    fun detailIntent(context: Context, source: Intent): Intent {
        return when (source.getStringExtra(EXTRA_DEST)) {
            DEST_EMOTE -> EmoteDetailActivity.intentFrom(context, source)
            else -> ImageDetailActivity.intentFrom(context, source)
        }
    }
}
