package com.boss.analyticsacademy.fragments;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.activitys.CadastroVendedorActivity;
import com.boss.analyticsacademy.model.VendedorModel;
import com.boss.analyticsacademy.utils.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Objects;

public class CadastroVendedorStep1Fragment extends Fragment {

    private TextInputEditText editNomeCompleto, editCpf, editDataNascimento, editTelefoneWhatsapp;
    private Spinner spinnerSexo;
    private RadioGroup radioGroupTipoVendedor;
    private RadioButton radioPf, radioPj;

    private VendedorModel vendedorModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cadastro_step1, container, false);

        inicializarComponentes(view);
        configuracao_navegationbar_statusbar();

        configurarSpinnerSexo();
        configurarRadioGroupTipoVendedor();

        if (getActivity() instanceof CadastroVendedorActivity) {
            vendedorModel = ((CadastroVendedorActivity) getActivity()).getVendedorModel();
            preencherDados();
        }

        return view;
    }

    private void inicializarComponentes(View view) {
        editNomeCompleto = view.findViewById(R.id.edit_nome_completo);
        editCpf = view.findViewById(R.id.edit_cpf);
        editDataNascimento = view.findViewById(R.id.edit_data_nascimento);
        editTelefoneWhatsapp = view.findViewById(R.id.edit_telefone_whatsapp);
        spinnerSexo = view.findViewById(R.id.spinner_sexo);
        radioGroupTipoVendedor = view.findViewById(R.id.radio_group_tipo_vendedor);
        radioPf = view.findViewById(R.id.radio_pf);
        radioPj = view.findViewById(R.id.radio_pj);
    }

    private void configurarSpinnerSexo() {
        String[] sexos = {"Não Informar", "Masculino", "Feminino"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, sexos);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSexo.setAdapter(adapter);
    }

    private void configurarRadioGroupTipoVendedor() {
        radioGroupTipoVendedor.setOnCheckedChangeListener((group, checkedId) -> {
            if (vendedorModel != null) {
                vendedorModel.setPessoaJuridica(checkedId == R.id.radio_pj);
            }
        });
    }

    private void preencherDados() {
        if (vendedorModel != null) {
            editNomeCompleto.setText(vendedorModel.getNomeCompleto());
            editCpf.setText(vendedorModel.getCpf());
            editDataNascimento.setText(vendedorModel.getDataNascimento());
            editTelefoneWhatsapp.setText(vendedorModel.getTelefoneWhatsapp());

            if (vendedorModel.getSexo() != null) {
                String[] sexos = {"Não Informar", "Masculino", "Feminino"};
                for (int i = 0; i < sexos.length; i++) {
                    if (sexos[i].equals(vendedorModel.getSexo())) {
                        spinnerSexo.setSelection(i);
                        break;
                    }
                }
            }

            if (vendedorModel.isPessoaJuridica()) {
                radioPj.setChecked(true);
            } else {
                radioPf.setChecked(true);
            }
        }
    }

    public boolean validarDados() {
        boolean valido = true;

        String nome = Objects.requireNonNull(editNomeCompleto.getText()).toString().trim();
        String cpf = Objects.requireNonNull(editCpf.getText()).toString().trim();
        String dataNascimento = Objects.requireNonNull(editDataNascimento.getText()).toString().trim();
        String telefone = Objects.requireNonNull(editTelefoneWhatsapp.getText()).toString().trim();

        if (ValidationUtils.isEmpty(nome)) {
            editNomeCompleto.setError("Campo obrigatório");
            valido = false;
        }
        if (ValidationUtils.isEmpty(cpf)) {
            editCpf.setError("Campo obrigatório");
            valido = false;
        } else if (!ValidationUtils.isValidCPF(cpf)) {
            editCpf.setError("CPF inválido");
            valido = false;
        }
        if (ValidationUtils.isEmpty(dataNascimento)) {
            editDataNascimento.setError("Campo obrigatório");
            valido = false;
        } // TODO: Adicionar validação de data real
        if (ValidationUtils.isEmpty(telefone)) {
            editTelefoneWhatsapp.setError("Campo obrigatório");
            valido = false;
        }

        return valido;
    }

    public void coletarDados() {
        if (vendedorModel != null) {
            vendedorModel.setNomeCompleto(Objects.requireNonNull(editNomeCompleto.getText()).toString().trim());
            vendedorModel.setCpf(Objects.requireNonNull(editCpf.getText()).toString().trim());
            vendedorModel.setDataNascimento(Objects.requireNonNull(editDataNascimento.getText()).toString().trim());
            vendedorModel.setTelefoneWhatsapp(Objects.requireNonNull(editTelefoneWhatsapp.getText()).toString().trim());
            vendedorModel.setSexo(spinnerSexo.getSelectedItem().toString());
            vendedorModel.setPessoaJuridica(radioPj.isChecked());
        }
    }

    private void configuracao_navegationbar_statusbar() {
        if (Build.VERSION.SDK_INT >= 19 && Build.VERSION.SDK_INT < 21) {
            setWindowsFlag(getActivity(), WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, true);
        }
        if (Build.VERSION.SDK_INT >= 19) {
            getActivity().getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
        if (Build.VERSION.SDK_INT >= 21) { // Changed from < 2 to >= 21 for correct API level check
            setWindowsFlag(getActivity(), WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, false);
            getActivity().getWindow().setStatusBarColor(Color.TRANSPARENT);
        }
        getActivity().getWindow().setStatusBarColor(ContextCompat.getColor(getContext(), R.color.azul));
        getActivity().getWindow().setNavigationBarColor(ContextCompat.getColor(getContext(), R.color.cinza_nav_bar));
    }
    private static void setWindowsFlag(Activity activity, final int Bits, Boolean on) {
        Window win = activity.getWindow();
        WindowManager.LayoutParams winParms = win.getAttributes();
        if(on){
            winParms.flags |= Bits;
        }else{
            winParms.flags &= ~Bits;
        }
        win.setAttributes(winParms);
    }
}