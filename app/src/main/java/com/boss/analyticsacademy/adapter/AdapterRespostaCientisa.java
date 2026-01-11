package com.boss.analyticsacademy.adapter;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.ElementoModel;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import androidx.constraintlayout.widget.ConstraintLayout;
import com.boss.analyticsacademy.fragments.ViewPagerPeriodicTableFragment;

import org.json.JSONArray;
import org.json.JSONObject;

public class AdapterRespostaCientisa extends RecyclerView.Adapter<AdapterRespostaCientisa.MyViewHolder> {
    private final List<ElementoModel> listElementoModels;
    private final Context context;
    private final ViewPagerPeriodicTableFragment fragment;

    ViewPagerPeriodicTableFragment viewPagerPeriodicTableFragment = new ViewPagerPeriodicTableFragment();

    public AdapterRespostaCientisa(List<ElementoModel> listElementoModels, Context context, ViewPagerPeriodicTableFragment  fragment) {
        this.listElementoModels = listElementoModels;
        this.context = context;
        this.fragment = fragment;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemLista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_resposta_cientista,parent,false);

        return new MyViewHolder(itemLista);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        ElementoModel elementoModel = this.listElementoModels.get(position);

        holder.txtSimEle.setText(elementoModel.getSimbolo());
        holder.txtNomEle.setText(elementoModel.getNome());
        holder.txtNumAto.setText(String.valueOf(elementoModel.getNumeroAtomico()));
        holder.txtMasEle.setText(String.valueOf(elementoModel.getMassaAtomica()));

        int resId = context.getResources().getIdentifier(elementoModel.getImagem(), "drawable", context.getPackageName());
        holder.imageElemento.setImageResource(resId != 0 ? resId : R.drawable.imagem_padrao);
        holder.imageElemento.setOnClickListener(v -> {
            fragment.mostrar_bottom_dialog(elementoModel);
        });
        switch (elementoModel.getGrupo_de_elementos()) {
            case "Metais alcalinos":
                holder.constrainLayoutElemento.setBackgroundResource(R.drawable.familia_metais_alcalinos);
                holder.cardView5.setBackgroundResource(R.drawable.familia_metais_alcalinos_transparente);
                break;
            case "Metais alcalino-terrosos":
                holder.constrainLayoutElemento.setBackgroundResource(R.drawable.familia_metais_alcalinos_terrosos);
                holder.cardView5.setBackgroundResource(R.drawable.familia_metais_alcalinos_terrosos_transparente);
                break;
            case "Metais de transição":
                holder.constrainLayoutElemento.setBackgroundResource(R.drawable.familia_metais_de_transicao);
                holder.cardView5.setBackgroundResource(R.drawable.familia_metais_de_transicao_transparente);
                break;
            case "Metais pós-transição":
                holder.constrainLayoutElemento.setBackgroundResource(R.drawable.familia_metais_pos_transicao);
                holder.cardView5.setBackgroundResource(R.drawable.familia_metais_pos_transicao_transparente);
                break;
            case "Semimetais":
                holder.constrainLayoutElemento.setBackgroundResource(R.drawable.familia_semimetais);
                holder.cardView5.setBackgroundResource(R.drawable.familia_semimetais_transparente);
                break;
            case "Ametais reativos":
                holder.constrainLayoutElemento.setBackgroundResource(R.drawable.familia_ametais_reativos);
                holder.cardView5.setBackgroundResource(R.drawable.familia_ametais_reativos_transparente);
                break;
            case "Gases nobres":
                holder.constrainLayoutElemento.setBackgroundResource(R.drawable.familia_gases_nobres);
                holder.cardView5.setBackgroundResource(R.drawable.familia_gases_nobres_transparente);
                break;
            case "Lantanídeos":
                holder.constrainLayoutElemento.setBackgroundResource(R.drawable.familia_lantanideos);
                holder.cardView5.setBackgroundResource(R.drawable.familia_lantanideos_transparente);
                break;
            case "Actinídeos":
                holder.constrainLayoutElemento.setBackgroundResource(R.drawable.familia_actinideos);
                holder.cardView5.setBackgroundResource(R.drawable.familia_actinideos_transparente);
                break;
            case "Propriedades desconhecidas":
                holder.constrainLayoutElemento.setBackgroundResource(R.drawable.familia_propriedades_desconhecidas);
                holder.cardView5.setBackgroundResource(R.drawable.familia_propriedades_desconhecidas);
                break;
        }
        holder.cardView5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                fragment.mostrar_bottom_dialog(elementoModel);
            }
        });


    }

    @Override
    public int getItemCount() {
        return this.listElementoModels.size();
    }

    public interface RecyclerViewClickListner{
        void onClick(View v, int position);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder{
        private ImageView imageElemento;
        private TextView txtNumAto, txtSimEle, txtNomEle, txtMasEle;
        private ConstraintLayout constrainLayoutElemento;
        private CardView cardView5;

        private List<ElementoModel> listaElementoModels;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNumAto = itemView.findViewById(R.id.txtNumAto);
            txtSimEle = itemView.findViewById(R.id.txtSimEle);
            txtNomEle = itemView.findViewById(R.id.txtNomEle);
            txtMasEle = itemView.findViewById(R.id.txtMasEle);
            imageElemento = itemView.findViewById(R.id.imageElemento);
            constrainLayoutElemento = itemView.findViewById(R.id.constrainLayoutElemento);
            cardView5 = itemView.findViewById(R.id.cardView5);
            listaElementoModels = carregarElementosDoJson();
        }
        private List<ElementoModel> carregarElementosDoJson() {
            List<ElementoModel> elementoModels = new ArrayList<>();
            try {
                InputStream is = context.getAssets().open("elementos.json");
                int size = is.available();
                byte[] buffer = new byte[size];
                is.read(buffer);
                is.close();
                String json = new String(buffer, "UTF-8");

                JSONArray jsonArray = new JSONArray(json);

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = jsonArray.getJSONObject(i);
                    ElementoModel elementoModel = new ElementoModel(
                            obj.getString("simbolo"),
                            obj.getString("nome"),
                            obj.getInt("numeroAtomico"),
                            obj.getDouble("massaAtomica"),
                            obj.getInt("grupo"),
                            obj.getInt("periodo"),
                            obj.getInt("linha"),
                            obj.getInt("coluna"),
                            obj.getString("grupoDeElementos"),
                            obj.getString("imagem"),
                            obj.getString("distribuicaoEletronica"),
                            obj.getBoolean("radioatividade")
                    );
                    elementoModels.add(elementoModel);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return elementoModels;
        }

    }
}
