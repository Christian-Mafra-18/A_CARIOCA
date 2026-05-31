package com.boss.analyticsacademy.adapter;

import static android.view.View.GONE;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.activitys.VisualizacaoProdutosActivity;
import com.boss.analyticsacademy.model.AnuncioModel;
import com.boss.analyticsacademy.model.AnuncioFavoritadoModel;
import com.squareup.picasso.Picasso;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdapterFavoritos extends RecyclerView.Adapter<AdapterFavoritos.MyViewHolder> {

    private List<AnuncioModel> anunciosFavoritados;
    private Context context;
    private boolean modoEdicaoAtivado = false;
    private List<AnuncioModel> selecionadosParaRemocao = new ArrayList<>();

    public AdapterFavoritos(List<AnuncioModel> anunciosFavoritados, Context context) {
        this.anunciosFavoritados = anunciosFavoritados;
        this.context = context;
    }

    public void setModoEdicaoAtivado(boolean modoEdicaoAtivado) {
        this.modoEdicaoAtivado = modoEdicaoAtivado;
        notifyDataSetChanged();
    }

    public List<AnuncioModel> getSelecionadosParaRemocao() {
        return selecionadosParaRemocao;
    }

    public void removerSelecionados() {
        anunciosFavoritados.removeAll(selecionadosParaRemocao);
        selecionadosParaRemocao.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemLista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_favorito, parent, false);
        return new MyViewHolder(itemLista);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

        AnuncioModel anuncio = anunciosFavoritados.get(position);

        // ===== RESET OBRIGATÓRIO =====
        holder.nomeProduto.setText("");
        holder.precoProduto.setText("");
        holder.descontoProduto.setVisibility(GONE);
        holder.imagemProduto.setImageDrawable(null);
        holder.txtValorAntigo.setText("");
        holder.txtValorAntigo.setVisibility(GONE);
        holder.checkBoxRemover.setVisibility(modoEdicaoAtivado ? View.VISIBLE : GONE);
        holder.checkBoxRemover.setChecked(selecionadosParaRemocao.contains(anuncio));

        // Nome
        if (anuncio.getNome() != null) {
            holder.nomeProduto.setText(anuncio.getNome());
        }

        // Preço
        if (anuncio.getValorString() != null) {
            double valor = anuncio.getValorCentavos() / 100.0;

            NumberFormat formato = NumberFormat.getNumberInstance(new Locale("pt", "BR"));
            formato.setMinimumFractionDigits(2);
            formato.setMaximumFractionDigits(2);

            holder.precoProduto.setText(formato.format(valor));
        }

        // Vendidos (se aplicável para favoritos, pode ser removido se não for relevante)
        int vendidos = anuncio.getVendidos();
        String texto;

        if (vendidos == 0) {
            texto = "";
        } else if (vendidos < 10) {
            texto = vendidos + " vendidos";
        } else if (vendidos < 100) {
            texto = vendidos + "+ vendidos";
        } else if (vendidos < 1000) {
            texto = (vendidos / 10 * 10) + "+ vendidos"; // ex: 340 → 340+
        } else if (vendidos < 10000) {
            texto = (vendidos / 1000) + " mil+ vendidos"; // ex: 1200 → 1 mil+
        } else {
            texto = (vendidos / 1000) + " mil+ vendidos"; // ex: 12500 → 12 mil+
        }

        holder.txtVendidosAdapter.setText(texto);

        // Desconto
        if (anuncio.getDscontoPercentual() > 0) {
            holder.descontoProduto.setVisibility(View.VISIBLE);
            holder.descontoProduto.setText(anuncio.getDscontoPercentual() + "% OFF");
        }

        // Avaliação
        holder.avaliacao.setText(Double.toString(anuncio.getAvaliacao()));
        if (anuncio.getAvaliacao() == 0) {
            holder.conLayAva.setVisibility(View.INVISIBLE);
        }

        // PrecoAntigo
        if (anuncio.getValorCentavosAntigo() > 0) {

            double valorAntigo = anuncio.getValorCentavosAntigo() / 100.0;

            NumberFormat formato = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

            holder.txtValorAntigo.setText(formato.format(valorAntigo));

            holder.txtValorAntigo.setVisibility(View.VISIBLE);

            holder.txtValorAntigo.setPaintFlags(
                    holder.txtValorAntigo.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG
            );

        } else {

            holder.txtValorAntigo.setVisibility(GONE);

            // limpa flags pra evitar bug de reciclagem
            holder.txtValorAntigo.setPaintFlags(
                    holder.txtValorAntigo.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG)
            );
        }

        // Imagem do produto (capa)
        List<String> urlFotos = anuncio.getFotos();

        if (urlFotos != null && !urlFotos.isEmpty()) {
            Picasso.get()
                    .load(urlFotos.get(0))
                    .placeholder(R.drawable.stand_image)
                    .error(R.drawable.stand_image)
                    .into(holder.imagemProduto);
        } else {
            holder.imagemProduto.setImageResource(R.drawable.stand_image);
        }

        holder.itemView.setOnClickListener(view -> {
            if (modoEdicaoAtivado) {
                holder.checkBoxRemover.setChecked(!holder.checkBoxRemover.isChecked());
                if (holder.checkBoxRemover.isChecked()) {
                    selecionadosParaRemocao.add(anuncio);
                } else {
                    selecionadosParaRemocao.remove(anuncio);
                }
            } else {
                Intent intent = new Intent(context, VisualizacaoProdutosActivity.class);
                intent.putExtra("anuncio", anuncio);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
        });

        holder.checkBoxRemover.setOnClickListener(v -> {
            if (holder.checkBoxRemover.isChecked()) {
                selecionadosParaRemocao.add(anuncio);
            } else {
                selecionadosParaRemocao.remove(anuncio);
            }
        });
    }

    @Override
    public int getItemCount() {
        return anunciosFavoritados != null ? anunciosFavoritados.size() : 0;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView nomeProduto, precoProduto, descontoProduto, avaliacao, txtVendidosAdapter, txtValorAntigo;
        ImageView imagemProduto;
        ConstraintLayout conLayAva;
        CheckBox checkBoxRemover;

        public MyViewHolder(View view) {
            super(view);
            nomeProduto = view.findViewById(R.id.text_nome);
            precoProduto = view.findViewById(R.id.text_preco);
            descontoProduto = view.findViewById(R.id.txtDesconto);
            avaliacao = view.findViewById(R.id.txtAvaAdaPro);
            conLayAva = view.findViewById(R.id.conLayAva);
            imagemProduto = view.findViewById(R.id.image_foto_produto);
            txtVendidosAdapter = view.findViewById(R.id.txtVendidosAdapter);
            txtValorAntigo = view.findViewById(R.id.txtValorAntigo);
            checkBoxRemover = view.findViewById(R.id.checkBoxRemover);
        }
    }
}