package com.boss.analyticsacademy.utils;

import android.content.Context;
import com.boss.analyticsacademy.model.GameItem;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class JsonUtils {

    /**
     * Carrega dados do jogo a partir de um arquivo JSON nos assets
     * @param context Contexto da aplicação
     * @param fileName Nome do arquivo JSON
     * @return Lista de GameItem
     * @throws IOException Se houver erro ao ler o arquivo
     */
    public static List<GameItem> loadGameDataFromAssets(Context context, String fileName) throws IOException {
        String jsonString = loadJSONFromAsset(context, fileName);

        Gson gson = new Gson();
        Type listType = new TypeToken<List<GameItem>>(){}.getType();

        return gson.fromJson(jsonString, listType);
    }

    /**
     * Lê um arquivo JSON dos assets
     * @param context Contexto da aplicação
     * @param fileName Nome do arquivo
     * @return String com o conteúdo do arquivo
     * @throws IOException Se houver erro ao ler o arquivo
     */
    private static String loadJSONFromAsset(Context context, String fileName) throws IOException {
        InputStream is = context.getAssets().open(fileName);
        int size = is.available();
        byte[] buffer = new byte[size];
        is.read(buffer);
        is.close();

        return new String(buffer, StandardCharsets.UTF_8);
    }

    /**
     * Salva o progresso do usuário (pode ser implementado posteriormente)
     * @param context Contexto da aplicação
     * @param gameItems Lista atualizada de GameItem
     */
    public static void saveGameProgress(Context context, List<GameItem> gameItems) {
        // Implementar salvamento do progresso em SharedPreferences ou banco de dados
        // Por exemplo, salvar quais etapas foram completadas
    }

    /**
     * Carrega o progresso do usuário (pode ser implementado posteriormente)
     * @param context Contexto da aplicação
     * @return Dados de progresso do usuário
     */
    public static GameProgress loadGameProgress(Context context) {
        // Implementar carregamento do progresso
        return new GameProgress();
    }

    /**
     * Classe para representar o progresso do usuário
     */
    public static class GameProgress {
        private String[] completedStages;
        private String currentStage;
        private int totalScore;

        // Getters e Setters
        public String[] getCompletedStages() {
            return completedStages;
        }

        public void setCompletedStages(String[] completedStages) {
            this.completedStages = completedStages;
        }

        public String getCurrentStage() {
            return currentStage;
        }

        public void setCurrentStage(String currentStage) {
            this.currentStage = currentStage;
        }

        public int getTotalScore() {
            return totalScore;
        }

        public void setTotalScore(int totalScore) {
            this.totalScore = totalScore;
        }
    }
}

