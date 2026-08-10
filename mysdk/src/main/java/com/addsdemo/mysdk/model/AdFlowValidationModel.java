package com.addsdemo.mysdk.model;

import com.google.gson.annotations.SerializedName;

public class AdFlowValidationModel {

    @SerializedName("isAdShow")
    private boolean isAdShow;

    @SerializedName("organicUser_AdFlow")
    private String organicUserAdFlow;

    @SerializedName("isOrganic_UserScreenShow")
    private boolean isOrganicUserScreenShow;

    // ===== Getters =====
    public boolean isAdShow() {
        return isAdShow;
    }

    public String getOrganicUserAdFlow() {
        return organicUserAdFlow;
    }

    public boolean isOrganicUserScreenShow() {
        return isOrganicUserScreenShow;
    }

    // ===== Setters =====
    public void setAdShow(boolean adShow) {
        isAdShow = adShow;
    }

    public void setOrganicUserAdFlow(String organicUserAdFlow) {
        this.organicUserAdFlow = organicUserAdFlow;
    }

    public void setOrganicUserScreenShow(boolean organicUserScreenShow) {
        isOrganicUserScreenShow = organicUserScreenShow;
    }

    @Override
    public String toString() {
        return "AdFlowValidationModel{" +
                "isAdShow=" + isAdShow +
                ", organicUserAdFlow='" + organicUserAdFlow + '\'' +
                ", isOrganicUserScreenShow=" + isOrganicUserScreenShow +
                '}';
    }
}