package com.boss.analyticsacademy.model;

import java.util.List;

public class ComentariosModel {

    private String comentarioId;
    private String autorId;
    private String autorNome;
    private String autorFoto;
    private String produtoId;
    private float avaliacao;
    private String comentario;
    private List<String> midias;
    private List<String> usuariosQueCurtiram;
    private boolean aprovado;
    private long timestamp;

    public ComentariosModel() {
    }

    public ComentariosModel(String comentarioId, String autorId, String autorNome, String autorFoto, String produtoId, float avaliacao, String comentario, List<String> midias, List<String> usuariosQueCurtiram, boolean aprovado, long timestamp) {
        this.comentarioId = comentarioId;
        this.autorId = autorId;
        this.autorNome = autorNome;
        this.autorFoto = autorFoto;
        this.produtoId = produtoId;
        this.avaliacao = avaliacao;
        this.comentario = comentario;
        this.midias = midias;
        this.aprovado = aprovado;
        this.timestamp = timestamp;
    }

    public String getComentarioId() {
        return comentarioId;
    }

    public void setComentarioId(String comentarioId) {
        this.comentarioId = comentarioId;
    }

    public String getAutorId() {
        return autorId;
    }

    public void setAutorId(String autorId) {
        this.autorId = autorId;
    }

    public String getAutorNome() {
        return autorNome;
    }

    public void setAutorNome(String autorNome) {
        this.autorNome = autorNome;
    }

    public String getAutorFoto() {
        return autorFoto;
    }

    public void setAutorFoto(String autorFoto) {
        this.autorFoto = autorFoto;
    }

    public String getProdutoId() {
        return produtoId;
    }

    public void setProdutoId(String produtoId) {
        this.produtoId = produtoId;
    }

    public float getAvaliacao() {
        return avaliacao;
    }

    public void setAvaliacao(float avaliacao) {
        this.avaliacao = avaliacao;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public List<String> getMidias() {
        return midias;
    }

    public void setMidias(List<String> midias) {
        this.midias = midias;
    }

    public List<String> getUsuariosQueCurtiram() {
        return usuariosQueCurtiram;
    }

    public void setUsuariosQueCurtiram(List<String> usuariosQueCurtiram) {
        this.usuariosQueCurtiram = usuariosQueCurtiram;
    }

    public boolean isAprovado() {
        return aprovado;
    }

    public void setAprovado(boolean aprovado) {
        this.aprovado = aprovado;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
