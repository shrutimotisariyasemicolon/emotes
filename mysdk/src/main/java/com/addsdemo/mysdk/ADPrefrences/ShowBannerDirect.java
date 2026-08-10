package com.addsdemo.mysdk.ADPrefrences;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.LinearLayout;

import com.addsdemo.mysdk.R;
import com.addsdemo.mysdk.model.RemoteConfigModel;

public class ShowBannerDirect extends LinearLayout {

    public static RemoteConfigModel remoteConfigModel = MyApp.ad_preferences.getRemoteConfig();

    public ShowBannerDirect(Context context) {
        super(context);
        init(context);
    }

    public ShowBannerDirect(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public ShowBannerDirect(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        inflater.inflate(R.layout.placeholder_banner, this, true);

        LinearLayout llline_full = findViewById(R.id.llline_full);
        LinearLayout llnative_full = findViewById(R.id.llnative_full);
        NativeBanner_Ads.NativeBanner_Show(context, llnative_full, llline_full);
    }

}
