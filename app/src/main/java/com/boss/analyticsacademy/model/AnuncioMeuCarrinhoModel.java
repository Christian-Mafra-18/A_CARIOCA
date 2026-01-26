package com.boss.analyticsacademy.model;


import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.google.firebase.database.DatabaseReference;

import java.util.List;

public class AnuncioMeuCarrinhoModel {
    private String idAnuncio;
    private String titulo;
    private String valorString;
    private long valorCentavos;    // Ex: 125000
    private Boolean checkedCarrinho;
    private String urlImage;
    private String estado;
    private String categoria;
    private int totalItem;
    private String contrato;
    private Double peso;

    public AnuncioMeuCarrinhoModel() {
        DatabaseReference anuncioMeuCarrionhoRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("meu_carrinho");
        setIdAnuncio(anuncioMeuCarrionhoRef.push().getKey());
    }

    public void salvar() {
        String idUsuario = ConfiguracaoFirebase.getIdUsuario();

        DatabaseReference carrinhoRef = ConfiguracaoFirebase
                .getFirebaseDatabase()
                .child("meu_carrinho")
                .child(idUsuario)
                .child(idAnuncio);

        carrinhoRef.setValue(this);
    }
    public void remover() {
        String idUsuario = ConfiguracaoFirebase.getIdUsuario();

        DatabaseReference carrinhoRef = ConfiguracaoFirebase
                .getFirebaseDatabase()
                .child("meu_carrinho")
                .child(idUsuario)
                .child(this.idAnuncio);

        carrinhoRef.removeValue();
    }


    public Double getPeso() {
        return peso;
    }
    public void setPeso(Double peso) {
        this.peso = peso;
    }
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

    public String getValorString() {
        return valorString;
    }

    public void setValorString(String valorString) {
        this.valorString = valorString;
    }

    public long getValorCentavos() {
        return valorCentavos;
    }

    public void setValorCentavos(long valorCentavos) {
        this.valorCentavos = valorCentavos;
    }

    public Boolean getCheckedCarrinho() {
        return checkedCarrinho;
    }

    public void setCheckedCarrinho(Boolean checkedCarrinho) {
        this.checkedCarrinho = checkedCarrinho;
    }

    public String getUrlImage() {
        return urlImage;
    }

    public void setUrlImage(String urlImage) {
        this.urlImage = urlImage;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public int getTotalItem() {
        return totalItem;
    }

    public void setTotalItem(int totalItem) {
        this.totalItem = totalItem;
    }

    public String getContrato() {
        return contrato;
    }

    public void setContrato(String contrato) {
        this.contrato = contrato;
    }
}

