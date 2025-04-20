package com.boss.analyticsacademy.fragments;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.Store_carrinho_Produto_Adapter;
import com.boss.analyticsacademy.model.Store_Produtos_Carrinho_Model;

import java.util.ArrayList;
import java.util.List;

public class Store_Carrinho_Fragment extends Fragment {

    private RecyclerView recyclerView;
    private TextView textTotal;
    private Button btnFinalizar;

    private List<Store_Produtos_Carrinho_Model> carrinho;
    private Store_carrinho_Produto_Adapter adapter;

    public Store_Carrinho_Fragment() {
        // Required empty public constructor
    }

    public static Store_Carrinho_Fragment newInstance(String param1, String param2) {
        Store_Carrinho_Fragment fragment = new Store_Carrinho_Fragment();
        Bundle args = new Bundle();
        args.putString("param1", param1);
        args.putString("param2", param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_store_carrinho, container, false);

        // Inicializa os componentes da UI
        recyclerView = view.findViewById(R.id.recyclerCarrinho);
        textTotal = view.findViewById(R.id.textTotal);
        btnFinalizar = view.findViewById(R.id.btnFinalizarCompra);

        // Configura o carrinho
        carrinho = new ArrayList<>();
        adapter = new Store_carrinho_Produto_Adapter(carrinho, new Store_carrinho_Produto_Adapter.OnCartItemChangeListener() {
            @Override
            public void onItemRemoved(int position) {
                atualizarTotal();
            }

            @Override
            public void onQuantityChanged() {
                atualizarTotal();
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        // Exemplo de produto adicionado
        carrinho.add(new Store_Produtos_Carrinho_Model("1", "Curso de Análise de Dados", 49.90, 1, ""));
        adapter.notifyDataSetChanged();
        atualizarTotal();

        btnFinalizar.setOnClickListener(v -> {
            // ação ao finalizar a compra
        });

        return view;
    }

    private void atualizarTotal() {
        double total = 0;
        for (Store_Produtos_Carrinho_Model item : carrinho) {
            total += item.getPrice() * item.getQuantity();
        }
        textTotal.setText("Total: R$ " + String.format("%.2f", total));
    }
}
