package com.boss.analyticsacademy.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.MensagemModel;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AdapterChat extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<MensagemModel> mensagens;
    private String usuarioLogadoId;

    private static final int TIPO_DIREITA = 1;
    private static final int TIPO_ESQUERDA = 2;
    private static final int TIPO_DATA = 3;


    public AdapterChat(List<MensagemModel> mensagens, String usuarioLogadoId) {
        this.mensagens = mensagens;
        this.usuarioLogadoId = usuarioLogadoId;
    }

    @Override
    public int getItemViewType(int position) {
        MensagemModel msg = mensagens.get(position);

        if (msg.isDataSeparador()) {
            return TIPO_DATA;
        }
        if (msg.getSenderId() != null &&
                msg.getSenderId().equals(usuarioLogadoId)) {
            return TIPO_DIREITA;
        } else {
            return TIPO_ESQUERDA;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        if (viewType == TIPO_DIREITA) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_mensagem_direita, parent, false);
            return new DireitaViewHolder(view);

        } else if (viewType == TIPO_ESQUERDA) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_mensagem_esquerda, parent, false);
            return new EsquerdaViewHolder(view);

        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_data, parent, false);
            return new DataViewHolder(view);
        }

    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {



        MensagemModel mensagem = mensagens.get(position);


        if (mensagem == null) return;

        if (holder instanceof DataViewHolder) {

            DataViewHolder h = (DataViewHolder) holder;
            h.data.setText(mensagem.getTextoData());
            return;
        }

        String texto = mensagem.getText() == null
                ? ""
                : mensagem.getText();

        boolean mostrarHora = deveMostrarHora(position);

        if (holder instanceof DireitaViewHolder) {

            DireitaViewHolder h = (DireitaViewHolder) holder;

            h.mensagem.setText(texto);

            if (mostrarHora) {

                h.lastTime.setVisibility(View.VISIBLE);

                h.lastTime.setText(
                        formatarHora(mensagem.getCreatedAt())
                );

            } else {

                h.lastTime.setVisibility(View.GONE);
            }

        } else if (holder instanceof EsquerdaViewHolder) {

            EsquerdaViewHolder h = (EsquerdaViewHolder) holder;
            h.mensagem.setText(texto);

            if (mostrarHora) {
                h.lastTime.setVisibility(View.VISIBLE);
                h.lastTime.setText(formatarHora(mensagem.getCreatedAt()));

            } else {
                h.lastTime.setVisibility(View.GONE);
            }
        }
    }

    @Override
    public int getItemCount() {
        return mensagens.size();
    }


    private boolean deveMostrarHora(int position) {

        if (position == mensagens.size() - 1) {
            return true;
        }

        MensagemModel atual = mensagens.get(position);
        MensagemModel proxima = mensagens.get(position + 1);

        if (atual == null || proxima == null) {
            return true;
        }

        if (proxima.isDataSeparador()) {
            return true;
        }

        if (!atual.getSenderId().equals(proxima.getSenderId())) {
            return true;
        }

        long diferenca =
                proxima.getCreatedAt() - atual.getCreatedAt();

        return diferenca > (5 * 60 * 1000);
    }

    public void atualizarLista(List<MensagemModel> novaLista) {
        this.mensagens = novaLista;
        notifyDataSetChanged();
    }

    public void adicionarMensagem(MensagemModel mensagem) {

        mensagens.add(mensagem);

        notifyItemInserted(mensagens.size() - 1);
    }
    public static class DireitaViewHolder extends RecyclerView.ViewHolder {
        TextView mensagem;
        TextView lastTime;
        public DireitaViewHolder(@NonNull View itemView) {
            super(itemView);
            mensagem = itemView.findViewById(R.id.textMensagemDireita);
            lastTime = itemView.findViewById(R.id.textLastTimeDireita);
        }
    }
    public static class EsquerdaViewHolder extends RecyclerView.ViewHolder {
        TextView mensagem;
        TextView lastTime;


        public EsquerdaViewHolder(@NonNull View itemView) {
            super(itemView);
            mensagem = itemView.findViewById(R.id.textMensagemEsquerda);
            lastTime = itemView.findViewById(R.id.textLastTimeEsquerda);
        }
    }
    public static class DataViewHolder extends RecyclerView.ViewHolder {
        TextView data;

        public DataViewHolder(@NonNull View itemView) {
            super(itemView);
            data = itemView.findViewById(R.id.textData);
        }
    }
    public static String formatarHora(long timestamp) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(timestamp);

        int hora = cal.get(Calendar.HOUR_OF_DAY);
        int minuto = cal.get(Calendar.MINUTE);

        String periodo;

        if (hora >= 0 && hora < 6) {
            periodo = "da madrugada";
        } else if (hora < 12) {
            periodo = "da manhã";
        } else if (hora < 18) {
            periodo = "da tarde";
        } else {
            periodo = "da noite";
        }

        int horaFormatada = hora % 12;
        if (horaFormatada == 0) horaFormatada = 12;

        return String.format(Locale.getDefault(), "%d:%02d %s",
                horaFormatada, minuto, periodo);
    }
    public static String capitalize(String texto) {
        if (texto == null || texto.length() == 0) return texto;
        return texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }

}