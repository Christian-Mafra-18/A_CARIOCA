package com.boss.analyticsacademy.adapter;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.activitys.EmbreveActivity;
import com.boss.analyticsacademy.activitys.GameActivity_new;
import com.boss.analyticsacademy.activitys.PDFActivity;
import com.boss.analyticsacademy.model.CartazVerticalModel;

import java.util.List;

public class AdapterCartazVertical extends RecyclerView.Adapter<AdapterCartazVertical.MyViewHolder> {
    private List<CartazVerticalModel> cartazVerticalModels;
    private Context context;

    public AdapterCartazVertical(List<CartazVerticalModel> cartazVerticalModels, Context context) {
        this.cartazVerticalModels = cartazVerticalModels;
        this.context = context;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemLista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_cartaz_vertical,parent,false);
        return new MyViewHolder(itemLista);
    }

    @Override
    public void onBindViewHolder( MyViewHolder holder, int position) {

        CartazVerticalModel cartazVerticalModel = cartazVerticalModels.get(position);
        holder.imageView.setImageResource(cartazVerticalModel.getFoto());
        holder.imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent;
                if (cartazVerticalModel.getNome().equals("cloretosinsoluveis.pdf")){
                    intent = new Intent(context.getApplicationContext(), PDFActivity.class);
                } else if (cartazVerticalModel.getNome().equals("Em breve")) {
                    intent = new Intent(context.getApplicationContext(), EmbreveActivity.class);
                } else {
                    intent = new Intent(context.getApplicationContext(), GameActivity_new.class);
                }

                intent.putExtra("foto",cartazVerticalModel.getFoto());
                intent.putExtra("nome",""+cartazVerticalModel.getNome());
                intent.putExtra("desc",""+cartazVerticalModel.getDesc());
                intent.putExtra("idVideo", ""+cartazVerticalModel.getIdVideo());
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartazVerticalModels.size();
    }

    public interface RecyclerViewClickListner{
        void onClick(View v, int position);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        private ImageView imageView;
        private TextView txt;

        public MyViewHolder( View itemView) {
            super(itemView);
            imageView  = itemView.findViewById(R.id.image_foto_produto);
            txt  = itemView.findViewById(R.id.txtNomeConteudo);
        }


    }
}