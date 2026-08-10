# Unify Ad Button Corner Radii to 30dp or 90dp

The goal is to ensure all ad-related buttons and backgrounds adhere to the design system's "common radius" rule: **30dp (Standard)** or **90dp (Pill)**.

## User Review Required

> [!IMPORTANT]
> I will be updating various ad-related drawables and layouts to use either `30dp` or `90dp`. Most CTA buttons will be set to `90dp` (pill) to match the existing `ads_button.xml` and `UtilsClass.java` logic.

## Proposed Changes

### `mysdk` module

#### [MODIFY] [ads_button22.xml](file:///E:/Vishvas/Android Project/SS-089-FFEMLT/mysdk/src/main/res/drawable/ads_button22.xml)
Change radius from `@dimen/_12sdp` to `30dp`.

#### [MODIFY] [ad_bg.xml](file:///E:/Vishvas/Android Project/SS-089-FFEMLT/mysdk/src/main/res/drawable/ad_bg.xml)
Change radius from `@dimen/_20sdp` to `30dp`.

#### [MODIFY] [bg_internet_button.xml](file:///E:/Vishvas/Android Project/SS-089-FFEMLT/mysdk/src/main/res/drawable/bg_internet_button.xml)
Change radius from `14dp` to `30dp`.

#### [MODIFY] [bg_internet_dialog_standard.xml](file:///E:/Vishvas/Android Project/SS-089-FFEMLT/mysdk/src/main/res/drawable/bg_internet_dialog_standard.xml)
Change radius from `20dp` to `30dp`.

#### [MODIFY] [bgof_edittxt.xml](file:///E:/Vishvas/Android Project/SS-089-FFEMLT/mysdk/src/main/res/drawable/bgof_edittxt.xml)
Change radius from `@dimen/_20sdp` to `30dp`.

#### [MODIFY] [placement_bg.xml](file:///E:/Vishvas/Android Project/SS-089-FFEMLT/mysdk/src/main/res/drawable/placement_bg.xml)
Change radius from `@dimen/_10sdp` to `30dp`.

### `app` module

#### [MODIFY] FB Native Layouts
Update `app:cardCornerRadius` from `@dimen/_43sdp` or `@dimen/_42sdp` to `30dp` in the following files:
- [fb_native_large.xml](file:///E:/Vishvas/Android Project/SS-089-FFEMLT/app/src/main/res/layout/fb_native_large.xml)
- [fb_native_large2.xml](file:///E:/Vishvas/Android Project/SS-089-FFEMLT/app/src/main/res/layout/fb_native_large2.xml)
- [fb_native_medium.xml](file:///E:/Vishvas/Android Project/SS-089-FFEMLT/app/src/main/res/layout/fb_native_medium.xml)
- [fb_native_medium2.xml](file:///E:/Vishvas/Android Project/SS-089-FFEMLT/app/src/main/res/layout/fb_native_medium2.xml)
- [fb_native_mid_medium.xml](file:///E:/Vishvas/Android Project/SS-089-FFEMLT/app/src/main/res/layout/fb_native_mid_medium.xml)
- [fb_native_small.xml](file:///E:/Vishvas/Android Project/SS-089-FFEMLT/app/src/main/res/layout/fb_native_small.xml)
- [fb_onboarding_native_large.xml](file:///E:/Vishvas/Android Project/SS-089-FFEMLT/app/src/main/res/layout/fb_onboarding_native_large.xml)
- [res/layout-sw600dp/fb_native_large.xml](file:///E:/Vishvas/Android Project/SS-089-FFEMLT/app/src/main/res/layout-sw600dp/fb_native_large.xml)
- [res/layout-sw600dp/fb_native_medium.xml](file:///E:/Vishvas/Android Project/SS-089-FFEMLT/app/src/main/res/layout-sw600dp/fb_native_medium.xml)
- [res/layout-sw600dp/fb_native_small.xml](file:///E:/Vishvas/Android Project/SS-089-FFEMLT/app/src/main/res/layout-sw600dp/fb_native_small.xml)

## Verification Plan

### Manual Verification
- I will check the visual appearance of ad buttons in the layout previews where possible.
- Ensure that no other random values (like 10, 12, 14, 20) are used for ad-related corners.
