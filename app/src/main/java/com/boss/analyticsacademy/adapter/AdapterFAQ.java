package com.boss.analyticsacademy.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.FAQModel;

import java.util.List;

public class AdapterFAQ extends RecyclerView.Adapter<AdapterFAQ.MyViewHolder> {

    private List<FAQModel> faqList;

    public AdapterFAQ(List<FAQModel> faqList) {
        this.faqList = faqList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_faq, parent, false);
        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        FAQModel faq = faqList.get(position);
        holder.pergunta.setText(faq.getPergunta());
        holder.resposta.setText(faq.getResposta());

        holder.resposta.setVisibility(faq.isExpanded() ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            faq.setExpanded(!faq.isExpanded());
            notifyItemChanged(position);
        });
    }

    @Override
    public int getItemCount() {
        return faqList.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        TextView pergunta, resposta;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            pergunta = itemView.findViewById(R.id.text_pergunta_faq);
            resposta = itemView.findViewById(R.id.text_resposta_faq);
        }
    }
}