package com.boss.analyticsacademy.model;

import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.google.firebase.database.DatabaseReference;

import java.util.List;

public class BannerModel {

    private String idBanner;
    private String image;
    private String titulo;
    private String description;
    private List<String> fotos;

    public BannerModel() {
        DatabaseReference bannerRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("meus_banners");
        setIdBanner(bannerRef.push().getKey());
    }

    public void salvar(){
        String idUsuario = ConfiguracaoFirebase.getIdUsuario();
        DatabaseReference bannerRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("meus_banners");

        bannerRef.child(idUsuario)
                .child(getIdBanner())
                .setValue(this);

        salvarPublico();
    }
    public void salvarPublico(){

        DatabaseReference bannerRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("banners");

        bannerRef.child(getIdBanner())
                .setValue(this);
    }

    public List<String> getFotos() {return fotos;}

    public void setFotos(List<String> fotos) {
        this.fotos = fotos;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    // resto igual
}