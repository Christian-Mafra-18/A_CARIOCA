package com.boss.analyticsacademy.model;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.boss.analyticsacademy.CalculatorEngine;
import com.boss.analyticsacademy.utils.HistoryRepository;

import java.util.List;

public class CalculatorViewModel extends ViewModel {

    private final HistoryRepository historyRepository = new HistoryRepository();

    private final MutableLiveData<CalculationResult> resultLiveData =
            new MutableLiveData<>();

    private boolean isRadMode = true;

    public enum NotationMode {
        FIX, SCI, NORM
    }

    private NotationMode notationMode = NotationMode.NORM;
    private int fixedDecimals = 0;
    private int scientificDigits = 6; // valor default (ex: Casio usa 6)
    private String currentExpression = "";
    private String lastAnswer = "0";
    private int scientificDecimals = 4;

    private boolean awaitingFixPrecision = false;
    private boolean awaitingSciPrecision = false;


    public void setScientificDigits(int digits) {
        if (digits < 1 || digits > 9) return;
        this.scientificDigits = digits;
        calculateInternal(false);
    }

    public int getScientificDigits() {
        return scientificDigits;
    }


    // ---------- CONFIGURAÇÕES ----------
    public void setAngleMode(boolean isRad) {
        this.isRadMode = isRad;
        calculateInternal(false);
    }

    public void setNotationMode(NotationMode mode) {
        this.notationMode = mode;
        calculateInternal(false);
    }
    public void setScientificDecimals(int decimals) {
        if (decimals < 1 || decimals > 9) return;

        this.scientificDecimals = decimals;
        calculateInternal(false);
    }

    public void setFixedDecimals(int decimals) {
        if (decimals < 1 || decimals > 9) return;
        this.fixedDecimals = decimals;
        calculateInternal(false);
    }

    // ---------- EXPRESSÃO ----------
    public void setExpression(String expr) {
        this.currentExpression = expr;
    }

    public void calculateFromEquals() {
        calculateInternal(true);
    }

    public void calculateFromHistory() {
        calculateInternal(false);
    }

    // ---------- CÁLCULO CENTRAL ----------
    private void calculateInternal(boolean fromEquals) {

        CalculationResult result =
                CalculatorEngine.evaluate(
                        currentExpression,
                        isRadMode,
                        notationMode,
                        fixedDecimals,
                        scientificDecimals,
                        lastAnswer
                );

        resultLiveData.setValue(result);

        if (fromEquals && !result.isError()) {
            lastAnswer = result.getRawValue();
            historyRepository.add(
                    new HistoryItem(
                            currentExpression,
                            result.getRawValue(),
                            false,
                            false
                    )
            );
        }
    }
    public String getLastAnswer() {
        return lastAnswer;
    }


    // ---------- OBSERVABLES ----------
    public LiveData<CalculationResult> getResult() {
        return resultLiveData;
    }

    public List<HistoryItem> getHistory() {
        return historyRepository.getAll();
    }
}
