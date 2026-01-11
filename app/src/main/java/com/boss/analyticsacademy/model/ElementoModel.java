package com.boss.analyticsacademy.model;

public class ElementoModel {
    private String simbolo;
    private String nome;
    private int numeroAtomico;
    private double massaAtomica;
    private int grupo;
    private int periodo;
    private int linha;
    private int coluna;
    private String grupo_de_elementos;

    private String imagem;
    private Boolean radioativo;
    private String distribuicaoEletronica;

    public ElementoModel(String simbolo, String nome, int numeroAtomico, double massaAtomica,
                         int grupo, int periodo, int linha, int coluna,
                         String grupo_de_elementos, String imagem, String distribuicaoEletronica, Boolean radioatividade) {
        this.simbolo = simbolo;
        this.nome = nome;
        this.numeroAtomico = numeroAtomico;
        this.massaAtomica = massaAtomica;
        this.grupo = grupo;
        this.periodo = periodo;
        this.linha = linha;
        this.coluna = coluna;
        this.grupo_de_elementos = grupo_de_elementos;
        this.imagem = imagem;
        this.distribuicaoEletronica = distribuicaoEletronica;
        this.radioativo = radioatividade;
    }

    public Boolean getRadioativo() {
        return radioativo;
    }

    public void setRadioativo(Boolean radioativo) {
        this.radioativo = radioativo;
    }

    public String getImagem() { return imagem; }
    public String getGrupo_de_elementos() { return grupo_de_elementos; }
    public String getSimbolo() { return simbolo; }
    public String getNome() { return nome; }
    public int getNumeroAtomico() { return numeroAtomico; }
    public Double getMassaAtomica() { return massaAtomica; }
    public int getGrupo() { return grupo; }
    public int getPeriodo() { return periodo; }
    public int getLinha() { return linha; }
    public int getColuna() { return coluna; }

    public String getGetDistribuicaoEletronica() { return distribuicaoEletronica; }
}
