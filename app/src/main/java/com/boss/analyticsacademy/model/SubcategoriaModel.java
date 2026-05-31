package com.boss.analyticsacademy.model;

import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.google.firebase.database.DatabaseReference;

import java.util.List;

public class SubcategoriaModel {
    private String idCategoria;
    private String idSubcategoria;
    private String image;
    private String titulo;
    private Boolean ativo;
    private List<String> fotos;

    public SubcategoriaModel() {
        DatabaseReference subcategoriaRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("subcategorias");
        setIdSubcategoria(subcategoriaRef.push().getKey());
    }

    public void salvar(){
        DatabaseReference subcategoriaRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("categorias")
                .child(getIdCategoria())
                .child("subcategorias");

        subcategoriaRef.child(getIdSubcategoria())
                .setValue(this);

        salvarPublico();
    }

    private void salvarPublico() {
        DatabaseReference subcategoriaRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("subcategorias");

        subcategoriaRef.child(getIdSubcategoria())
                .setValue(this);

    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public String getIdSubcategoria() {
        return idSubcategoria;
    }

    public void setIdSubcategoria(String idSubcategoria) {
        this.idSubcategoria = idSubcategoria;
    }
    public String getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(String idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public List<String> getFotos() {
        return fotos;
    }

    public void setFotos(List<String> fotos) {
        this.fotos = fotos;
    }
}