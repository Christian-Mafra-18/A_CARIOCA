package com.boss.analyticsacademy.model;

import android.widget.ImageView;

public class HankingPosicoesModel {
    private String nome;
    private Integer posicao, pontuacao;
    private int img;

    public HankingPosicoesModel(String nome, Integer posicao, Integer pontuacao, int img) {
        this.nome = nome;
        this.posicao = posicao;
        this.pontuacao = pontuacao;
        this.img = img;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getPosicao() {
        return posicao;
    }

    public void setPosicao(Integer posicao) {
        this.posicao = posicao;
    }

    public Integer getPontuacao() {
        return pontuacao;
    }

    public void setPontuacao(Integer pontuacao) {
        this.pontuacao = pontuacao;
    }

    public int getImg() {
        return img;
    }

    public void setImg(int img) {
        this.img = img;
    }
}
