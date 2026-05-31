package com.boss.analyticsacademy.model;

import com.google.firebase.database.Exclude;

public class ChamadoModel {

    private String idChamado;
    private String idUsuario;
    private String assunto;
    private String descricao;
    private String status; // Ex: "Aberto", "Em Andamento", "Resolvido", "Fechado"
    private long dataCriacao; // Timestamp
    private String classificacao; // Ex: "Pagamentos", "Entregas", "Minha Conta", "Problemas com Vendedor", "Problemas Técnicos", "Sugestões"

    public ChamadoModel() {
        // Construtor vazio necessário para o Firebase
    }

    public ChamadoModel(String idChamado, String idUsuario, String assunto, String descricao, String status, long dataCriacao, String classificacao) {
        this.idChamado = idChamado;
        this.idUsuario = idUsuario;
        this.assunto = assunto;
        this.descricao = descricao;
        this.status = status;
        this.dataCriacao = dataCriacao;
        this.classificacao = classificacao;
    }

    public String getIdChamado() {
        return idChamado;
    }

    public void setIdChamado(String idChamado) {
        this.idChamado = idChamado;
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(String idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getAssunto() {
        return assunto;
    }

    public void setAssunto(String assunto) {
        this.assunto = assunto;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(long dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public String getClassificacao() {
        return classificacao;
    }

    public void setClassificacao(String classificacao) {
        this.classificacao = classificacao;
    }

    @Exclude
    public String getFormattedDate() {
        // Implementar formatação de data se necessário
        return String.valueOf(dataCriacao);
    }
}