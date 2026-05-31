package com.boss.analyticsacademy.utils;

import android.os.Build;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class HistoricoUtil {

    private static String currentSessionId;

    public static String getCurrentSessionId() {
        if (currentSessionId == null) {
            currentSessionId = UUID.randomUUID().toString();
        }
        return currentSessionId;
    }

    public static String formatarDataParaUI(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }

    public static String gerarTituloPadrao(String tipoEvento) {
        // Lógica simples para transformar "PEDIDO_CRIADO" em "Pedido Criado"
        if (tipoEvento == null) return "Evento";
        String[] parts = tipoEvento.split("_");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.length() > 0) {
                sb.append(part.substring(0, 1).toUpperCase())
                        .append(part.substring(1).toLowerCase())
                        .append(" ");
            }
        }
        return sb.toString().trim();
    }

    public static String gerarDescricaoPadrao(String tipoEvento, String referenciaId) {
        if ("PEDIDO_CRIADO".equals(tipoEvento)) {
            return "O pedido #" + referenciaId + " foi registrado com sucesso.";
        }
        return "Ação registrada no sistema.";
    }

    public static String getDeviceModel() {
        return Build.MODEL;
    }

    public static String getAndroidVersion() {
        return "Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")";
    }

    public static boolean isEmulator() {
        return (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || Build.PRODUCT.contains("sdk_google")
                || Build.PRODUCT.contains("google_sdk")
                || Build.PRODUCT.contains("sdk")
                || Build.PRODUCT.contains("sdk_x86")
                || Build.PRODUCT.contains("vbox86p")
                || Build.PRODUCT.contains("emulator")
                || Build.PRODUCT.contains("simulator");
    }

    public static String getIpPlaceholder() {
        return "0.0.0.0"; // Placeholder para produção conforme discutido
    }
}