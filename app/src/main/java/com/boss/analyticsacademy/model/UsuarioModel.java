package com.boss.analyticsacademy.model;

import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.google.firebase.database.DatabaseReference;

public class UsuarioModel {
    private String idUsuario;
    private String nome;
    private String email;
    private String senha;
    private String telefone;

    public UsuarioModel(String nome, String email, String senha, String telefone) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.telefone = telefone;
    }

    public UsuarioModel() {
    }

    public void salvar(){

        DatabaseReference reference = ConfiguracaoFirebase.getFirebaseDatabase();
        reference.child("usuarios")
                .child(this.getIdUsuario())
                .setValue(this);

    }
    public String getTelefone(){
            return this.telefone;
    }
    public void setTelefone(String telefone){
        this.telefone = telefone;
    }
    //@Exclude
    public String getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(String idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    //@Exclude
    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}
