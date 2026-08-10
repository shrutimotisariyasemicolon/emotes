package com.addsdemo.mysdk.utils;

import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.core.content.res.ResourcesCompat;

import com.addsdemo.mysdk.R;

/**
 * Applies Google Sans typeface to ad / SDK chrome text.
 */
public final class AdFontUtils {

    private AdFontUtils() {
    }

    /** @deprecated Use {@link #applyGoogleSans(View)}. */
    @Deprecated
    public static void applyRajdhani(View root) {
        applyGoogleSans(root);
    }

    /** @deprecated Use {@link #applyGoogleSans(View)}. */
    @Deprecated
    public static void applyPoppins(View root) {
        applyGoogleSans(root);
    }

    public static void applyGoogleSans(View root) {
        if (root == null) {
            return;
        }
        if (root instanceof TextView) {
            applyToTextView((TextView) root);
            return;
        }
        if (root instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) root;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                applyGoogleSans(viewGroup.getChildAt(i));
            }
        }
    }

    private static void applyToTextView(TextView textView) {
        Typeface current = textView.getTypeface();
        int style = current != null ? current.getStyle() : Typeface.NORMAL;
        boolean bold = (style & Typeface.BOLD) != 0 || textView.getPaint().isFakeBoldText();

        int fontRes;
        if (bold) {
            fontRes = R.font.googlesans_bold;
        } else if (isMediumWeight(textView)) {
            fontRes = R.font.googlesans_medium;
        } else {
            fontRes = R.font.googlesans_regular;
        }

        Typeface googleSans = ResourcesCompat.getFont(textView.getContext(), fontRes);
        if (googleSans != null) {
            textView.setTypeface(googleSans);
            textView.setPaintFlags(textView.getPaintFlags() & (~Paint.FAKE_BOLD_TEXT_FLAG));
        }
    }

    private static boolean isMediumWeight(TextView textView) {
        CharSequence text = textView.getText();
        if (text != null && text.length() <= 3) {
            return true;
        }
        float textSizeSp = textView.getTextSize() / textView.getResources().getDisplayMetrics().scaledDensity;
        return textSizeSp <= 11f;
    }
}
