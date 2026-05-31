package com.boss.analyticsacademy.model;

import java.util.ArrayList;
import java.util.List;

public class MensagemModel {

    private String id;
    private String conversationId;
    private String senderId;
    private String text;
    private String type; // text, image, system
//    private Object createdAt;
    private long createdAt;
    private List<String> readBy;
    private boolean dataSeparador;
    private String textoData;
    private String status;

    public MensagemModel() {
        this.readBy = new ArrayList<>();
    }

    public MensagemModel(String id, String conversationId, String senderId, String text, String type, long createdAt) {
        this.id = id;
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.text = text;
        this.type = type;
        this.createdAt = createdAt;
        this.readBy = new ArrayList<>();

    }

    public static MensagemModel criarSeparador(String data, long createdAt) {
        MensagemModel m = new MensagemModel();
        m.dataSeparador = true;
        m.textoData = data;
        m.createdAt = createdAt;

        m.type = "data";
        return m;
    }

    public boolean isMensagemNormal() {
        return !dataSeparador;
    }

    public boolean isDataSeparador() {
        return dataSeparador;
    }

    public String getTextoData() {
        return textoData;
    }

    // GETTERS E SETTERS

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getConversationId() {
        return conversationId;
    }

    public void setConversationId(String conversationId) {
        this.conversationId = conversationId;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

//    public long getCreatedAt() {
//        return createdAt;
//    }
//
//    public void setCreatedAt(long createdAt) {
//        this.createdAt = createdAt;
//    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public List<String> getReadBy() {
        return readBy;
    }

    public void setReadBy(List<String> readBy) {
        this.readBy = readBy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}