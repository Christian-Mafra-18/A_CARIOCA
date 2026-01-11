package com.boss.analyticsacademy.helper;

import android.app.Activity;
import android.content.pm.PackageManager;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

public class Permissoes {

    public static boolean validarPermissoes(String[] permissoes, Activity activity, int requestCode) {

        List<String> listaPermissoes = new ArrayList<>();

        // Verifica permissões
        for (String permissao : permissoes) {
            boolean temPermissao = ContextCompat.checkSelfPermission(activity, permissao)
                    == PackageManager.PERMISSION_GRANTED;

            if (!temPermissao) {
                listaPermissoes.add(permissao);
            }
        }

        // Se a lista estiver vazia, já tem todas as permissões
        if (listaPermissoes.isEmpty()) {
            return true;
        }

        // Solicita permissões
        ActivityCompat.requestPermissions(
                activity,
                listaPermissoes.toArray(new String[0]),
                requestCode
        );

        // Ainda não tem permissão → retorna false
        return false;
    }
}
