package com.addsdemo.mysdk

import android.app.Activity
import android.app.Dialog
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window

object StartUtils {

    @JvmStatic
    fun createDialog(context: Activity, any: Int): Dialog {

        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(any)
        dialog.setCancelable(false)
        dialog.setCanceledOnTouchOutside(false)

        val window = dialog.window
        if (window != null) {
            window.setBackgroundDrawableResource(R.color.transparent)

            val wlp = window.attributes
            wlp.gravity = Gravity.CENTER
            wlp.dimAmount = 0.75f
            window.attributes = wlp

            window.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        return dialog
    }
}