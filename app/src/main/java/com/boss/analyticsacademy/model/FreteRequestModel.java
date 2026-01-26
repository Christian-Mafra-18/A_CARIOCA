package com.boss.analyticsacademy.model;

import com.google.gson.annotations.SerializedName;

public class FreteRequestModel {

    @SerializedName("cep_origem")
    private String cepOrigem;

    @SerializedName("cep_destino")
    private String cepDestino;

    private double peso;
    private int comprimento;
    private int altura;
    private int largura;
    private double valor;
    private String servico;

    public FreteRequestModel(String cepOrigem, String cepDestino, double peso, int comprimento, int altura, int largura, double valor, String servico) {
        this.cepOrigem = cepOrigem;
        this.cepDestino = cepDestino;
        this.peso = peso;
        this.comprimento = comprimento;
        this.altura = altura;
        this.largura = largura;
        this.valor = valor;
        this.servico = servico;
    }

    // getters se precisar
}
