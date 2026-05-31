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
import com.boss.analyticsacademy.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Objects;

public class CadastroVendedorStep4PJFragment extends Fragment {

    private TextInputEditText editRazaoSocial, editNomeFantasia, editCnpj, editInscricaoEstadual, editInscricaoMunicipal, editCnaePrincipal, editRegimeTributario, editDataAbertura, editEnderecoComercial, editTelefoneComercial, editEmailComercial;
    private TextInputEditText editNomeSocio, editCpfSocio, editParticipacaoSocietaria;
    private Button buttonUploadDocSocio;

    private VendedorModel vendedorModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cadastro_step4_pj, container, false);

        inicializarComponentes(view);

        if (getActivity() instanceof CadastroVendedorActivity) {
            vendedorModel = ((CadastroVendedorActivity) getActivity()).getVendedorModel();
            preencherDados();
        }

        return view;
    }

    private void inicializarComponentes(View view) {
        editRazaoSocial = view.findViewById(R.id.edit_razao_social);
        editNomeFantasia = view.findViewById(R.id.edit_nome_fantasia);
        editCnpj = view.findViewById(R.id.edit_cnpj);
        editInscricaoEstadual = view.findViewById(R.id.edit_inscricao_estadual);
        editInscricaoMunicipal = view.findViewById(R.id.edit_inscricao_municipal);
        editCnaePrincipal = view.findViewById(R.id.edit_cnae_principal);
        editRegimeTributario = view.findViewById(R.id.edit_regime_tributario);
        editDataAbertura = view.findViewById(R.id.edit_data_abertura);
        editEnderecoComercial = view.findViewById(R.id.edit_endereco_comercial);
        editTelefoneComercial = view.findViewById(R.id.edit_telefone_comercial);
        editEmailComercial = view.findViewById(R.id.edit_email_comercial);
        editNomeSocio = view.findViewById(R.id.edit_nome_socio);
        editCpfSocio = view.findViewById(R.id.edit_cpf_socio);
        editParticipacaoSocietaria = view.findViewById(R.id.edit_participacao_societaria);
        buttonUploadDocSocio = view.findViewById(R.id.button_upload_doc_socio);

        buttonUploadDocSocio.setOnClickListener(v -> {
            if (getActivity() instanceof CadastroVendedorActivity) {
                ((CadastroVendedorActivity) getActivity()).pickImage("documento_socio");
            }
        });
    }

    private void preencherDados() {
        if (vendedorModel != null) {
            editRazaoSocial.setText(vendedorModel.getRazaoSocial());
            editNomeFantasia.setText(vendedorModel.getNomeFantasia());
            editCnpj.setText(vendedorModel.getCnpj());
            editInscricaoEstadual.setText(vendedorModel.getInscricaoEstadual());
            editInscricaoMunicipal.setText(vendedorModel.getInscricaoMunicipal());
            editCnaePrincipal.setText(vendedorModel.getCnaePrincipal());
            editRegimeTributario.setText(vendedorModel.getRegimeTributario());
            editDataAbertura.setText(vendedorModel.getDataAbertura());
            editEnderecoComercial.setText(vendedorModel.getEnderecoComercial());
            editTelefoneComercial.setText(vendedorModel.getTelefoneComercial());
            editEmailComercial.setText(vendedorModel.getEmailComercial());
            editNomeSocio.setText(vendedorModel.getNomeSocioResponsavel());
            editCpfSocio.setText(vendedorModel.getCpfSocio());
            editParticipacaoSocietaria.setText(String.valueOf(vendedorModel.getParticipacaoSocietaria()));
        }
    }

    public boolean validarDados() {
        boolean valido = true;

        String razaoSocial = Objects.requireNonNull(editRazaoSocial.getText()).toString().trim();
        String cnpj = Objects.requireNonNull(editCnpj.getText()).toString().trim();
        String cnaePrincipal = Objects.requireNonNull(editCnaePrincipal.getText()).toString().trim();
        String regimeTributario = Objects.requireNonNull(editRegimeTributario.getText()).toString().trim();
        String dataAbertura = Objects.requireNonNull(editDataAbertura.getText()).toString().trim();
        String enderecoComercial = Objects.requireNonNull(editEnderecoComercial.getText()).toString().trim();
        String telefoneComercial = Objects.requireNonNull(editTelefoneComercial.getText()).toString().trim();
        String emailComercial = Objects.requireNonNull(editEmailComercial.getText()).toString().trim();
        String nomeSocio = Objects.requireNonNull(editNomeSocio.getText()).toString().trim();
        String cpfSocio = Objects.requireNonNull(editCpfSocio.getText()).toString().trim();
        String participacaoSocietaria = Objects.requireNonNull(editParticipacaoSocietaria.getText()).toString().trim();

        if (ValidationUtils.isEmpty(razaoSocial)) { editRazaoSocial.setError("Campo obrigatório"); valido = false; }
        if (ValidationUtils.isEmpty(cnpj)) {
            editCnpj.setError("Campo obrigatório");
            valido = false;
        } else if (!ValidationUtils.isValidCNPJ(cnpj)) {
            editCnpj.setError("CNPJ inválido");
            valido = false;
        }
        if (ValidationUtils.isEmpty(cnaePrincipal)) { editCnaePrincipal.setError("Campo obrigatório"); valido = false; }
        if (ValidationUtils.isEmpty(regimeTributario)) { editRegimeTributario.setError("Campo obrigatório"); valido = false; }
        if (ValidationUtils.isEmpty(dataAbertura)) { editDataAbertura.setError("Campo obrigatório"); valido = false; }
        if (ValidationUtils.isEmpty(enderecoComercial)) { editEnderecoComercial.setError("Campo obrigatório"); valido = false; }
        if (ValidationUtils.isEmpty(telefoneComercial)) { editTelefoneComercial.setError("Campo obrigatório"); valido = false; }
        if (ValidationUtils.isEmpty(emailComercial)) {
            editEmailComercial.setError("Campo obrigatório");
            valido = false;
        } else if (!ValidationUtils.isValidEmail(emailComercial)) {
            editEmailComercial.setError("E-mail inválido");
            valido = false;
        }
        if (ValidationUtils.isEmpty(nomeSocio)) { editNomeSocio.setError("Campo obrigatório"); valido = false; }
        if (ValidationUtils.isEmpty(cpfSocio)) {
            editCpfSocio.setError("Campo obrigatório");
            valido = false;
        } else if (!ValidationUtils.isValidCPF(cpfSocio)) {
            editCpfSocio.setError("CPF inválido");
            valido = false;
        }
        if (ValidationUtils.isEmpty(participacaoSocietaria)) { editParticipacaoSocietaria.setError("Campo obrigatório"); valido = false; }

        // Adicionar validação para upload de documento do sócio
        if (vendedorModel.getUrlDocumentoSocio() == null || vendedorModel.getUrlDocumentoSocio().isEmpty()) {
            Toast.makeText(getContext(), "Por favor, faça o upload do documento do sócio.", Toast.LENGTH_SHORT).show();
            valido = false;
        }

        return valido;
    }

    public void coletarDados() {
        if (vendedorModel != null) {
            vendedorModel.setRazaoSocial(Objects.requireNonNull(editRazaoSocial.getText()).toString().trim());
            vendedorModel.setNomeFantasia(Objects.requireNonNull(editNomeFantasia.getText()).toString().trim());
            vendedorModel.setCnpj(Objects.requireNonNull(editCnpj.getText()).toString().trim());
            vendedorModel.setInscricaoEstadual(Objects.requireNonNull(editInscricaoEstadual.getText()).toString().trim());
            vendedorModel.setInscricaoMunicipal(Objects.requireNonNull(editInscricaoMunicipal.getText()).toString().trim());
            vendedorModel.setCnaePrincipal(Objects.requireNonNull(editCnaePrincipal.getText()).toString().trim());
            vendedorModel.setRegimeTributario(Objects.requireNonNull(editRegimeTributario.getText()).toString().trim());
            vendedorModel.setDataAbertura(Objects.requireNonNull(editDataAbertura.getText()).toString().trim());
            vendedorModel.setEnderecoComercial(Objects.requireNonNull(editEnderecoComercial.getText()).toString().trim());
            vendedorModel.setTelefoneComercial(Objects.requireNonNull(editTelefoneComercial.getText()).toString().trim());
            vendedorModel.setEmailComercial(Objects.requireNonNull(editEmailComercial.getText()).toString().trim());
            vendedorModel.setNomeSocioResponsavel(Objects.requireNonNull(editNomeSocio.getText()).toString().trim());
            vendedorModel.setCpfSocio(Objects.requireNonNull(editCpfSocio.getText()).toString().trim());
            try {
                vendedorModel.setParticipacaoSocietaria(Double.parseDouble(Objects.requireNonNull(editParticipacaoSocietaria.getText()).toString().trim()));
            } catch (NumberFormatException e) {
                vendedorModel.setParticipacaoSocietaria(0.0);
            }
            // URL do documento do sócio já é coletada via o método pickImage da Activity
        }
    }
}