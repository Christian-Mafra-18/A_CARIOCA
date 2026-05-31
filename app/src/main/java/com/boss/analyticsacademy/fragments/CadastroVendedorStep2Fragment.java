package com.boss.analyticsacademy.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.activitys.CadastroVendedorActivity;
import com.boss.analyticsacademy.model.VendedorModel;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Objects;

public class CadastroVendedorStep2Fragment extends Fragment {

    private TextInputEditText editCep, editRua, editNumero, editComplemento, editBairro, editPais;

    private VendedorModel vendedorModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cadastro_step2, container, false);

        inicializarComponentes(view);

        if (getActivity() instanceof CadastroVendedorActivity) {
            vendedorModel = ((CadastroVendedorActivity) getActivity()).getVendedorModel();
            preencherDados();
        }

        return view;
    }

    private void inicializarComponentes(View view) {
        editCep = view.findViewById(R.id.edit_cep);
        editRua = view.findViewById(R.id.edit_rua);
        editNumero = view.findViewById(R.id.edit_numero);
        editComplemento = view.findViewById(R.id.edit_complemento);
        editBairro = view.findViewById(R.id.edit_bairro);
        editPais = view.findViewById(R.id.edit_pais);
    }

    private void preencherDados() {
        if (vendedorModel != null) {
            editCep.setText(vendedorModel.getCep());
            editRua.setText(vendedorModel.getRua());
            editNumero.setText(vendedorModel.getNumero());
            editComplemento.setText(vendedorModel.getComplemento());
            editBairro.setText(vendedorModel.getBairro());
            editPais.setText(vendedorModel.getPais());
        }
    }

    public boolean validarDados() {
        boolean valido = true;

        String cep = Objects.requireNonNull(editCep.getText()).toString().trim();
        String rua = Objects.requireNonNull(editRua.getText()).toString().trim();
        String numero = Objects.requireNonNull(editNumero.getText()).toString().trim();
        String bairro = Objects.requireNonNull(editBairro.getText()).toString().trim();
        String pais = Objects.requireNonNull(editPais.getText()).toString().trim();

        if (cep.isEmpty()) {
            editCep.setError("Campo obrigatório");
            valido = false;
        }
        if (rua.isEmpty()) {
            editRua.setError("Campo obrigatório");
            valido = false;
        }
        if (numero.isEmpty()) {
            editNumero.setError("Campo obrigatório");
            valido = false;
        }
        if (bairro.isEmpty()) {
            editBairro.setError("Campo obrigatório");
            valido = false;
        }
        if (pais.isEmpty()) {
            editPais.setError("Campo obrigatório");
            valido = false;
        }

        return valido;
    }

    public void coletarDados() {
        if (vendedorModel != null) {
            vendedorModel.setCep(Objects.requireNonNull(editCep.getText()).toString().trim());
            vendedorModel.setRua(Objects.requireNonNull(editRua.getText()).toString().trim());
            vendedorModel.setNumero(Objects.requireNonNull(editNumero.getText()).toString().trim());
            vendedorModel.setComplemento(Objects.requireNonNull(editComplemento.getText()).toString().trim());
            vendedorModel.setBairro(Objects.requireNonNull(editBairro.getText()).toString().trim());
            vendedorModel.setPais(Objects.requireNonNull(editPais.getText()).toString().trim());
        }
    }
}