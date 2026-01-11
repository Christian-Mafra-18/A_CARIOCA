package com.boss.analyticsacademy.fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.boss.analyticsacademy.R;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link AdicionarAnuncioFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class AdicionarAnuncioFragment extends Fragment {



    public AdicionarAnuncioFragment() {
        // Required empty public constructor
    }
    public static AdicionarAnuncioFragment newInstance(String param1, String param2) {
        AdicionarAnuncioFragment fragment = new AdicionarAnuncioFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);



        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {

        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_adicionar_anuncio, container, false);
    }
}