package com.boss.analyticsacademy.configFirebase;

import com.google.android.gms.auth.api.signin.internal.Storage;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class ConfiguracaoFirebase {
    private static FirebaseAuth auth;
    private static DatabaseReference firebase;
    private static StorageReference storage;

    public static String getIdUsuario() {

        FirebaseAuth autenticacao = getFirebaseAutentificacao();

        if (autenticacao.getCurrentUser() != null) {
            return autenticacao.getCurrentUser().getUid();
        }

        return null;
    }
    public static StorageReference getStorage() {
        if(storage == null){
            storage = FirebaseStorage.getInstance().getReference();
        }
        return storage;
    }

    //retorna a instancia do firebaseDatabase
    public static DatabaseReference getFirebaseDatabase(){
        if(firebase == null){
            firebase = FirebaseDatabase.getInstance().getReference();
        }
        return firebase;
    }

    //retorna a instancia do firebaseAuth
    public static FirebaseAuth getFirebaseAutentificacao(){
        if(auth == null){
            auth = FirebaseAuth.getInstance();
        }
        return auth;
    }
}