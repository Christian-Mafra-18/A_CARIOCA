package com.boss.analyticsacademy.model;

import androidx.annotation.NonNull;

import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class UsuarioModel {
    private String idUsuario;
    private String nome;
    private String email;
    private String senha;
    private String telefone;
    private DatabaseReference usuarioRef;
    private String endereco_padrao;
    private Boolean adm;

    public UsuarioModel(String nome, String email, String senha, String telefone, Boolean adm) {
        this.nome = nome;
        this.email = email;
        this.senha = senha;
        this.telefone = telefone;
        this.adm = adm;
    }

    public UsuarioModel(String idUsuario){
        this.idUsuario = idUsuario;
        this.usuarioRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("usuarios")
                .child(idUsuario);
    }

    public UsuarioModel(){
    }

     public void salvar(){
        DatabaseReference reference = ConfiguracaoFirebase.getFirebaseDatabase();
        reference.child("usuarios")
                .child(this.getIdUsuario())
                .setValue(this);

    }
    public void salvarEndereco(EnderecoModel endereco, boolean enderecoPadrao) {
        if (usuarioRef == null) return;

        DatabaseReference enderecosRef = usuarioRef.child("enderecos");
        String enderecoId = enderecosRef.push().getKey();
        endereco.setEnderecoId(enderecoId);
        enderecosRef.child(enderecoId).setValue(endereco);

        if (enderecoPadrao) {
            usuarioRef.child("endereco_padrao").setValue(enderecoId);
        }
    }

    public void buscarEnderecoPadrao(ValueEventListener listener) {
        if (usuarioRef == null) {
            throw new IllegalStateException("usuarioRef não inicializado");
        }

        usuarioRef.child("endereco_padrao")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (!snapshot.exists()) {
                            listener.onDataChange(snapshot);
                            return;
                        }

                        String enderecoId = snapshot.getValue(String.class);

                        usuarioRef.child("enderecos")
                                .child(enderecoId)
                                .addListenerForSingleValueEvent(listener);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        listener.onCancelled(error);
                    }
                });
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

    public String getEndereco_padrao() {
        return endereco_padrao;
    }

    public void setEndereco_padrao(String endereco_padrao) {
        this.endereco_padrao = endereco_padrao;
    }

    public Boolean getAdm() {
        return adm;
    }

    public void setAdm(Boolean adm) {
        this.adm = adm;
    }
}
