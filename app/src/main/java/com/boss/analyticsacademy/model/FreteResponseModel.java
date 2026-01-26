package com.boss.analyticsacademy.model;

import com.google.gson.annotations.SerializedName;

public class FreteResponseModel {

    private double valor;
    private int prazo;
    private String servico;

    public double getValor() {
        return valor;
    }

    public int getPrazo() {
        return prazo;
    }

    public String getServico() {
        return servico;
    }
}
