package com.boss.analyticsacademy.model;

public class CalculationResult {
    private final boolean isError;
    private final String display;
    private final String exponent;
    private final String rawValue;
    public CalculationResult(boolean isError, String display, String exponent, String rawValue) {
        this.isError = isError;
        this.display = display;
        this.exponent = exponent;
        this.rawValue = rawValue;
    }

    public boolean isError() { return isError; }
    public String getDisplay() { return display; }
    public String getExponent() { return exponent; }
    public String getRawValue() { return rawValue; }
}