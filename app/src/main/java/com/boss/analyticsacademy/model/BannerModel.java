package com.boss.analyticsacademy.model;

import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.google.firebase.database.DatabaseReference;

import java.io.Serializable;
import java.util.List;

public class BannerModel implements Serializable {

    private String idBanner;
    private String titulo;
    private String image;
    private List<String> fotos;
    private boolean ativo;
    private int order;
    private long dataInicio;
    private long dataFim;

    public BannerModel() {
        DatabaseReference bannerRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("meus_banners");
        setIdBanner(bannerRef.push().getKey());
    }

    public void salvar(){

        String idUsuario = ConfiguracaoFirebase.getIdUsuario();

        DatabaseReference db = ConfiguracaoFirebase.getFirebaseDatabase();

        db.child("meus_banners")
                .child(idUsuario)
                .child(getIdBanner())
                .setValue(this);

        db.child("banners")
                .child(getIdBanner())
                .setValue(this);

        if (isAtivo()) {

            db.child("banners_publicos")
                    .child(getIdBanner())
                    .setValue(true);

        } else {

            db.child("banners_publicos")
                    .child(getIdBanner())
                    .removeValue();

        }
    }


    public List<String> getFotos() {return fotos;}

    public void setFotos(List<String> fotos) {
        this.fotos = fotos;
    }

    public int getOrder() {return order;}
    public void setOrder(int order) {this.order = order;}

    public String getIdBanner() {
        return idBanner;
    }

    public void setIdBanner(String idBanner) {
        this.idBanner = idBanner;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Boolean isAtivo() {
        return ativo;
    }
    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public long getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(long dataInicio) {
        this.dataInicio = dataInicio;
    }

    public long getDataFim() {
        return dataFim;
    }

    public void setDataFim(long dataFim) {
        this.dataFim = dataFim;
    }

    // resto igual
}