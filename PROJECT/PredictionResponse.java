package com.example.rose;

import com.google.gson.annotations.SerializedName;

public class PredictionResponse {

    // These names match the Python JSON exactly
    @SerializedName("condition")
    private String condition;

    @SerializedName("severity")
    private String severity;

    @SerializedName("reason")
    private String reason;

    @SerializedName("action")
    private String action;

    @SerializedName("soil_type")
    private String soilType;

    // Default constructor (Recommended best practice for Gson)
    public PredictionResponse() {
    }

    // --- GETTERS ---
    public String getCondition() { return condition; }
    public String getSeverity() { return severity; }
    public String getReason() { return reason; }
    public String getAction() { return action; }
    public String getSoilType() { return soilType; }

    // --- SETTERS ---
    public void setCondition(String condition) { this.condition = condition; }
    public void setSeverity(String severity) { this.severity = severity; }
    public void setReason(String reason) { this.reason = reason; }
    public void setAction(String action) { this.action = action; }
    public void setSoilType(String soilType) { this.soilType = soilType; }

    // --- DEBUGGING HELPER ---
    // This allows you to print the response easily in Logcat
    @Override
    public String toString() {
        return "PredictionResponse{" +
                "condition='" + condition + '\'' +
                ", severity='" + severity + '\'' +
                ", reason='" + reason + '\'' +
                ", action='" + action + '\'' +
                ", soilType='" + soilType + '\'' +
                '}';
    }
}