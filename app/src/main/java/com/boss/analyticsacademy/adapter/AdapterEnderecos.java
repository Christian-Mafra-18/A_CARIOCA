package com.boss.analyticsacademy.adapter;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.EnderecoModel;
import com.boss.analyticsacademy.model.UsuarioModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.List;
import java.util.Objects;

public class AdapterEnderecos extends RecyclerView.Adapter<AdapterEnderecos.CartViewHolder> {

    private final List<EnderecoModel> adressList;
    private final OnEnderecoSelecionadoListener listener;
    private final OnEditarEnderecoListener editarListener;
    public interface OnEnderecoSelecionadoListener {
        void onEnderecoSelecionado(EnderecoModel endereco);
    }

    public interface OnEditarEnderecoListener {
        void onEditarEndereco(EnderecoModel endereco);
    }

    public AdapterEnderecos(
            List<EnderecoModel> adressList,
            OnEnderecoSelecionadoListener listener,
            OnEditarEnderecoListener editarListener) {

        this.adressList = adressList;
        this.listener = listener;
        this.editarListener = editarListener;
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView txtRemetente, txtNumeroRemetente, txtEnderecoAdapter, txtEditar, txtInformAdress;
        ConstraintLayout constraintLayoutPadrao, panel_endereco_adapter;
        public CartViewHolder(View itemView) {
            super(itemView);
            constraintLayoutPadrao = itemView.findViewById(R.id.constraintLayoutPadrao);
            panel_endereco_adapter = itemView.findViewById(R.id.panel_endereco_adapter);
            txtRemetente = itemView.findViewById(R.id.txtRemetente);
            txtNumeroRemetente = itemView.findViewById(R.id.txtNumeroRemetente);
            txtEnderecoAdapter = itemView.findViewById(R.id.txtEnderecoAdapter);
            txtEditar = itemView.findViewById(R.id.txtEditar);
            txtInformAdress = itemView.findViewById(R.id.txtInformAdress);
        }
    }

    @Override
    public CartViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_enderecos, parent, false);
        return new CartViewHolder(v);
    }

    @Override
    public void onBindViewHolder(CartViewHolder holder, int position) {
        EnderecoModel endereco = adressList.get(position);

        holder.txtRemetente.setText(endereco.getRemetente());
        holder.txtNumeroRemetente.setText(endereco.getTelefone());
        holder.txtEnderecoAdapter.setText(
                endereco.getRua() + ", " +
                        endereco.getNumero() + "; " +
                        endereco.getCidade() + " - " +
                        endereco.getEstado()
        );

        // CLICK PARA SELECIONAR COMO PADRÃO
        holder.panel_endereco_adapter.setOnClickListener(v -> {
            int adapterPosition = holder.getAdapterPosition();
            if (adapterPosition == RecyclerView.NO_POSITION) return;

            // Desmarca todos
            for (EnderecoModel e : adressList) {
                e.setCheckedAdress(false);
            }

            // Marca o selecionado
            adressList.get(adapterPosition).setCheckedAdress(true);

            notifyDataSetChanged(); // simples e seguro
            listener.onEnderecoSelecionado(adressList.get(adapterPosition));
        });

        //Modo edição
        holder.txtEditar.setOnClickListener(v -> {
            editarListener.onEditarEndereco(endereco);
        });

        // ESTADO VISUAL
        if (endereco.isCheckedAdress()) {
            holder.constraintLayoutPadrao.setVisibility(View.VISIBLE);
            holder.panel_endereco_adapter
                    .setBackgroundResource(R.drawable.background_gray_border_blue);
        } else {
            holder.constraintLayoutPadrao.setVisibility(View.GONE);
            holder.panel_endereco_adapter
                    .setBackgroundResource(R.drawable.background_gray);
        }

    }

    @Override
    public int getItemCount() {
        return adressList.size();
    }
}
