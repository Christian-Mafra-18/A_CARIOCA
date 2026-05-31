package com.boss.analyticsacademy.model;

import androidx.annotation.NonNull;

import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.io.Serializable;
import java.util.List;

public class UsuarioModel implements Serializable {
    // 1. Identificação do Usuário
    private String idUsuario;


    // 2. Informações Básicas
    private String nome;
    private String email;
    private List<String> fotos;
    private int imagen;
    private String foto;

    private String telefone;

    // 4. Endereço
    private String enderecoPadrao;

    // 5. Permissões
    private boolean isAdmin;

    // 6. Mídia
    private String fotoUrl;

    // 7. Referência (Banco de Dados)
    private DatabaseReference usuarioRef;

    public UsuarioModel(String nome, String email, String telefone, Boolean adm) {
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.isAdmin = adm;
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

    public void seguirLoja(String vendedorId) {
        if (usuarioRef == null) return;

        usuarioRef.child("seguindo")
                .child(vendedorId)
                .setValue(true);
    }
    public void deixarDeSeguirLoja(String vendedorId) {
        if (usuarioRef == null) return;

        usuarioRef.child("seguindo")
                .child(vendedorId)
                .removeValue();
    }
    public void estaSeguindo(String vendedorId, ValueEventListener listener) {
        if (usuarioRef == null) return;

        usuarioRef.child("seguindo")
                .child(vendedorId)
                .addListenerForSingleValueEvent(listener);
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
    public String getEnderecoPadrao() {
        return enderecoPadrao;
    }
    public void setEnderecoPadrao(String enderecoPadrao) {
        this.enderecoPadrao = enderecoPadrao;
    }
    public Boolean getIsAdmin() {
        return isAdmin;
    }
    public void setIsAdmin(Boolean isAdmin) {
        this.isAdmin = isAdmin;
    }
    public String getFotoUrl() {
        return fotoUrl;
    }
    public void setFotoUrl(String fotoUrl) {
        this.fotoUrl = fotoUrl;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean admin) {
        isAdmin = admin;
    }

    public DatabaseReference getUsuarioRef() {
        return usuarioRef;
    }

    public void setUsuarioRef(DatabaseReference usuarioRef) {
        this.usuarioRef = usuarioRef;
    }

    public List<String> getFotos() {
        return fotos;
    }

    public void setFotos(List<String> fotos) {
        this.fotos = fotos;
    }

    public int getImagen() {
        return imagen;
    }

    public void setImagen(int imagen) {
        this.imagen = imagen;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }
}
