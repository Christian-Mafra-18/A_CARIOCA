package com.boss.analyticsacademy.adapter;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.HistoryItem;
import com.boss.analyticsacademy.utils.HistoryBottomSheet;

import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private final List<HistoryItem> history;
    private final HistoryBottomSheet.OnHistoryClick listener;

    public HistoryAdapter(List<HistoryItem> history,
                          HistoryBottomSheet.OnHistoryClick listener) {
        this.history = history;
        this.listener = listener;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtExpression, txtResult;

        ViewHolder(View itemView) {
            super(itemView);
            txtExpression = itemView.findViewById(R.id.txtExpression);
            txtResult = itemView.findViewById(R.id.txtResult);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HistoryItem item = history.get(position);

        holder.txtExpression.setText(item.expression);
        holder.txtResult.setText(item.result);

        // Clique simples → joga expressão no display
        holder.itemView.setOnClickListener(v ->
                listener.onSelect(item.expression)
        );

        // Long press → copia resultado
        holder.itemView.setOnLongClickListener(v -> {
            ClipboardManager clipboard =
                    (ClipboardManager) v.getContext()
                            .getSystemService(Context.CLIPBOARD_SERVICE);

            ClipData clip = ClipData.newPlainText(
                    "Resultado", item.result);

            clipboard.setPrimaryClip(clip);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return history.size();
    }
}
