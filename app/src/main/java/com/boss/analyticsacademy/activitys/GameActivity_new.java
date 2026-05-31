package com.boss.analyticsacademy.activitys;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.AdapterGame;
import com.boss.analyticsacademy.model.GameItem;
import com.boss.analyticsacademy.utils.JsonUtils;

import java.util.ArrayList;
import java.util.List;

public class GameActivity_new extends AppCompatActivity implements AdapterGame.OnStageClickListener {

    private RecyclerView recyclerViewGameStages;
    private AdapterGame gameAdapter;
    private List<GameItem> gameItems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game_new);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_chat), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeViews();
        loadGameData();
        setupRecyclerView();
    }

    private void initializeViews() {
        recyclerViewGameStages = findViewById(R.id.recyclerViewGameStages);
    }

    private void loadGameData() {
        try {
            // Carregar dados do JSON
            gameItems = JsonUtils.loadGameDataFromAssets(this, "game_data.json");
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Erro ao carregar dados do jogo", Toast.LENGTH_SHORT).show();

            // Dados de fallback para teste
            gameItems = createFallbackData();
        }
    }

    private void setupRecyclerView() {
        gameAdapter = new AdapterGame(this, gameItems);
        gameAdapter.setOnStageClickListener(this);

        recyclerViewGameStages.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewGameStages.setAdapter(gameAdapter);

        // Adicionar espaçamento entre itens se necessário
        // recyclerViewGameStages.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
    }

    @Override
    public void onStageClick(GameItem.Stage stage, int unitNumber) {
        // Implementar navegação para a atividade da etapa
        Toast.makeText(this,
                "Clicou na etapa: " + stage.getTitle() + " (Unit " + unitNumber + ")",
                Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(getApplicationContext(), FragmentsActivity.class);
        intent.putExtra("fragments",6);
        startActivity(intent);
        // Exemplo de navegação para uma atividade de quiz/lição
        // Intent intent = new Intent(this, LessonActivity.class);
        // intent.putExtra("stage_id", stage.getStageId());
        // intent.putExtra("stage_title", stage.getTitle());
        // intent.putExtra("unit_number", unitNumber);
        // startActivity(intent);
    }

    private List<GameItem> createFallbackData() {
        // Dados de exemplo caso o JSON não carregue
        List<GameItem> fallbackItems = new ArrayList<>();

        // Capítulo 1
        GameItem chapter1 = new GameItem("chapter", "Capítulo 1 – Fundamentos da Química");
        fallbackItems.add(chapter1);

        // Unidade 1
        GameItem unit1 = new GameItem("unit", "");
        unit1.setUnitNumber(1);
        unit1.setUnitTitle("Introdução à Química");

        GameItem.Stage[] stages1 = {
                new GameItem.Stage("stage_1_1", "Conceitos Básicos", "completed", "icon_completed_stage"),
                new GameItem.Stage("stage_1_2", "Matéria e Energia", "current", "icon_current_stage"),
                new GameItem.Stage("stage_1_3", "Estados Físicos", "locked", "icon_locked_stage")
        };
        unit1.setStages(stages1);
        fallbackItems.add(unit1);

        // Capítulo 2
        GameItem chapter2 = new GameItem("chapter", "Capítulo 2 – Nomenclatura e Funções Químicas");
        fallbackItems.add(chapter2);

        // Unidade 2
        GameItem unit2 = new GameItem("unit", "");
        unit2.setUnitNumber(2);
        unit2.setUnitTitle("Funções Inorgânicas");

        GameItem.Stage[] stages2 = {
                new GameItem.Stage("stage_2_1", "Ácidos e Bases", "locked", "icon_locked_stage"),
                new GameItem.Stage("stage_2_2", "Sais e Óxidos", "locked", "icon_locked_stage")
        };
        unit2.setStages(stages2);
        fallbackItems.add(unit2);

        return fallbackItems;
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Atualizar dados se necessário (por exemplo, após completar uma etapa)
        if (gameAdapter != null) {
            gameAdapter.notifyDataSetChanged();
        }
    }
}

