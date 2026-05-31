package com.boss.analyticsacademy.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.activitys.CadastroVendedorActivity;
import com.boss.analyticsacademy.model.VendedorModel;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Objects;

public class CadastroVendedorStep3Fragment extends Fragment {

    private TextInputEditText editNomeLoja, editSlugLoja, editDescricaoLoja, editPoliticaTroca, editPrazoEnvio, editHorarioAtendimento;
    private Button buttonUploadLogo, buttonUploadBanner;
    private Spinner spinnerCategoriaPrincipal;

    private VendedorModel vendedorModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cadastro_step3, container, false);

        inicializarComponentes(view);
        configurarSpinnerCategoriaPrincipal();

        if (getActivity() instanceof CadastroVendedorActivity) {
            vendedorModel = ((CadastroVendedorActivity) getActivity()).getVendedorModel();
            preencherDados();
        }

        return view;
    }

    private void inicializarComponentes(View view) {
        editNomeLoja = view.findViewById(R.id.edit_nome_loja);
        editSlugLoja = view.findViewById(R.id.edit_slug_loja);
        editDescricaoLoja = view.findViewById(R.id.edit_descricao_loja);
        editPoliticaTroca = view.findViewById(R.id.edit_politica_troca);
        editPrazoEnvio = view.findViewById(R.id.edit_prazo_envio);
        editHorarioAtendimento = view.findViewById(R.id.edit_horario_atendimento);
        buttonUploadLogo = view.findViewById(R.id.button_upload_logo);
        buttonUploadBanner = view.findViewById(R.id.button_upload_banner);
        spinnerCategoriaPrincipal = view.findViewById(R.id.spinner_categoria_principal);

        buttonUploadLogo.setOnClickListener(v -> {
            if (getActivity() instanceof CadastroVendedorActivity) {
                ((CadastroVendedorActivity) getActivity()).pickImage("logo");
            }
        });

        buttonUploadBanner.setOnClickListener(v -> {
            if (getActivity() instanceof CadastroVendedorActivity) {
                ((CadastroVendedorActivity) getActivity()).pickImage("banner_loja");
            }
        });
    }

    private void configurarSpinnerCategoriaPrincipal() {
        String[] categorias = {"Eletrônicos", "Moda", "Casa e Decoração", "Esportes", "Livros", "Outros"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, categorias);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoriaPrincipal.setAdapter(adapter);
    }

    private void preencherDados() {
        if (vendedorModel != null) {
            editNomeLoja.setText(vendedorModel.getNomeLoja());
            editSlugLoja.setText(vendedorModel.getSlugLoja());
            editDescricaoLoja.setText(vendedorModel.getDescricaoLoja());
            editPoliticaTroca.setText(vendedorModel.getPoliticaTroca());
            editPrazoEnvio.setText(vendedorModel.getPrazoEnvio());
            editHorarioAtendimento.setText(vendedorModel.getHorarioAtendimento());

            if (vendedorModel.getCategoriaPrincipal() != null) {
                String[] categorias = {"Eletrônicos", "Moda", "Casa e Decoração", "Esportes", "Livros", "Outros"};
                for (int i = 0; i < categorias.length; i++) {
                    if (categorias[i].equals(vendedorModel.getCategoriaPrincipal())) {
                        spinnerCategoriaPrincipal.setSelection(i);
                        break;
                    }
                }
            }
        }
    }

    public boolean validarDados() {
        boolean valido = true;

        String nomeLoja = Objects.requireNonNull(editNomeLoja.getText()).toString().trim();
        String slugLoja = Objects.requireNonNull(editSlugLoja.getText()).toString().trim();
        String descricaoLoja = Objects.requireNonNull(editDescricaoLoja.getText()).toString().trim();
        String politicaTroca = Objects.requireNonNull(editPoliticaTroca.getText()).toString().trim();
        String prazoEnvio = Objects.requireNonNull(editPrazoEnvio.getText()).toString().trim();
        String horarioAtendimento = Objects.requireNonNull(editHorarioAtendimento.getText()).toString().trim();

        if (nomeLoja.isEmpty()) {
            editNomeLoja.setError("Campo obrigatório");
            valido = false;
        }
        if (slugLoja.isEmpty()) {
            editSlugLoja.setError("Campo obrigatório");
            valido = false;
        }
        if (descricaoLoja.isEmpty()) {
            editDescricaoLoja.setError("Campo obrigatório");
            valido = false;
        }
        if (politicaTroca.isEmpty()) {
            editPoliticaTroca.setError("Campo obrigatório");
            valido = false;
        }
        if (prazoEnvio.isEmpty()) {
            editPrazoEnvio.setError("Campo obrigatório");
            valido = false;
        }
        if (horarioAtendimento.isEmpty()) {
            editHorarioAtendimento.setError("Campo obrigatório");
            valido = false;
        }

        // Validação para upload de logo e banner
        if (vendedorModel.getUrlLogo() == null || vendedorModel.getUrlLogo().isEmpty()) {
            // Poderia mostrar um Toast ou um erro visual no botão
            Toast.makeText(getContext(), "Por favor, faça o upload da logo da loja.", Toast.LENGTH_SHORT).show();
            valido = false;
        }
        if (vendedorModel.getUrlBannerLoja() == null || vendedorModel.getUrlBannerLoja().isEmpty()) {
            Toast.makeText(getContext(), "Por favor, faça o upload do banner da loja.", Toast.LENGTH_SHORT).show();
            valido = false;
        }

        return valido;
    }

    public void coletarDados() {
        if (vendedorModel != null) {
            vendedorModel.setNomeLoja(Objects.requireNonNull(editNomeLoja.getText()).toString().trim());
            vendedorModel.setSlugLoja(Objects.requireNonNull(editSlugLoja.getText()).toString().trim());
            vendedorModel.setDescricaoLoja(Objects.requireNonNull(editDescricaoLoja.getText()).toString().trim());
            vendedorModel.setPoliticaTroca(Objects.requireNonNull(editPoliticaTroca.getText()).toString().trim());
            vendedorModel.setPrazoEnvio(Objects.requireNonNull(editPrazoEnvio.getText()).toString().trim());
            vendedorModel.setHorarioAtendimento(Objects.requireNonNull(editHorarioAtendimento.getText()).toString().trim());
            vendedorModel.setCategoriaPrincipal(spinnerCategoriaPrincipal.getSelectedItem().toString());
            // Subcategorias, URLs de logo e banner já são coletadas via o método pickImage da Activity
        }
    }
}