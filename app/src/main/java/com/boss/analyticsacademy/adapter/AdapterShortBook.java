package com.boss.analyticsacademy.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.activitys.GameActivity_new;
import com.boss.analyticsacademy.model.ShortbookModel;

import java.util.List;

public class AdapterShortBook extends RecyclerView.Adapter<AdapterShortBook.MyViewHolder> {
    private final List<ShortbookModel> listShortbook;
    private final Context context;

    public AdapterShortBook(List<ShortbookModel> listShortbook, Context context) {
        this.listShortbook = listShortbook;
        this.context = context;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemLista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_shortbook,parent,false);
        return new MyViewHolder(itemLista);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        ShortbookModel shortbookModel = this.listShortbook.get(position);
        holder.imageViewMapa.setImageResource(shortbookModel.getFoto());
        holder.imageViewMapa.setOnClickListener(v -> {
            Intent intent = new Intent(context.getApplicationContext(), GameActivity_new.class);
//                intent.putExtra("foto",shortbookModel.getFoto());
//                intent.putExtra("nome",""+shortbookModel.getNome());
//                intent.putExtra("desc",""+shortbookModel.getDesc());
//                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        });

    }

    @Override
    public int getItemCount() {
        return this.listShortbook.size();
    }

    public interface RecyclerViewClickListner{
        void onClick(View v, int position);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder{
        private ImageView imageViewMapa, imageViewCapa;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewCapa = itemView.findViewById(R.id.imageViewPost);
            imageViewMapa = itemView.findViewById(R.id.imageViewBackground);
        }
    }
}
