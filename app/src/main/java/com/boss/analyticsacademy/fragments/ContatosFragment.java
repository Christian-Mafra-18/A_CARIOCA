package com.boss.analyticsacademy.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.activitys.ChatActivity;
import com.boss.analyticsacademy.adapter.AdapterConversas;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.ConversationModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ContatosFragment extends Fragment {

    private RecyclerView recyclerViewListaContatos;
    private AdapterConversas adapterConversas;
    private List<ConversationModel> listaConversas = new ArrayList<>();
    private DatabaseReference conversasRef;
    private ValueEventListener valueEventListenerConversas;
    private Toolbar toolbar;

    public ContatosFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_contatos, container, false);

        toolbar = view.findViewById(R.id.toolbarChatComCliente);
        configuracao_navegationbar_statusbar();

        recyclerViewListaContatos = view.findViewById(R.id.recyclerViewListaContatos);

        // Configurar RecyclerView
        adapterConversas = new AdapterConversas(listaConversas, getActivity());
        recyclerViewListaContatos.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclerViewListaContatos.setAdapter(adapterConversas);

        // Obter ID do usuário logado
        String usuarioLogadoId = ConfiguracaoFirebase.getIdUsuario();

        // Referência ao nó de conversas
        conversasRef = ConfiguracaoFirebase.getFirebaseDatabase().child("conversations");

        // Recuperar conversas do vendedor
        recuperarConversasUsuario(usuarioLogadoId);
        return view;
    }

    private void recuperarConversasUsuario(String usuarioId) {

        DatabaseReference userConversationsRef = ConfiguracaoFirebase
                .getFirebaseDatabase()
                .child("userConversations")
                .child(usuarioId);

        valueEventListenerConversas = userConversationsRef
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Log.d("CHAT", "Conversas encontradas: " + snapshot.getChildrenCount());
                        listaConversas.clear();
                        if (!snapshot.exists()) {
                            adapterConversas.notifyDataSetChanged();
                            return;
                        }
                        for (DataSnapshot conversaSnapshot : snapshot.getChildren()) {
                            String conversationId = conversaSnapshot.getKey();
                            Log.d("CHAT", "conversationId = " + conversationId);
                            if (conversationId != null) {
                                conversasRef.child(conversationId)
                                        .addListenerForSingleValueEvent(new ValueEventListener() {
                                            @Override
                                            public void onDataChange(@NonNull DataSnapshot snapshotConversa) {

                                                ConversationModel conversa =
                                                        snapshotConversa.getValue(ConversationModel.class);

                                                Log.d("CHAT", "conversa = " + conversa);
                                                if (conversa != null) {
                                                    listaConversas.add(conversa);

                                                    Log.d("CHAT",
                                                            "listaConversas size = "
                                                                    + listaConversas.size());

                                                    //Ordena lista de conversas
                                                    Collections.sort(listaConversas,
                                                            (c1, c2) ->
                                                                    Long.compare(
                                                                            c2.getLastMessageAt(),
                                                                            c1.getLastMessageAt()
                                                                    ));
                                                    adapterConversas.notifyDataSetChanged();
                                                }
                                            }
                                            @Override
                                            public void onCancelled(@NonNull DatabaseError error) {
                                                Log.e(
                                                        "ContatosFragment",
                                                        error.getMessage()
                                                );
                                            }
                                        });
                            }
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e(
                                "ContatosFragment",
                                error.getMessage()
                        );
                    }
                });
    }

    @Override
    public void onStop() {
        super.onStop();
        if (conversasRef != null && valueEventListenerConversas != null) {
            conversasRef.removeEventListener(valueEventListenerConversas);
        }
    }

    private void configuracao_navegationbar_statusbar() {

        if (getActivity() == null) return;

        getActivity().getWindow().setStatusBarColor(
                ContextCompat.getColor(requireContext(), R.color.azul2)
        );

        getActivity().getWindow().setNavigationBarColor(
                ContextCompat.getColor(requireContext(), R.color.cinza_nav_bar)
        );

        ((AppCompatActivity) getActivity()).setSupportActionBar(toolbar);

        if (((AppCompatActivity) getActivity()).getSupportActionBar() != null) {
            ((AppCompatActivity) getActivity()).getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            ((AppCompatActivity) getActivity()).getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }
}