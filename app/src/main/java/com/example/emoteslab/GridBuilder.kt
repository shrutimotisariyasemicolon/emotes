package com.example.emoteslab

import android.app.Activity
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Space
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.updateLayoutParams
import com.example.emoteslab.ads.ListNativeAdHelper

data class TileSpec(
    val drawableRes: Int,
    val contentDescriptionRes: Int,
    val ratio: String = "H,471:510",
    val onClick: () -> Unit
)

object GridBuilder {

    fun fill(
        context: Context,
        container: LinearLayout,
        items: List<TileSpec>,
        gapPx: Int,
        activity: Activity? = null,
        insertListAds: Boolean = false
    ) {
        container.removeAllViews()
        val inflater = LayoutInflater.from(context)
        val sw = context.resources.configuration.screenWidthDp
        val interval = ListNativeAdHelper.gridAdInterval(sw)
        val firstAdAfter = ListNativeAdHelper.gridFirstAdAfter(sw)

        var index = 0
        var cardsAdded = 0
        while (index < items.size) {
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).also { if (index > 0) it.topMargin = gapPx }
            }

            val left = items[index]
            row.addView(createTile(inflater, context, left, gapPx, isLeft = true))
            index++
            cardsAdded++

            if (index < items.size) {
                row.addView(createTile(inflater, context, items[index], gapPx, isLeft = false))
                index++
                cardsAdded++
            } else {
                row.addView(Space(context).apply {
                    layoutParams = LinearLayout.LayoutParams(0, 1, 1f).also {
                        it.marginStart = gapPx / 2
                    }
                })
            }
            container.addView(row)

            if (insertListAds && activity != null &&
                ListNativeAdHelper.shouldInsertAfterCard(
                    cardsAdded - 1,
                    items.size,
                    interval,
                    firstAdAfter
                )
            ) {
                ListNativeAdHelper.insertInLinearList(container, inflater, gapPx)
            }
        }

        if (insertListAds && activity != null) {
            ListNativeAdHelper.finishInsertions(activity)
        }
    }

    private fun createTile(
        inflater: LayoutInflater,
        context: Context,
        item: TileSpec,
        gapPx: Int,
        isLeft: Boolean
    ): View {
        val root = inflater.inflate(R.layout.include_tile_card, null, false)
        val params = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        if (isLeft) params.marginEnd = gapPx / 2 else params.marginStart = gapPx / 2
        root.layoutParams = params

        val image = root.findViewById<ImageView>(R.id.img_tile)
        image.setImageResource(item.drawableRes)
        image.contentDescription = context.getString(item.contentDescriptionRes)
        image.updateLayoutParams<ConstraintLayout.LayoutParams> {
            dimensionRatio = item.ratio
        }
        image.setOnClickListener { item.onClick() }
        return root
    }
}
