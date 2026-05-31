package com.boss.analyticsacademy.session;

import com.boss.analyticsacademy.model.UsuarioModel;

public class UsuarioSession {

    private static UsuarioModel usuarioLogado;

    public static void setUsuario(UsuarioModel usuario){
        usuarioLogado = usuario;
    }

    public static UsuarioModel getUsuario(){
        return usuarioLogado;
    }
}