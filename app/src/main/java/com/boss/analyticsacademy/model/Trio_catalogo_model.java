package com.boss.analyticsacademy.model;

public class Trio_catalogo_model {
    private String titulo;
    private String nomeProduto1;
    private String nomeProduto2;
    private String nomeProduto3;
    private String precoProduto1;
    private String precoProduto2;
    private String precoProduto3;
    private int imagemProduto1;
    private int imagemProduto2;
    private int imagemProduto3;

    public Trio_catalogo_model(String titulo, String nomeProduto1, String nomeProduto2, String nomeProduto3, String precoProduto1, String precoProduto2, String precoProduto3, int imagemProduto1, int imagemProduto2, int imagemProduto3){
        this.titulo = titulo;
        this.nomeProduto1 = nomeProduto1;
        this.nomeProduto2 = nomeProduto2;
        this.nomeProduto3 = nomeProduto3;
        this.precoProduto1 = precoProduto1;
        this.precoProduto2 = precoProduto2;
        this.precoProduto3 = precoProduto3;
        this.imagemProduto1 = imagemProduto1;
        this.imagemProduto2 = imagemProduto2;
        this.imagemProduto3 = imagemProduto3;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getNomeProduto1() {
        return nomeProduto1;
    }

    public void setNomeProduto1(String nomeProduto1) {
        this.nomeProduto1 = nomeProduto1;
    }

    public String getNomeProduto2() {
        return nomeProduto2;
    }

    public void setNomeProduto2(String nomeProduto2) {
        this.nomeProduto2 = nomeProduto2;
    }

    public String getNomeProduto3() {
        return nomeProduto3;
    }

    public void setNomeProduto3(String nomeProduto3) {
        this.nomeProduto3 = nomeProduto3;
    }

    public String getPrecoProduto1() {
        return precoProduto1;
    }

    public void setPrecoProduto1(String precoProduto1) {
        this.precoProduto1 = precoProduto1;
    }

    public String getPrecoProduto2() {
        return precoProduto2;
    }

    public void setPrecoProduto2(String precoProduto2) {
        this.precoProduto2 = precoProduto2;
    }

    public String getPrecoProduto3() {
        return precoProduto3;
    }

    public void setPrecoProduto3(String precoProduto3) {
        this.precoProduto3 = precoProduto3;
    }

    public int getImagemProduto1() {
        return imagemProduto1;
    }

    public void setImagemProduto1(int imagemProduto1) {
        this.imagemProduto1 = imagemProduto1;
    }

    public int getImagemProduto2() {
        return imagemProduto2;
    }

    public void setImagemProduto2(int imagemProduto2) {
        this.imagemProduto2 = imagemProduto2;
    }

    public int getImagemProduto3() {
        return imagemProduto3;
    }

    public void setImagemProduto3(int imagemProduto3) {
        this.imagemProduto3 = imagemProduto3;
    }

}
