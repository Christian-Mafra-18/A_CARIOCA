package com.boss.analyticsacademy.model;

public class GameItem {
    private String type; // "chapter" ou "unit"
    private String title;
    private String unitTitle;
    private int unitNumber;
    private Stage[] stages;

    // Construtores
    public GameItem() {}

    public GameItem(String type, String title) {
        this.type = type;
        this.title = title;
    }

    // Getters e Setters
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUnitTitle() {
        return unitTitle;
    }

    public void setUnitTitle(String unitTitle) {
        this.unitTitle = unitTitle;
    }

    public int getUnitNumber() {
        return unitNumber;
    }

    public void setUnitNumber(int unitNumber) {
        this.unitNumber = unitNumber;
    }

    public Stage[] getStages() {
        return stages;
    }

    public void setStages(Stage[] stages) {
        this.stages = stages;
    }

    // Classe interna para representar uma etapa
    public static class Stage {
        private String stageId;
        private String title;
        private String status; // "completed", "current", "locked"
        private String icon;

        // Construtores
        public Stage() {}

        public Stage(String stageId, String title, String status, String icon) {
            this.stageId = stageId;
            this.title = title;
            this.status = status;
            this.icon = icon;
        }

        // Getters e Setters
        public String getStageId() {
            return stageId;
        }

        public void setStageId(String stageId) {
            this.stageId = stageId;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getIcon() {
            return icon;
        }

        public void setIcon(String icon) {
            this.icon = icon;
        }
    }
}

