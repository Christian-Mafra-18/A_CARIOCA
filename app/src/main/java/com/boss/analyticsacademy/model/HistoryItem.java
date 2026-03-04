package com.boss.analyticsacademy.model;


public class HistoryItem {

    public final String expression;
    public final String result;
    public final boolean isError;
    public final boolean isPinned;

    public HistoryItem(String expression, String result,
                       boolean isError, boolean isPinned) {
        this.expression = expression;
        this.result = result;
        this.isError = isError;
        this.isPinned = isPinned;
    }
}