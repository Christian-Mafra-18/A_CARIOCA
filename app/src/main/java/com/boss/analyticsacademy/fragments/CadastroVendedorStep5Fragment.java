package com.boss.analyticsacademy.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.activitys.CadastroVendedorActivity;
import com.boss.analyticsacademy.model.VendedorModel;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class CadastroVendedorStep5Fragment extends Fragment {

    private TextInputEditText editBanco, editAgencia, editConta, editDigitoConta, editTitularConta, editCpfCnpjTitular, editChavePix, editMetodoSaquePreferido;
    private TextInputEditText editPrazoMedioEnvio, editTransportadorasAceitas, editFreteGratisAcimaDe, editPoliticaCancelamento, editDiasUteisOperacao;
    private Spinner spinnerTipoConta;
    private CheckBox checkboxAceitaRetiradaLocal;

    private VendedorModel vendedorModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cadastro_step5, container, false);

        inicializarComponentes(view);
        configurarSpinnerTipoConta();

        if (getActivity() instanceof CadastroVendedorActivity) {
            vendedorModel = ((CadastroVendedorActivity) getActivity()).getVendedorModel();
            preencherDados();
        }

        return view;
    }

    private void inicializarComponentes(View view) {
        editBanco = view.findViewById(R.id.edit_banco);
        editAgencia = view.findViewById(R.id.edit_agencia);
        editConta = view.findViewById(R.id.edit_conta);
        editDigitoConta = view.findViewById(R.id.edit_digito_conta);
        editTitularConta = view.findViewById(R.id.edit_titular_conta);
        editCpfCnpjTitular = view.findViewById(R.id.edit_cpf_cnpj_titular);
        editChavePix = view.findViewById(R.id.edit_chave_pix);
        editMetodoSaquePreferido = view.findViewById(R.id.edit_metodo_saque_preferido);
        spinnerTipoConta = view.findViewById(R.id.spinner_tipo_conta);

        editPrazoMedioEnvio = view.findViewById(R.id.edit_prazo_medio_envio);
        editTransportadorasAceitas = view.findViewById(R.id.edit_transportadoras_aceitas);
        checkboxAceitaRetiradaLocal = view.findViewById(R.id.checkbox_aceita_retirada_local);
        editFreteGratisAcimaDe = view.findViewById(R.id.edit_frete_gratis_acima_de);
        editPoliticaCancelamento = view.findViewById(R.id.edit_politica_cancelamento);
        editDiasUteisOperacao = view.findViewById(R.id.edit_dias_uteis_operacao);
    }

    private void configurarSpinnerTipoConta() {
        String[] tiposConta = {"Corrente", "Poupança"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, tiposConta);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTipoConta.setAdapter(adapter);
    }

    private void preencherDados() {
        if (vendedorModel != null) {
            editBanco.setText(vendedorModel.getBanco());
            editAgencia.setText(vendedorModel.getAgencia());
            editConta.setText(vendedorModel.getConta());
            editDigitoConta.setText(vendedorModel.getDigitoConta());
            editTitularConta.setText(vendedorModel.getTitularConta());
            editCpfCnpjTitular.setText(vendedorModel.getCpfCnpjTitular());
            editChavePix.setText(vendedorModel.getChavePix());
            editMetodoSaquePreferido.setText(vendedorModel.getMetodoPreferidoSaque());

            if (vendedorModel.getTipoConta() != null) {
                String[] tiposConta = {"Corrente", "Poupança"};
                for (int i = 0; i < tiposConta.length; i++) {
                    if (tiposConta[i].equals(vendedorModel.getTipoConta())) {
                        spinnerTipoConta.setSelection(i);
                        break;
                    }
                }
            }

            editPrazoMedioEnvio.setText(vendedorModel.getPrazoMedioEnvio());
            if (vendedorModel.getTransportadorasAceitas() != null) {
                editTransportadorasAceitas.setText(android.text.TextUtils.join(", ", vendedorModel.getTransportadorasAceitas()));
            }
            checkboxAceitaRetiradaLocal.setChecked(vendedorModel.isAceitaRetirada());
            editFreteGratisAcimaDe.setText(String.valueOf(vendedorModel.getFreteGratisAcimaDe()));
            editPoliticaCancelamento.setText(vendedorModel.getPoliticaCancelamento());
            editDiasUteisOperacao.setText(vendedorModel.getDiasUteisOperacao());
        }
    }

    public boolean validarDados() {
        boolean valido = true;

        String banco = Objects.requireNonNull(editBanco.getText()).toString().trim();
        String agencia = Objects.requireNonNull(editAgencia.getText()).toString().trim();
        String conta = Objects.requireNonNull(editConta.getText()).toString().trim();
        String digitoConta = Objects.requireNonNull(editDigitoConta.getText()).toString().trim();
        String titularConta = Objects.requireNonNull(editTitularConta.getText()).toString().trim();
        String cpfCnpjTitular = Objects.requireNonNull(editCpfCnpjTitular.getText()).toString().trim();

        if (banco.isEmpty()) { editBanco.setError("Campo obrigatório"); valido = false; }
        if (agencia.isEmpty()) { editAgencia.setError("Campo obrigatório"); valido = false; }
        if (conta.isEmpty()) { editConta.setError("Campo obrigatório"); valido = false; }
        if (digitoConta.isEmpty()) { editDigitoConta.setError("Campo obrigatório"); valido = false; }
        if (titularConta.isEmpty()) { editTitularConta.setError("Campo obrigatório"); valido = false; }
        if (cpfCnpjTitular.isEmpty()) { editCpfCnpjTitular.setError("Campo obrigatório"); valido = false; } // TODO: Validação de CPF/CNPJ

        // Validações para dados operacionais
        String prazoMedioEnvio = Objects.requireNonNull(editPrazoMedioEnvio.getText()).toString().trim();
        String transportadorasAceitas = Objects.requireNonNull(editTransportadorasAceitas.getText()).toString().trim();
        String politicaCancelamento = Objects.requireNonNull(editPoliticaCancelamento.getText()).toString().trim();
        String diasUteisOperacao = Objects.requireNonNull(editDiasUteisOperacao.getText()).toString().trim();

        if (prazoMedioEnvio.isEmpty()) { editPrazoMedioEnvio.setError("Campo obrigatório"); valido = false; }
        if (transportadorasAceitas.isEmpty()) { editTransportadorasAceitas.setError("Campo obrigatório"); valido = false; }
        if (politicaCancelamento.isEmpty()) { editPoliticaCancelamento.setError("Campo obrigatório"); valido = false; }
        if (diasUteisOperacao.isEmpty()) { editDiasUteisOperacao.setError("Campo obrigatório"); valido = false; }

        return valido;
    }

    public void coletarDados() {
        if (vendedorModel != null) {
            vendedorModel.setTipoConta(spinnerTipoConta.getSelectedItem().toString());
            vendedorModel.setBanco(Objects.requireNonNull(editBanco.getText()).toString().trim());
            vendedorModel.setAgencia(Objects.requireNonNull(editAgencia.getText()).toString().trim());
            vendedorModel.setConta(Objects.requireNonNull(editConta.getText()).toString().trim());
            vendedorModel.setDigitoConta(Objects.requireNonNull(editDigitoConta.getText()).toString().trim());
            vendedorModel.setTitularConta(Objects.requireNonNull(editTitularConta.getText()).toString().trim());
            vendedorModel.setCpfCnpjTitular(Objects.requireNonNull(editCpfCnpjTitular.getText()).toString().trim());
            vendedorModel.setChavePix(Objects.requireNonNull(editChavePix.getText()).toString().trim());
            vendedorModel.setMetodoPreferidoSaque(Objects.requireNonNull(editMetodoSaquePreferido.getText()).toString().trim());

            vendedorModel.setPrazoMedioEnvio(Objects.requireNonNull(editPrazoMedioEnvio.getText()).toString().trim());
            vendedorModel.setTransportadorasAceitas(Arrays.asList(Objects.requireNonNull(editTransportadorasAceitas.getText()).toString().trim().split(",\\s*")));
            vendedorModel.setAceitaRetirada(checkboxAceitaRetiradaLocal.isChecked());
            try {
                vendedorModel.setFreteGratisAcimaDe(Double.parseDouble(Objects.requireNonNull(editFreteGratisAcimaDe.getText()).toString().trim()));
            } catch (NumberFormatException e) {
                vendedorModel.setFreteGratisAcimaDe(0.0);
            }
            vendedorModel.setPoliticaCancelamento(Objects.requireNonNull(editPoliticaCancelamento.getText()).toString().trim());
            vendedorModel.setDiasUteisOperacao(Objects.requireNonNull(editDiasUteisOperacao.getText()).toString().trim());
        }
    }
}