package com.boss.analyticsacademy.utils;

import com.boss.analyticsacademy.model.MensagemModel;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AdapterChatUtils {

    public static List<MensagemModel> adicionarSeparadores(List<MensagemModel> mensagens) {

        List<MensagemModel> listaFinal = new ArrayList<>();
        String ultimaData = "";

        for (MensagemModel msg : mensagens) {

            String dataAtual = formatarData(msg.getCreatedAt());

            if (!dataAtual.equals(ultimaData)) {
                listaFinal.add(MensagemModel.criarSeparador(dataAtual, msg.getCreatedAt()));
                ultimaData = dataAtual;
            }

            listaFinal.add(msg);
        }

        return listaFinal;
    }

    public static String formatarData(long timestamp) {
        Calendar hoje = Calendar.getInstance();
        Calendar data = Calendar.getInstance();
        data.setTimeInMillis(timestamp);

        if (android.text.format.DateUtils.isToday(timestamp)) {
            return "Hoje";
        }

        hoje.add(Calendar.DAY_OF_YEAR, -1);
        if (hoje.get(Calendar.YEAR) == data.get(Calendar.YEAR) &&
                hoje.get(Calendar.DAY_OF_YEAR) == data.get(Calendar.DAY_OF_YEAR)) {
            return "Ontem";
        }

        long diff = System.currentTimeMillis() - timestamp;

        if (diff < 7L * 24 * 60 * 60 * 1000) {
            java.text.SimpleDateFormat sdf =
                    new java.text.SimpleDateFormat("EEEE", new Locale("pt", "BR"));
            return capitalize(sdf.format(new java.util.Date(timestamp)));
        }

        java.text.SimpleDateFormat sdf =
                new java.text.SimpleDateFormat("dd 'de' MMMM 'de' yyyy", new Locale("pt", "BR"));

        return sdf.format(new java.util.Date(timestamp));
    }

    public static String capitalize(String texto) {
        if (texto == null || texto.length() == 0) return texto;
        return texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }
}