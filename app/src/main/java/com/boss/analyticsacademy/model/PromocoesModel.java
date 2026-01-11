package com.boss.analyticsacademy.model;

public class PromocoesModel {
    private String imagem_url, descricao;

    public PromocoesModel(String imagem_url, String descricao) {
        this.imagem_url = imagem_url;
        this.descricao = descricao;
    }

    public String getImagem_url() {
        return imagem_url;
    }

    public void setImagem_url(String imagem_url) {
        this.imagem_url = imagem_url;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}
