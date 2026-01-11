package com.boss.analyticsacademy.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.GameItem;
import java.util.List;

public class AdapterGame extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_CHAPTER = 0;
    private static final int TYPE_UNIT = 1;

    private List<GameItem> gameItems;
    private Context context;
    private OnStageClickListener onStageClickListener;

    public interface OnStageClickListener {
        void onStageClick(GameItem.Stage stage, int unitNumber);
    }

    public AdapterGame(Context context, List<GameItem> gameItems) {
        this.context = context;
        this.gameItems = gameItems;
    }

    public void setOnStageClickListener(OnStageClickListener listener) {
        this.onStageClickListener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        return gameItems.get(position).getType().equals("chapter") ? TYPE_CHAPTER : TYPE_UNIT;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);

        if (viewType == TYPE_CHAPTER) {
            View view = inflater.inflate(R.layout.item_chapter_header, parent, false);
            return new ChapterViewHolder(view);
        } else {
            View view = inflater.inflate(R.layout.item_unit_stages, parent, false);
            return new UnitViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        GameItem item = gameItems.get(position);

        if (holder instanceof ChapterViewHolder) {
            ((ChapterViewHolder) holder).bind(item);
        } else if (holder instanceof UnitViewHolder) {
            ((UnitViewHolder) holder).bind(item);
        }
    }

    @Override
    public int getItemCount() {
        return gameItems.size();
    }

    // ViewHolder para capítulos
    class ChapterViewHolder extends RecyclerView.ViewHolder {
        TextView chapterTitle;

        public ChapterViewHolder(@NonNull View itemView) {
            super(itemView);
            chapterTitle = itemView.findViewById(R.id.chapterTitle);
        }

        public void bind(GameItem item) {
            chapterTitle.setText(item.getTitle());
        }
    }

    // ViewHolder para unidades com etapas
    class UnitViewHolder extends RecyclerView.ViewHolder {
//        TextView unitTitle;
//        TextView unitSubtitle;
        LinearLayout stagesContainer;

        // ImageViews para as etapas
        ImageView stage1, stage2, stage3, stage4, stage5, stage6, stage7;

        public UnitViewHolder(@NonNull View itemView) {
            super(itemView);
//            unitTitle = itemView.findViewById(R.id.unitTitle);
//            unitSubtitle = itemView.findViewById(R.id.unitSubtitle);
            stagesContainer = itemView.findViewById(R.id.stagesContainer);

            // Inicializar ImageViews das etapas
            stage1 = itemView.findViewById(R.id.stage1);
            stage2 = itemView.findViewById(R.id.stage2);
            stage3 = itemView.findViewById(R.id.stage3);
            stage4 = itemView.findViewById(R.id.stage4);
            stage5 = itemView.findViewById(R.id.stage5);
            stage6 = itemView.findViewById(R.id.stage6);
            stage7 = itemView.findViewById(R.id.stage7);
        }

        public void bind(GameItem item) {
//            unitTitle.setText("Unit " + item.getUnitNumber());
//            unitSubtitle.setText(item.getUnitTitle());

            // Array com todas as ImageViews das etapas
            ImageView[] stageViews = {stage1, stage2, stage3, stage4, stage5, stage6, stage7};

            // Configurar as etapas
            GameItem.Stage[] stages = item.getStages();
            if (stages != null) {
                for (int i = 0; i < stageViews.length && i < stages.length; i++) {
                    final GameItem.Stage stage = stages[i];
                    final ImageView stageView = stageViews[i];

                    // Configurar aparência baseada no status
                    configureStageAppearance(stageView, stage);

                    // Configurar click listener
                    stageView.setOnClickListener(v -> {
                        if (onStageClickListener != null && !stage.getStatus().equals("locked")) {
                            onStageClickListener.onStageClick(stage, item.getUnitNumber());
                        }
                    });

                    stageView.setVisibility(View.VISIBLE);
                }

                // Ocultar etapas não utilizadas
                for (int i = stages.length; i < stageViews.length; i++) {
                    stageViews[i].setVisibility(View.GONE);
                }
            }
        }

        private void configureStageAppearance(ImageView stageView, GameItem.Stage stage) {
            switch (stage.getStatus()) {
                case "completed":
                    stageView.setImageResource(R.drawable.background_btn_conteudo_principal); // Ícone de completado
                    stageView.setAlpha(1.0f);
                    stageView.setEnabled(true);
                    break;
                case "current":
                    stageView.setImageResource(R.drawable.background_btn_etapa_locked); // Ícone atual
                    stageView.setAlpha(1.0f);
                    stageView.setEnabled(true);
                    break;
                case "locked":
                default:
                    stageView.setImageResource(R.drawable.background_btn_etapa_locked); // Ícone bloqueado
                    stageView.setAlpha(0.5f);
                    stageView.setEnabled(false);
                    break;
            }
        }
    }
}