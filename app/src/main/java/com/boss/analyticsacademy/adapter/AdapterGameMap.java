package com.boss.analyticsacademy.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.activitys.GameActivity_new;
import com.boss.analyticsacademy.model.MapGameModel;

import java.util.List;

public class AdapterGameMap  extends RecyclerView.Adapter<AdapterGameMap.MyViewHolder> {
    private List<MapGameModel> listMasp;
    private Context context;

    public AdapterGameMap(List<MapGameModel> listMaps, Context context) {
        this.listMasp = listMaps;
        this.context = context;
    }

    @NonNull
    @Override
    public AdapterGameMap.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemLista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_game_maps,parent,false);
        return new AdapterGameMap.MyViewHolder(itemLista);
    }

    @Override
    public void onBindViewHolder(@NonNull AdapterGameMap.MyViewHolder holder, int position) {
        MapGameModel mapGameModel = this.listMasp.get(position);
        holder.imageViewCapa.setImageResource(mapGameModel.getFoto2());
        holder.imageViewMapa.setImageResource(mapGameModel.getFoto());
        holder.btnVoltar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });
//        holder.imageViewMapa.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                Intent intent = new Intent(context.getApplicationContext(), GameActivity_new.class);
////                intent.putExtra("foto",shortbookModel.getFoto());
////                intent.putExtra("nome",""+shortbookModel.getNome());
////                intent.putExtra("desc",""+shortbookModel.getDesc());
////                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                context.startActivity(intent);
//            }
//        });

    }

    @Override
    public int getItemCount() {
        return this.listMasp.size();
    }

    public interface RecyclerViewClickListner{
        void onClick(View v, int position);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder{
        private ImageView imageViewMapa, imageViewCapa, imgTail;
        private Button btnVoltar, btnAvancar;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewCapa = itemView.findViewById(R.id.imageViewPersonagemDireita);
            imageViewMapa = itemView.findViewById(R.id.imageViewCenario);
            imgTail = itemView.findViewById(R.id.imgTail);
            btnVoltar = itemView.findViewById(R.id.btnVoltar);
            btnAvancar = itemView.findViewById(R.id.btnAvancar);
        }
    }
}