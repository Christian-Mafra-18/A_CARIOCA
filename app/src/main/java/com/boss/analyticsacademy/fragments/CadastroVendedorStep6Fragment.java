package com.boss.analyticsacademy.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.activitys.CadastroVendedorActivity;
import com.boss.analyticsacademy.model.VendedorModel;

public class CadastroVendedorStep6Fragment extends Fragment {

    private CheckBox checkboxConsentimentoTermos;
    private TextView textVersaoTermos;

    private VendedorModel vendedorModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cadastro_step6, container, false);

        inicializarComponentes(view);

        if (getActivity() instanceof CadastroVendedorActivity) {
            vendedorModel = ((CadastroVendedorActivity) getActivity()).getVendedorModel();
            preencherDados();
        }

        return view;
    }

    private void inicializarComponentes(View view) {
        checkboxConsentimentoTermos = view.findViewById(R.id.checkbox_consentimento_termos);
        textVersaoTermos = view.findViewById(R.id.text_versao_termos);
    }

    private void preencherDados() {
        if (vendedorModel != null) {
            checkboxConsentimentoTermos.setChecked(vendedorModel.isConsentimentoTermos());
            textVersaoTermos.setText("Versão dos Termos: " + vendedorModel.getVersaoTermos());
        }
    }

    public boolean validarDados() {
        boolean valido = true;

        if (!checkboxConsentimentoTermos.isChecked()) {
            checkboxConsentimentoTermos.setError("Você deve aceitar os termos para continuar.");
            valido = false;
        }

        return valido;
    }

    public void coletarDados() {
        if (vendedorModel != null) {
            vendedorModel.setConsentimentoTermos(checkboxConsentimentoTermos.isChecked());
            // IP, Data, Dispositivo, Geolocalização serão coletados na Activity principal no momento do salvamento final
        }
    }
}