package com.boss.analyticsacademy.fragments;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.AdapterPosicaoHanking;
import com.boss.analyticsacademy.model.HankingPosicoesModel;

import java.util.ArrayList;
import java.util.List;

public class ViewPagerRankingFragment extends Fragment {
    private RecyclerView recyclerView;
    private List<HankingPosicoesModel> listaPosicoesHanking = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_ranking, container, false);

        recyclerView = view.findViewById(R.id.recycler_view_ranking);

        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL,false);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setHasFixedSize(true);
        //Config Adapter
        listaPosicoesHanking.clear();
        preparaCartazVertical();
        AdapterPosicaoHanking adapterPosicaoHanking = new AdapterPosicaoHanking(listaPosicoesHanking,getContext());
        recyclerView.setAdapter(adapterPosicaoHanking);


        return view;
    }
    private void preparaCartazVertical() {
        HankingPosicoesModel g = new HankingPosicoesModel("Gabriel Nunes", 1, 876, R.drawable.ps1);
        this.listaPosicoesHanking.add(g);
        g = new HankingPosicoesModel("Beatriz Pereira", 2, 823, R.drawable.ps3);
        this.listaPosicoesHanking.add(g);
        g = new HankingPosicoesModel("Karina Sales", 3, 796, R.drawable.ps4);
        this.listaPosicoesHanking.add(g);
        g = new HankingPosicoesModel("Emanuel Kaira", 4, 776, R.drawable.ps2);
        this.listaPosicoesHanking.add(g);
        g = new HankingPosicoesModel("Tarimez Ares", 5, 734, R.drawable.ps5);
        this.listaPosicoesHanking.add(g);
        g = new HankingPosicoesModel("Bianca Lopes", 6, 724, R.drawable.ps6);
        this.listaPosicoesHanking.add(g);
        g = new HankingPosicoesModel("Lucas Ramiro", 7, 634, R.drawable.ps7);
        this.listaPosicoesHanking.add(g);
        g = new HankingPosicoesModel("Fritz Feigl", 8, 434, R.drawable.fritz);
        this.listaPosicoesHanking.add(g);
    }
}