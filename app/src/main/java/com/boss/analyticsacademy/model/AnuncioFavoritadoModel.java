package com.boss.analyticsacademy.model;

public class AnuncioFavoritadoModel {

    private String idAnuncio;
    private boolean selecionadoParaRemocao = false; // Para o modo de edição

    public AnuncioFavoritadoModel() {
        // Construtor vazio necessário para o Firebase
    }

    public AnuncioFavoritadoModel(String idAnuncio) {
        this.idAnuncio = idAnuncio;
    }

    public String getIdAnuncio() {
        return idAnuncio;
    }

    public void setIdAnuncio(String idAnuncio) {
        this.idAnuncio = idAnuncio;
    }

    public boolean isSelecionadoParaRemocao() {
        return selecionadoParaRemocao;
    }

    public void setSelecionadoParaRemocao(boolean selecionadoParaRemocao) {
        this.selecionadoParaRemocao = selecionadoParaRemocao;
    }
}