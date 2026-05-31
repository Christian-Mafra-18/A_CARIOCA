package com.boss.analyticsacademy.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.activitys.CadastroVendedorActivity;
import com.boss.analyticsacademy.model.VendedorModel;

public class CadastroVendedorStep4PFFragment extends Fragment {

    private Button buttonUploadDocPf, buttonUploadSelfieKycPf, buttonUploadSelfieDocPf, buttonUploadComprovanteResidenciaPf;

    private VendedorModel vendedorModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cadastro_step4_pf, container, false);

        inicializarComponentes(view);

        if (getActivity() instanceof CadastroVendedorActivity) {
            vendedorModel = ((CadastroVendedorActivity) getActivity()).getVendedorModel();
            preencherDados();
        }

        return view;
    }

    private void inicializarComponentes(View view) {
        buttonUploadDocPf = view.findViewById(R.id.button_upload_doc_pf);
        buttonUploadSelfieKycPf = view.findViewById(R.id.button_upload_selfie_kyc_pf);
        buttonUploadSelfieDocPf = view.findViewById(R.id.button_upload_selfie_doc_pf);
        buttonUploadComprovanteResidenciaPf = view.findViewById(R.id.button_upload_comprovante_residencia_pf);

        buttonUploadDocPf.setOnClickListener(v -> {
            if (getActivity() instanceof CadastroVendedorActivity) {
                ((CadastroVendedorActivity) getActivity()).pickImage("foto_documento");
            }
        });

        buttonUploadSelfieKycPf.setOnClickListener(v -> {
            if (getActivity() instanceof CadastroVendedorActivity) {
                ((CadastroVendedorActivity) getActivity()).pickImage("selfie_verificacao");
            }
        });

        buttonUploadSelfieDocPf.setOnClickListener(v -> {
            if (getActivity() instanceof CadastroVendedorActivity) {
                ((CadastroVendedorActivity) getActivity()).pickImage("selfie_com_documento");
            }
        });

        buttonUploadComprovanteResidenciaPf.setOnClickListener(v -> {
            if (getActivity() instanceof CadastroVendedorActivity) {
                ((CadastroVendedorActivity) getActivity()).pickImage("comprovante_residencia");
            }
        });
    }

    private void preencherDados() {
        if (vendedorModel != null) {
            // Preencher com URLs de documentos se já existirem
            // Ex: if (vendedorModel.getUrlFotoDocumento() != null) { /* Atualizar UI */ }
        }
    }

    public boolean validarDados() {
        boolean valido = true;

        // Adicionar validação para todos os uploads de documentos
        if (vendedorModel.getUrlFotoDocumento() == null || vendedorModel.getUrlFotoDocumento().isEmpty()) {
            Toast.makeText(getContext(), "Por favor, faça o upload da foto do documento.", Toast.LENGTH_SHORT).show();
            valido = false;
        }
        if (vendedorModel.getUrlSelfieVerificacao() == null || vendedorModel.getUrlSelfieVerificacao().isEmpty()) {
            Toast.makeText(getContext(), "Por favor, faça o upload da selfie para verificação.", Toast.LENGTH_SHORT).show();
            valido = false;
        }
        if (vendedorModel.getUrlSelfieComDocumento() == null || vendedorModel.getUrlSelfieComDocumento().isEmpty()) {
            Toast.makeText(getContext(), "Por favor, faça o upload da selfie com documento.", Toast.LENGTH_SHORT).show();
            valido = false;
        }
        if (vendedorModel.getUrlComprovanteResidencia() == null || vendedorModel.getUrlComprovanteResidencia().isEmpty()) {
            Toast.makeText(getContext(), "Por favor, faça o upload do comprovante de residência.", Toast.LENGTH_SHORT).show();
            valido = false;
        }

        return valido;
    }

    public void coletarDados() {
        if (vendedorModel != null) {
            // URLs dos documentos já são coletadas via o método pickImage da Activity
        }
    }
}