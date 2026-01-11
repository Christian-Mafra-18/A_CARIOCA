package com.boss.analyticsacademy.model;

public class ItemCarrinhoModel {

    private String idAnuncio;
    private String titulo;
    private int preco;          // em centavos
    private int quantidade;
    private String imagem;      // imagem principal
    private String vendedorId;
    private long dataAdicionado;

    //  Construtor vazio (OBRIGATÓRIO para Firebase)
    public ItemCarrinhoModel() {
    }

    //  Construtor completo
    public ItemCarrinhoModel(String idAnuncio,
                             String titulo,
                             int preco,
                             int quantidade,
                             String imagem,
                             String vendedorId,
                             long dataAdicionado) {
        this.idAnuncio = idAnuncio;
        this.titulo = titulo;
        this.preco = preco;
        this.quantidade = quantidade;
        this.imagem = imagem;
        this.vendedorId = vendedorId;
        this.dataAdicionado = dataAdicionado;
    }

    //  Getters e Setters

    public String getIdAnuncio() {
        return idAnuncio;
    }

    public void setIdAnuncio(String idAnuncio) {
        this.idAnuncio = idAnuncio;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public int getPreco() {
        return preco;
    }

    public void setPreco(int preco) {
        this.preco = preco;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public String getImagem() {
        return imagem;
    }

    public void setImagem(String imagem) {
        this.imagem = imagem;
    }

    public String getVendedorId() {
        return vendedorId;
    }

    public void setVendedorId(String vendedorId) {
        this.vendedorId = vendedorId;
    }

    public long getDataAdicionado() {
        return dataAdicionado;
    }

    public void setDataAdicionado(long dataAdicionado) {
        this.dataAdicionado = dataAdicionado;
    }
}
