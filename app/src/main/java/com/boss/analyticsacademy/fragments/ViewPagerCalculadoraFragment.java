package com.boss.analyticsacademy.fragments;

import static com.boss.analyticsacademy.model.CalculatorViewModel.NotationMode.FIX;
import static com.boss.analyticsacademy.model.CalculatorViewModel.NotationMode.SCI;

import android.os.Bundle;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.CalculatorViewModel;
import com.boss.analyticsacademy.model.HistoryItem;
import com.boss.analyticsacademy.utils.HistoryBottomSheet;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import android.graphics.Color;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;

import org.mariuszgromada.math.mxparser.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

public class ViewPagerCalculadoraFragment extends Fragment
        implements View.OnClickListener {
    private EditText txtDisplayInput;
    private TextView txtDisplayResultados, txtDisplayX10, txtDisplayBase10;
    private TextView textView123, textView124; // Indicadores de modo
    private ConstraintLayout constrainLayoutDisplay, constrainLayoutMode;
    private TextView txtModOp1, txtModOp2, txtModOp3; // Opções do menu

    // Estados e Modos
    private enum AngleMode { RAD, DEG }
    private enum MenuState { NONE, ANGLE, NOTATION }

    private ViewPagerCalculadoraFragment.AngleMode currentAngleMode = ViewPagerCalculadoraFragment.AngleMode.DEG;
    private CalculatorViewModel.NotationMode currentNotationMode = CalculatorViewModel.NotationMode.NORM;
    private ViewPagerCalculadoraFragment.MenuState currentMenuState = ViewPagerCalculadoraFragment.MenuState.NONE;

    private String lastResult = "";
    private boolean isCalculated = false; // Controla se o último clique foi no btnEquals
    private View view;
    private CalculatorViewModel viewModel;


    public ViewPagerCalculadoraFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        viewModel = new ViewModelProvider(this)
                .get(CalculatorViewModel.class);
    }

    @Override
    public void onResume() {
        super.onResume();
        configuracao_navegationbar_statusbar();
    }

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        view = inflater.inflate(
                R.layout.fragment_view_pager_calculadora,
                container,
                false
        );

        bindViews(view);
        setupDisplay();
        updateModeIndicators(view);

        return view;
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel.getResult().observe(getViewLifecycleOwner(), result -> {
            if (result == null) return;

            if (result.isError()) {
                txtDisplayResultados.setText("Erro");
                txtDisplayX10.setVisibility(View.GONE);
                txtDisplayBase10.setVisibility(View.GONE);
                return;
            }

            txtDisplayResultados.setText(result.getDisplay());

            if (result.getExponent() != null) {
                txtDisplayX10.setVisibility(View.VISIBLE);
                txtDisplayBase10.setVisibility(View.VISIBLE);
                txtDisplayBase10.setText(result.getExponent());
            } else {
                txtDisplayX10.setVisibility(View.GONE);
                txtDisplayBase10.setVisibility(View.GONE);
            }
        });
    }
    private void bindViews(View view) {
        // Displays
        txtDisplayInput = view.findViewById(R.id.txtDisplayInput);
        txtDisplayResultados = view.findViewById(R.id.txtDisplayResultados);
        txtDisplayX10 = view.findViewById(R.id.txtDisplayX10);
        txtDisplayBase10 = view.findViewById(R.id.txtDisplayBase10);
        textView123 = view.findViewById(R.id.textView123);
        textView124 = view.findViewById(R.id.textView124);

        // Layouts de Alternância
        constrainLayoutDisplay = view.findViewById(R.id.constrainLayoutDisplay);
        constrainLayoutMode = view.findViewById(R.id.constrainLayoutMode);
        txtModOp1 = view.findViewById(R.id.txtModOp1);
        txtModOp2 = view.findViewById(R.id.txtModOp2);
        txtModOp3 = view.findViewById(R.id.txtModOp3);

        // Mapeamento de todos os botões para o Listener
        int[] buttonIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
                R.id.btnAdd, R.id.btnSubtract, R.id.btnMultiply, R.id.btnDivide,
                R.id.btnEquals, R.id.btn_clear, R.id.btnHistory, R.id.btnDel,
                R.id.btnSin, R.id.btnCos, R.id.btnTan, R.id.btnLog, R.id.btnLn,
                R.id.btnSqrt, R.id.btnPow, R.id.btnPi, R.id.btnEuler,
                R.id.btnPoint, R.id.btnExp, R.id.btnAns,
                R.id.btnOpenKey, R.id.btnCloseKey,
                R.id.ImgBtnEsquerda, R.id.ImgBtnDireita,
                R.id.btn_angle_mode, R.id.btn_anotation_mode,
                R.id.btn_e_pow_x, R.id.btnNthRoot, R.id.btnPow2, R.id.btnTenPowX
        };

        for (int id : buttonIds) {
            View v = view.findViewById(id);
            if (v != null) v.setOnClickListener(this::onClick);
        }
    }
    private void setupDisplay() {
        txtDisplayInput.setInputType(InputType.TYPE_CLASS_TEXT);
        txtDisplayInput.setShowSoftInputOnFocus(false);

        txtDisplayInput.setTextIsSelectable(true);
        txtDisplayInput.setCursorVisible(true);
        txtDisplayInput.setFocusable(true);
        txtDisplayInput.setFocusableInTouchMode(true);

        txtDisplayInput.setTextColor(Color.WHITE);
        txtDisplayInput.setTextCursorDrawable(null);

        txtDisplayInput.requestFocus();
        txtDisplayInput.setSelection(txtDisplayInput.getText().length());
    }
    private boolean awaitingPrecisionSelection = false;

    @Override
    public void onClick(View v) {

        int id = v.getId();

        if (awaitingPrecisionSelection) {

            int digit = -1;

            if (id == R.id.btn1) digit = 1;
            else if (id == R.id.btn2) digit = 2;
            else if (id == R.id.btn3) digit = 3;
            else if (id == R.id.btn4) digit = 4;
            else if (id == R.id.btn5) digit = 5;
            else if (id == R.id.btn6) digit = 6;
            else if (id == R.id.btn7) digit = 7;
            else if (id == R.id.btn8) digit = 8;
            else if (id == R.id.btn9) digit = 9;

            if (digit != -1) {
                if (currentNotationMode == FIX) {
                    viewModel.setFixedDecimals(digit);
                }

                if (currentNotationMode == SCI) {
                    viewModel.setScientificDecimals(digit);
                }

                awaitingPrecisionSelection = false;
                closeMenu();
                return;
            }
        }


        // 1. LÓGICA DE SELEÇÃO NOS MENUS (Se um menu estiver aberto)
        if (currentMenuState != MenuState.NONE) {

            // --- MENU DE ÂNGULO ---
            if (currentMenuState == MenuState.ANGLE) {
                if (id == R.id.btn1) {
                    currentAngleMode = AngleMode.RAD;
                    closeMenu();
                    return;
                }
                if (id == R.id.btn2) {
                    currentAngleMode = AngleMode.DEG;
                    closeMenu();
                    return;
                }
            }

            // --- MENU DE NOTAÇÃO ---
            if (currentMenuState == MenuState.NOTATION) {

                if (id == R.id.btn1) { // FIX
                    currentNotationMode = FIX;
                    awaitingPrecisionSelection = true;

                    txtModOp1.setText("Fixa Casas Dec");
                    txtModOp2.setText("Escolha");
                    txtModOp3.setText("1 ~ 9");

                    return;
                }

                if (id == R.id.btn2) { // SCI
                    currentNotationMode = SCI;
                    awaitingPrecisionSelection = true;

                    txtModOp1.setText("SCi");
                    txtModOp2.setText("Escolha");
                    txtModOp3.setText("1 ~ 9");
                    return;
                }

                if (id == R.id.btn3) { // NORM
                    currentNotationMode = CalculatorViewModel.NotationMode.NORM;
                    closeMenu();
                    return;
                }
            }

        }


        // 2. ABERTURA DE MENUS
        if (id == R.id.btn_angle_mode) { openAngleMenu(); return; }
        if (id == R.id.btn_anotation_mode) { openNotationMenu(); return; }

        // 3. LÓGICA UNIFICADA PÓS-CÁLCULO (DRY - Don't Repeat Yourself)
        // Se o último botão foi '=', decidimos se continuamos com 'Ans' ou limpamos o visor
        if (isCalculated && id != R.id.btnEquals && id != R.id.ImgBtnEsquerda &&
                id != R.id.ImgBtnDireita && id != R.id.btnDel && id != R.id.btnAc) {

            if (id == R.id.btnAdd || id == R.id.btnSubtract || id == R.id.btnMultiply ||
                    id == R.id.btnDivide || id == R.id.btnPow || id == R.id.btnPow2 || id == R.id.btn_e_pow_x || id == R.id.btnNthRoot) {
                // Se clicou em operador, assume que quer continuar usando o resultado anterior
                txtDisplayInput.setText(viewModel.getLastAnswer());
                txtDisplayInput.setSelection(txtDisplayInput.getText().length());
            } else {
                // Se clicou em número ou função (sin, log, etc), assume um novo cálculo
                txtDisplayInput.setText("");
            }
            isCalculated = false; // Reseta o estado para permitir a inserção normal abaixo
        }


/*
)))     4. ENTRADA DE DADOS E OPERAÇÕES
(((                                                                                 )))
)))     ÁREA RESERVADA PARA DETERMINADAS AÇÕES DESPROVIDAS DE INTELIGÊNCIA NATURAL  (((
(((                     RESPONSÁVEL PELO MEU FUTURO PATRIMÔNIO                      )))
)))
*/
        if (id == R.id.btn0) insertText("0");
        else if (id == R.id.btn1) insertText("1");
        else if (id == R.id.btn2) insertText("2");
        else if (id == R.id.btn3) insertText("3");
        else if (id == R.id.btn4) insertText("4");
        else if (id == R.id.btn5) insertText("5");
        else if (id == R.id.btn6) insertText("6");
        else if (id == R.id.btn7) insertText("7");
        else if (id == R.id.btn8) insertText("8");
        else if (id == R.id.btn9) insertText("9");
        else if (id == R.id.btnPoint) insertText(".");

        else if (id == R.id.btnAdd) insertText("+");
        else if (id == R.id.btnSubtract) insertText("-");
        else if (id == R.id.btnMultiply) insertText("×");
        else if (id == R.id.btnDivide) insertText("÷");

            // Funções Científicas (Sintaxe mXparser)
        else if (id == R.id.btnSin) insertText("sin(");
        else if (id == R.id.btnCos) insertText("cos(");
        else if (id == R.id.btnTan) insertText("tan(");

        else if (id == R.id.btnLog) insertText("log(");
        else if (id == R.id.btnLn) insertText("ln(");

        else if (id == R.id.btnSqrt) insertText("√(");
        else if (id == R.id.btnPow) insertText("^");
        else if (id == R.id.btnPow2) insertText("²");

        else if (id == R.id.btn_e_pow_x) insertText("e^(");
        else if (id == R.id.btnTenPowX) insertText("10^");
        else if (id == R.id.btnNthRoot) insertText("ˣ√(");



        else if (id == R.id.btnExp) insertText("E");

        else if (id == R.id.btnPi) insertText("π");
        else if (id == R.id.btnEuler) insertText("e");

        else if (id == R.id.btnOpenKey) insertText("(");
        else if (id == R.id.btnCloseKey) insertText(")");

        else if (id == R.id.btnAns) insertText("Ans");


            // 5. CONTROLE E NAVEGAÇÃO
        else if (id == R.id.btnHistory) openHistory();
        else if (id == R.id.btn_clear) clearEntry();
        else if (id == R.id.btnDel) deleteLast();
        else if (id == R.id.ImgBtnEsquerda) moveCursor(-1);
        else if (id == R.id.ImgBtnDireita) moveCursor(1);
        else if (id == R.id.btnEquals)  equalsFunction();

        txtDisplayInput.requestFocus();
    }
    // --- MÉTODOS DE MENU ---
    private void openAngleMenu() {
        currentMenuState = ViewPagerCalculadoraFragment.MenuState.ANGLE;
        constrainLayoutDisplay.setVisibility(View.GONE);
        constrainLayoutMode.setVisibility(View.VISIBLE);
        txtModOp1.setText("1: RAD"); txtModOp2.setText("2: DEG"); txtModOp3.setText("");
    }
    private void openNotationMenu() {
        currentMenuState = ViewPagerCalculadoraFragment.MenuState.NOTATION;
        constrainLayoutDisplay.setVisibility(View.GONE);
        constrainLayoutMode.setVisibility(View.VISIBLE);
        txtModOp1.setText("1: FIX"); txtModOp2.setText("2: SCI"); txtModOp3.setText("3: NORM");
    }
    private void closeMenu() {
        currentMenuState = MenuState.NONE;
        constrainLayoutMode.setVisibility(View.GONE);
        constrainLayoutDisplay.setVisibility(View.VISIBLE);

        viewModel.setAngleMode(currentAngleMode == AngleMode.RAD);
        viewModel.setNotationMode(
                CalculatorViewModel.NotationMode.valueOf(currentNotationMode.name())
        );

        updateModeIndicators(view);
    }
    // --- MÉTODOS DE EDIÇÃO ---
    private void insertText(String text) {
        int cursorPosition = txtDisplayInput.getSelectionStart();
        String currentText = txtDisplayInput.getText().toString();
        String newText = currentText.substring(0, cursorPosition) + text + currentText.substring(cursorPosition);
        txtDisplayInput.setText(newText);
        txtDisplayInput.setSelection(cursorPosition + text.length());
    }
    private void deleteLast() {
        int cursorPosition = txtDisplayInput.getSelectionStart();
        if (cursorPosition > 0) {
            String currentText = txtDisplayInput.getText().toString();
            String newText = currentText.substring(0, cursorPosition - 1) + currentText.substring(cursorPosition);
            txtDisplayInput.setText(newText);
            txtDisplayInput.setSelection(cursorPosition - 1);
        }
    }
    private void moveCursor(int direction) {
        int cursorPosition = txtDisplayInput.getSelectionStart();
        int newPosition = cursorPosition + direction;
        if (newPosition >= 0 && newPosition <= txtDisplayInput.getText().length()) {
            txtDisplayInput.setSelection(newPosition);
        }
    }
    private void openHistory() {
        HistoryBottomSheet.newInstance(
                viewModel.getHistory(),
                expr -> {
                    txtDisplayInput.setText(expr);
                    txtDisplayInput.setSelection(expr.length());

                    viewModel.setExpression(expr);
                    viewModel.calculateFromHistory();
                    isCalculated = true;

                }
        ).show(getParentFragmentManager(), "HISTORY");
    }
    private void clearEntry() {
        txtDisplayInput.setText("");
        txtDisplayResultados.setText("");
        txtDisplayX10.setVisibility(View.GONE);
        txtDisplayBase10.setVisibility(View.GONE); }
    private void updateModeIndicators(View view) {
        if (textView123 != null) textView123.setText(currentNotationMode.name());
        if (textView124 != null) textView124.setText(currentAngleMode.name());
        //Button btnAngle = findViewById(R.id.btn_angle_mode);


        Button btnNotation = view.findViewById(R.id.btn_anotation_mode);

        //if (btnAngle != null) btnAngle.setText(currentAngleMode.name());
        if (btnNotation != null) btnNotation.setText(currentNotationMode.name());
    }
    private void equalsFunction (){
        viewModel.setExpression(txtDisplayInput.getText().toString());
        viewModel.calculateFromEquals();
        isCalculated = true;
    }
    private void configuracao_navegationbar_statusbar() {
        //getActivity().getWindow().setNavigationBarColor(ContextCompat.getColor(getContext(), com.google.android.material.R.color.material_dynamic_primary10));
        getActivity().getWindow().setStatusBarColor(
                ContextCompat.getColor(getContext(), R.color.azul_escuro)
        );
    }

}


