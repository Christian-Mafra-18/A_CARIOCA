package com.boss.analyticsacademy.model;

public class FAQModel {

    private String pergunta;
    private String resposta;
    private boolean isExpanded;

    public FAQModel() {
        // Construtor vazio
    }

    public FAQModel(String pergunta, String resposta) {
        this.pergunta = pergunta;
        this.resposta = resposta;
        this.isExpanded = false;
    }

    public String getPergunta() {
        return pergunta;
    }

    public void setPergunta(String pergunta) {
        this.pergunta = pergunta;
    }

    public String getResposta() {
        return resposta;
    }

    public void setResposta(String resposta) {
        this.resposta = resposta;
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }
}