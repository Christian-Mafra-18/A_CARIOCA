package com.boss.analyticsacademy.adapter;

import java.util.List;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.HankingPosicoesModel;

public class AdapterPosicaoHanking extends RecyclerView.Adapter<AdapterPosicaoHanking.MyViewHolder> {
    List<HankingPosicoesModel> PosicaoHanking;
    private Context context;

    public AdapterPosicaoHanking(List<HankingPosicoesModel> PosicaoHanking, Context context) {
        this.PosicaoHanking = PosicaoHanking;
        this.context = context;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemLista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_posicao_ranking,parent,false);
        return new MyViewHolder(itemLista);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        HankingPosicoesModel hankingPosicoesModel = PosicaoHanking.get(position);

        holder.nome.setText(hankingPosicoesModel.getNome());
        holder.imageViewHanking.setImageResource(hankingPosicoesModel.getImg());
        holder.posicao.setText(String.valueOf(hankingPosicoesModel.getPosicao()));
       // holder.posicao.setText(String.valueOf(position + 1));
        holder.pontuacao.setText(hankingPosicoesModel.getPontuacao() + " XP");
        if (hankingPosicoesModel.getPosicao() == 1) {
            holder.constraintLayout.setBackgroundResource(R.drawable.background_ranking_position);
            holder.nome.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.azul_escuro));
            holder.pontuacao.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.azul_escuro));
            holder.posicao.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.azul_escuro));
            holder.posicao.setBackgroundResource(R.drawable.background_position_ranking);
            holder.imageViewHanking.setImageResource(hankingPosicoesModel.getImg());
        } else {
            holder.constraintLayout.setBackgroundResource(R.drawable.background_ranking_position2);
            holder.nome.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.cinza_claro));
            holder.pontuacao.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.cinza_claro));
            holder.posicao.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.cinza_claro));
            holder.posicao.setBackgroundResource(R.drawable.background_position_ranking2);
            holder.imageViewHanking.setImageResource(hankingPosicoesModel.getImg());
        }
    }

    @Override
    public int getItemCount() {
        return PosicaoHanking.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder{
        private ImageView imageViewHanking;
        private TextView nome, posicao, pontuacao;;
        private ConstraintLayout constraintLayout;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            constraintLayout = itemView.findViewById(R.id.constraintLayout);
            imageViewHanking = itemView.findViewById(R.id.imageViewHanking);
            posicao = itemView.findViewById(R.id.txtPosicaoHanking);
            pontuacao = itemView.findViewById(R.id.txtPontuacaoHanking);
            nome = itemView.findViewById(R.id.txtNomeHanking);

        }
    }
}