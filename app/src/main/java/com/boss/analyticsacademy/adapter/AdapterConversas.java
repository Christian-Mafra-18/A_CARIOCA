package com.boss.analyticsacademy.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.activitys.ChatActivity;
import com.boss.analyticsacademy.model.ConversationModel;
import com.squareup.picasso.Picasso;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class AdapterConversas extends RecyclerView.Adapter<AdapterConversas.MyViewHolder> {

    private List<ConversationModel> conversas;
    private Context context;

    public AdapterConversas(List<ConversationModel> conversas, Context context) {
        this.conversas = conversas;
        this.context = context;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemLista = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_conversas_item, parent, false); // Novo layout para item de conversa
        return new MyViewHolder(itemLista);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        ConversationModel conversa = conversas.get(position);

        // Exibir nome do comprador (ou vendedor, dependendo da perspectiva)
        // Para o caso do vendedor, vamos exibir o nome do comprador e o título do produto
        holder.nomeContato.setText(conversa.getBuyerName()); // Supondo que buyerName esteja no ConversationModel
        holder.lastMessage.setText(conversa.getLastMessage());
        //holder.productTitle.setText(conversa.getProductTitle()); // Se houver um TextView para o título do produto

        // Carregar imagem do comprador ou do produto, dependendo da necessidade
        if (conversa.getBuyerImageUrl() != null && !conversa.getBuyerImageUrl().isEmpty()) {
            Picasso.get().load(conversa.getBuyerImageUrl()).into(holder.fotoContato);
        } else {
            holder.fotoContato.setImageResource(R.drawable.user_padrao);
        }

        holder.itemView.setOnClickListener(view -> {
            // Abrir ChatActivity passando o conversationId e outras informações necessárias
            Intent i = new Intent(context, ChatActivity.class);
            i.putExtra("conversationId", conversa.getId());
            i.putExtra("dialoganteId", conversa.getBuyerId()); // Passar o ID do outro participante
            i.putExtra("productId", conversa.getProductId()); // Passar o ID do produto
            // Outras informações que possam ser úteis para a ChatActivity
            context.startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        return conversas.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        CircleImageView fotoContato;
        TextView nomeContato, lastMessage;//, productTitle; // Adicionar productTitle se necessário

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            fotoContato = itemView.findViewById(R.id.imageViewFotoContato);
            nomeContato = itemView.findViewById(R.id.textNomeContato);
            lastMessage = itemView.findViewById(R.id.textLastMesageContato);
       //     productTitle = itemView.findViewById(R.id.textProductTitle); // Se houver
        }
    }
}
