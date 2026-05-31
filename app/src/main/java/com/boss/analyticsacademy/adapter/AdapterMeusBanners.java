package com.boss.analyticsacademy.adapter;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.activitys.CadastrarBannersActivity;
import com.boss.analyticsacademy.model.BannerModel;
import com.squareup.picasso.Picasso;

import java.util.List;

public class AdapterMeusBanners extends RecyclerView.Adapter<AdapterMeusBanners.MyViewHolder>{
    List<BannerModel> banners;
    private Context context;

    public AdapterMeusBanners(List<BannerModel> banners, Context context) {
        this.banners = banners;
        this.context = context;
    }

    @NonNull
    @Override
    public AdapterMeusBanners.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View item = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_meus_banners, parent, false);

        return new AdapterMeusBanners.MyViewHolder(item);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

        BannerModel banner = banners.get(position);

        holder.titulo.setText(banner.getTitulo());

        if (banner.isAtivo()) {
            holder.status.setText("🟢 Ativo");
        } else {
            holder.status.setText("🔴 Inativo");
        }

        holder.itemView.setOnClickListener(view -> {

            Intent i = new Intent(context, CadastrarBannersActivity.class);
            i.putExtra("bannerSelecionado", banner);
            context.startActivity(i);

        });

        List<String> urlFotos = banner.getFotos();

        if (urlFotos != null && !urlFotos.isEmpty()) {

            String urlCapa = urlFotos.get(0);

            Picasso.get()
                    .load(urlCapa)
                    .placeholder(R.drawable.add_banner_image)
                    .error(R.drawable.add_banner_image)
                    .into(holder.imgBannerAdapter);

        } else {

            holder.imgBannerAdapter.setImageResource(R.drawable.add_banner_image);

        }
    }

    @Override
    public int getItemCount() {
        return banners.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        private TextView titulo, status;
        private ImageView imgBannerAdapter;


        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            titulo = itemView.findViewById(R.id.txtTituloBanner);
            status = itemView.findViewById(R.id.txtStatusBanner);
            imgBannerAdapter = itemView.findViewById(R.id.imgBannerAdapter);
        }
    }
}
