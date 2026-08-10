package com.addsdemo.mysdk.ADPrefrences;


import static com.addsdemo.mysdk.ADPrefrences.NativeAds_Class.remoteConfigModel;

import android.app.Activity;
import android.app.Dialog;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;

import com.addsdemo.mysdk.R;
import com.addsdemo.mysdk.utils.UtilsClass;


public class Premium_Utils {

//    public static Dialog dialog;
//
//    public static void pdialog(Context context) {
//        try {
//            if (dialog != null)
//                if (dialog.isShowing())
//                    //dialog.dismiss();
//                    return;
//            dialog = new Dialog(context);
//            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
//            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
//            dialog.setContentView(R.layout.loader_progressbar);
//            dialog.getWindow().setLayout(RelativeLayout.LayoutParams.MATCH_PARENT, RelativeLayout.LayoutParams.MATCH_PARENT);
//            dialog.setCancelable(false);
//            dialog.show();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    public static void pdialog_dismiss() {
//        try {
//            if (dialog.isShowing())
//                dialog.dismiss();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }


    private static Dialog dialogFullScreen = null;
    public static void getFullScreenDialog(Activity activity) {
        try {
            // Prefer the requesting activity — MyApp.getActivity() can be a different screen mid-navigation.
            Activity host = activity;
            if (host == null || host.isFinishing()) {
                host = MyApp.getActivity();
            }
            if (host == null || host.isFinishing()) {
                return;
            }
            if (dialogFullScreen == null) {
                dialogFullScreen = new Dialog(host);

                // Remove the title
                dialogFullScreen.requestWindowFeature(Window.FEATURE_NO_TITLE);

                // Set the content view
                dialogFullScreen.setContentView(R.layout.loading_dialog_fullscreen);

                // Prevent cancellation
                dialogFullScreen.setCancelable(false);
                dialogFullScreen.setCanceledOnTouchOutside(false);

                // Configure the dialog window
                Window window = dialogFullScreen.getWindow();
                if (window != null) {
                    window.setBackgroundDrawableResource(android.R.color.transparent);

                    WindowManager.LayoutParams layoutParams = window.getAttributes();
                    layoutParams.gravity = Gravity.CENTER; // Center the dialog
                    layoutParams.dimAmount = 0.75f;        // Background dim amount
                    window.setAttributes(layoutParams);

                    window.setLayout(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    );
                }

                // Show or hide the progress layout based on a condition
                LinearLayout lnLoadingProgress = dialogFullScreen.findViewById(R.id.ln_loadingprogress);
                if (lnLoadingProgress != null) {
                    if ("Load".equals(remoteConfigModel.getAdsLoadType())) {
                        lnLoadingProgress.setVisibility(View.VISIBLE);
                    } else {
                        lnLoadingProgress.setVisibility(View.GONE);
                    }
                }
                dialogFullScreen.show();
            }
        }catch (Exception e) {

        }

    }

    public static void DismissFullScreenDialog() {
        try {
            if (dialogFullScreen != null  && dialogFullScreen.isShowing()) {
                LinearLayout ln_loadingprogress = dialogFullScreen.findViewById(R.id.ln_loadingprogress);
                ln_loadingprogress.setVisibility(View.GONE);
                if (dialogFullScreen.isShowing()) {
                    dialogFullScreen.dismiss();
                }
                dialogFullScreen = null;
            }
        }catch (IllegalArgumentException | IllegalStateException ignored) {

        }

    }

}
