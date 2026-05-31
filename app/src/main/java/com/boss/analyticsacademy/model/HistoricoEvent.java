package com.boss.analyticsacademy.model;

import java.util.Map;

public class HistoricoEvent {

    private String id;
    private String tipoEvento;
    private String usuarioId;
    private String tipoUsuario;
    private String referenciaId;
    private String referenciaTipo;
    private String titulo;
    private String descricao;
    private Map<String, Object> dadosExtras;
    private long timestamp;
    private String dataFormatada;
    private String ip;
    private String origem;
    private boolean visivelParaUsuario;
    private String status;
    private String sessionId;
    private String deviceModel;
    private String androidVersion;
    private boolean isEmulator;

    private Double latitude;
    private Double longitude;

    private String previousScreen;
    private String entryPoint;

    public HistoricoEvent() {
        // obrigatório para Firebase
    }

    public HistoricoEvent(
            String id,
            String tipoEvento,
            String usuarioId,
            String tipoUsuario,
            String referenciaId,
            String referenciaTipo,
            String titulo,
            String descricao,
            Map<String, Object> dadosExtras,
            long timestamp,
            String dataFormatada,
            String ip,
            String origem,
            boolean visivelParaUsuario,
            String status,
            String sessionId,
            String deviceModel,
            String androidVersion,
            boolean isEmulator,
            Double latitude,
            Double longitude,
            String previousScreen,
            String entryPoint
    ) {
        this.id = id;
        this.tipoEvento = tipoEvento;
        this.usuarioId = usuarioId;
        this.tipoUsuario = tipoUsuario;
        this.referenciaId = referenciaId;
        this.referenciaTipo = referenciaTipo;
        this.titulo = titulo;
        this.descricao = descricao;
        this.dadosExtras = dadosExtras;
        this.timestamp = timestamp;
        this.dataFormatada = dataFormatada;
        this.ip = ip;
        this.origem = origem;
        this.visivelParaUsuario = visivelParaUsuario;
        this.status = status;
        this.sessionId = sessionId;
        this.deviceModel = deviceModel;
        this.androidVersion = androidVersion;
        this.isEmulator = isEmulator;
        this.latitude = latitude;
        this.longitude = longitude;
        this.previousScreen = previousScreen;
        this.entryPoint = entryPoint;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTipoEvento() { return tipoEvento; }
    public void setTipoEvento(String tipoEvento) { this.tipoEvento = tipoEvento; }

    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }

    public String getTipoUsuario() { return tipoUsuario; }
    public void setTipoUsuario(String tipoUsuario) { this.tipoUsuario = tipoUsuario; }

    public String getReferenciaId() { return referenciaId; }
    public void setReferenciaId(String referenciaId) { this.referenciaId = referenciaId; }

    public String getReferenciaTipo() { return referenciaTipo; }
    public void setReferenciaTipo(String referenciaTipo) { this.referenciaTipo = referenciaTipo; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public Map<String, Object> getDadosExtras() { return dadosExtras; }
    public void setDadosExtras(Map<String, Object> dadosExtras) { this.dadosExtras = dadosExtras; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getDataFormatada() { return dataFormatada; }
    public void setDataFormatada(String dataFormatada) { this.dataFormatada = dataFormatada; }

    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }

    public String getOrigem() { return origem; }
    public void setOrigem(String origem) { this.origem = origem; }

    public boolean isVisivelParaUsuario() { return visivelParaUsuario; }
    public void setVisivelParaUsuario(boolean visivelParaUsuario) { this.visivelParaUsuario = visivelParaUsuario; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public String getDeviceModel() { return deviceModel; }
    public void setDeviceModel(String deviceModel) { this.deviceModel = deviceModel; }

    public String getAndroidVersion() { return androidVersion; }
    public void setAndroidVersion(String androidVersion) { this.androidVersion = androidVersion; }

    public boolean isEmulator() { return isEmulator; }
    public void setEmulator(boolean emulator) { isEmulator = emulator; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getPreviousScreen() { return previousScreen; }
    public void setPreviousScreen(String previousScreen) { this.previousScreen = previousScreen; }

    public String getEntryPoint() { return entryPoint; }
    public void setEntryPoint(String entryPoint) { this.entryPoint = entryPoint; }
}