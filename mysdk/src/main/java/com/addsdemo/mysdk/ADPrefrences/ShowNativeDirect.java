package com.addsdemo.mysdk.ADPrefrences;

import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.LinearLayout;

import com.addsdemo.mysdk.R;
import com.addsdemo.mysdk.model.RemoteConfigModel;

public class ShowNativeDirect extends LinearLayout {

    public static RemoteConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();


    public ShowNativeDirect(Context context) {
        super(context);
        init(context, null);
    }

    public ShowNativeDirect(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context, attrs);
    }

    public ShowNativeDirect(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs);
    }

    private boolean showAd = true; // Variable to store the custom attribute

    private void init(Context context, AttributeSet attrs) {
        if (attrs != null) {
            // Retrieve the custom attribute
            TypedArray a = context.getTheme().obtainStyledAttributes(attrs, R.styleable.ShowNativeDirect, 0, 0);
            try {
                showAd = a.getBoolean(R.styleable.ShowNativeDirect_showAd, true); // Default to true
            } finally {
                a.recycle();
            }
        }
        boolean shouldShowAds = (remoteConfigModel.isOnboardingAdShow()) || showAd;
        if (shouldShowAds) {
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

            if (remoteConfigModel.getNativeAdConfig().getNativeTypeOther().equalsIgnoreCase("large")) {
                inflater.inflate(R.layout.placeholder_native_large, this, true);

                LinearLayout llline_full = findViewById(R.id.llline_full);
                LinearLayout llnative_full = findViewById(R.id.llnative_full);
                LinearLayout lineads = findViewById(R.id.lineads);
                NativeAds_Class.NativeFull_Show(context, llnative_full, llline_full,lineads, "large");
            } else if (remoteConfigModel.getNativeAdConfig().getNativeTypeOther().equalsIgnoreCase("medium")) {
                inflater.inflate(R.layout.placeholder_native_medium, this, true);

                LinearLayout llline_full = findViewById(R.id.llline_full);
                LinearLayout llnative_full = findViewById(R.id.llnative_full);
                LinearLayout lineads = findViewById(R.id.lineads);
                NativeAds_Class.NativeFull_Show(context, llnative_full, llline_full,lineads, "medium");
            } else if (remoteConfigModel.getNativeAdConfig().getNativeTypeOther().equalsIgnoreCase("mid_medium")) {
                inflater.inflate(R.layout.placeholder_native_mid_medium, this, true);

                LinearLayout llline_full = findViewById(R.id.llline_full);
                LinearLayout llnative_full = findViewById(R.id.llnative_full);
                LinearLayout lineads = findViewById(R.id.lineads);
                NativeAds_Class.NativeFull_Show(context, llnative_full, llline_full,lineads, "medium");
            } else {
                inflater.inflate(R.layout.placeholder_native_small, this, true);

                LinearLayout llline_full = findViewById(R.id.llline_full);
                LinearLayout llnative_full = findViewById(R.id.llnative_full);
                LinearLayout lineads = findViewById(R.id.lineads);
                NativeAds_Class.NativeFull_Show(context, llnative_full, llline_full,lineads, "small");
            }
        }


    }
}