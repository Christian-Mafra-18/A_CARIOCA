package com.boss.analyticsacademy.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.ChamadoModel;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class AdapterChamados extends RecyclerView.Adapter<AdapterChamados.MyViewHolder> {

    private List<ChamadoModel> chamadosList;

    public AdapterChamados(List<ChamadoModel> chamadosList) {
        this.chamadosList = chamadosList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chamado, parent, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        ChamadoModel chamado = chamadosList.get(position);
        holder.assunto.setText(chamado.getAssunto());
        holder.status.setText("Status: " + chamado.getStatus());
        holder.classificacao.setText("Classificação: " + chamado.getClassificacao());

        // Formatar a data
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", new Locale("pt", "BR"));
        holder.data.setText("Data: " + sdf.format(chamado.getDataCriacao()));
    }

    @Override
    public int getItemCount() {
        return chamadosList.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        TextView assunto, status, data, classificacao;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            assunto = itemView.findViewById(R.id.text_assunto_chamado);
            status = itemView.findViewById(R.id.text_status_chamado);
            data = itemView.findViewById(R.id.text_data_chamado);
            classificacao = itemView.findViewById(R.id.text_classificacao_chamado);
        }
    }
}