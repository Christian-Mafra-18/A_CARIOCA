package com.boss.analyticsacademy.model.abstracts;

public abstract class AbstractPost {
    protected int foto;
    protected int foto2;
    protected String nome;
    protected String desc;
    protected String idVideo;

    public AbstractPost(int foto, String nome, String desc, String idVideo) {
        this.foto = foto;
        this.nome = nome;
        this.desc = desc;
        this.idVideo = idVideo;
    }

    public AbstractPost(int foto, int foto2) {
        this.foto = foto;
        this.foto2 = foto2;
    }

    public int getFoto() {
        return foto;
    }

    public void setFoto(int foto) {
        this.foto = foto;
    }
    public int getFoto2() {
        return foto2;
    }

    public void setFoto2(int foto2) {
        this.foto2 = foto2;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getIdVideo() {
        return idVideo;
    }

    public void setIdVideo(String idVideo) {
        this.idVideo = idVideo;
    }
}
