package com.boss.analyticsacademy.model;

import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.google.firebase.database.DatabaseReference;

import java.util.List;

public class CategoriaModel {
    private String idCategoria;
    private String image;
    private String titulo;
    private Boolean ativo;
    private List<String> fotos;

    public CategoriaModel() {
        DatabaseReference categoriaRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("minhas_categorias");
        setIdCategoria(categoriaRef.push().getKey());
    }

    // Construtor para criar uma nova categoria com um ID gerado
    public CategoriaModel(String image, String titulo, Boolean ativo, List<String> fotos) {
        DatabaseReference categoriaRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("minhas_categorias");
        this.idCategoria = categoriaRef.push().getKey();
        this.image = image;
        this.titulo = titulo;
        this.ativo = ativo;
        this.fotos = fotos;
    }

    public void salvar(){
        String idUsuario = ConfiguracaoFirebase.getIdUsuario();
        DatabaseReference categoriaRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("minhas_categorias");

        categoriaRef.child(idUsuario)
                .child(getIdCategoria())
                .setValue(this);

        salvarPublico();
    }
    public void salvarPublico(){

        DatabaseReference categoriaRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("categorias");

        categoriaRef.child(getIdCategoria())
                .setValue(this);
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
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
