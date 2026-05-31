package com.boss.analyticsacademy.activitys;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;

import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.boss.analyticsacademy.FreteApi;
import com.boss.analyticsacademy.adapter.AdapterEnderecos;
import com.boss.analyticsacademy.model.EnderecoModel;
import com.boss.analyticsacademy.model.FreteRequestModel;
import com.boss.analyticsacademy.model.FreteResponseModel;
import com.boss.analyticsacademy.model.UsuarioModel;
import com.boss.analyticsacademy.utils.RetrofitClient;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.AdapterCarrinhoProduto;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.AnuncioMeuCarrinhoModel;
import com.github.kittinunf.fuel.Fuel;
import com.github.kittinunf.fuel.core.FuelError;
import com.github.kittinunf.fuel.core.Handler;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import dmax.dialog.SpotsDialog;
import kotlin.Pair;
import com.stripe.android.PaymentConfiguration;
import com.stripe.android.paymentsheet.*;
import org.json.JSONException;
import org.json.JSONObject;




import retrofit2.Call;


import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;

public class MeuCarrinhoActivity extends AppCompatActivity {

    private ImageView imgPaymentMethod;
    private ConstraintLayout btnAdress, btnPaymentMethod, btnNovoEndereco;
    private RecyclerView recyclerView, recyclerViewOpcaoEnvio, recyclerVIewEnderecos;
    private EditText nome, telefone, cep, estado_cidade, bairro, rua, numero, complemento;
    private TextView textTotal, txtTotalOrdem, txtDelivery, txtPaymentMethod, txtInformAdress, txtEndereco, btnEnvio, btnRetirada, txtDescFormaEnvio, txtNunhumProduto;
    private Switch switchSalvar;
    private Button btnEfetuarCompra, btnCancelar, btnSalvar, btnCancelarLocal, btnConfirmarLocal;
    private Toolbar toolbar;
    private List<AnuncioMeuCarrinhoModel> anuncios_no_carrinho;
    private List<EnderecoModel> listaEnderecos;
    private AdapterCarrinhoProduto adapter;
    private AdapterEnderecos adapterEndereco;
    private DatabaseReference meuCarrinhoUsuarioRef, usuarioRef, enderecosUsuarioRef;
    private PaymentSheet paymentSheet;
    private String paymentIntentClientSecret, ufJson, cidadeJson, bairroJson, ruaJson;
    private PaymentSheet.CustomerConfiguration customerConfig;
    private long totalOrdemCentavos = 0;
    private long deliveryCentavos = 0;
    private BottomSheetDialog bottomSheetDialogAdress;
    private enum PaymentMethod {PIX, CARTAO, BOLETO}
    private EnderecoModel enderecoPadraoCache;
    private PaymentMethod paymentMethodSelecionado = PaymentMethod.PIX; // padrão
    private String enderecoPadraoId;
    private String cepUsuario;
    private enum FormaEnvio { ENTREGA, RETIRADA }
    private FormaEnvio formaEnvioSelecionada = null;
    private static final long TAXA_RETIRADA_IFRJ = 1599;
    private static final long SEM_FRETE = 0;
    private boolean freteCalculado = false;
    private boolean editar_endereço = false;
    private View mainLayout;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store_carrinho);

        inicializacao();
        configuracao_navegationbar_statusbar();

        listaEnderecos = new ArrayList<>();

        deliveryCentavos = SEM_FRETE;
        formaEnvioSelecionada = null;

        configurandoBotoes();

        configurarReferenciasFirebase();
        configurarRecyclerView();

        recuperarEnderecosFirebase();
        carregarEnderecoPadrao();


        preparandoDialogAdress();
        //preparandoDialogPayment();

        paymentSheet = new PaymentSheet.Builder(this::onPaymentSheetResult).build(this);

        atualizarTotal();

        // Correção para o erro de compilação: usando androidx.core.graphics.Insets corretamente
        ViewCompat.setOnApplyWindowInsetsListener(mainLayout, (v, insets) -> {
            Insets systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            // Ajusta o padding da Toolbar para não ficar sob a StatusBar
            toolbar.setPadding(
                    toolbar.getPaddingLeft(),
                    systemBarsInsets.top,
                    toolbar.getPaddingRight(),
                    toolbar.getPaddingBottom()
            );

            // Ajusta o padding do RecyclerView para não ficar sob a NavigationBar
            mainLayout.setPadding(
                    mainLayout.getPaddingLeft(),
                    mainLayout.getPaddingTop(),
                    mainLayout.getPaddingRight(),
                    systemBarsInsets.bottom
            );

            return insets;
        });
    }

    private void atualizarEstadoBotaoAdress() {

        boolean possuiEnderecos = listaEnderecos != null && !listaEnderecos.isEmpty();

        if (possuiEnderecos) {

            ajustarAparencia(1);

            btnAdress.setOnClickListener(v ->
                    mostrar_bottom_dialog_adress_choise()
            );

        } else {

            ajustarAparencia(0);

            btnAdress.setOnClickListener(v ->
                    mostrar_bottom_dialog_novo_endereco_choise()

            );
        }
    }

    private void ajustarAparencia(int i) {
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) btnAdress.getLayoutParams();
        if (i == 0){
            // sem endereço cadastrado
            btnAdress.setBackgroundResource(R.drawable.background_gray_border_warning);
            params.topMargin = 16;
            params.leftMargin = 16;
            params.rightMargin = 18;
        } else {
            // Com endereço cadastrado
            btnAdress.setBackgroundResource(R.drawable.background_gray);
            params.topMargin = 0;
            params.leftMargin = 0;
            params.rightMargin = 0;
        }
            btnAdress.setLayoutParams(params);
    }

    private void calcularFrete() {

        if (enderecoPadraoCache == null) return;

        double pesoTotal = calcularPesoTotal();
        if (pesoTotal <= 0) pesoTotal = 1;

        // Monta o objeto de requisição
        FreteRequestModel request = new FreteRequestModel(
                "23059317", // CEP origem (pode vir do Firebase depois)
                enderecoPadraoCache.getCep().replace("-", ""), // CEP destino
                pesoTotal,
                20,  // comprimento (cm)
                10,  // altura (cm)
                15,  // largura (cm)
                totalOrdemCentavos / 100.0, // valor do pedido
                "PAC" // serviço
        );

        FreteApi api = RetrofitClient.getInstance().create(FreteApi.class);

        api.calcularFrete(request).enqueue(new retrofit2.Callback<FreteResponseModel>() {
            @Override
            public void onResponse(Call<FreteResponseModel> call, retrofit2.Response<FreteResponseModel> response) {

                if (response.isSuccessful() && response.body() != null) {
                    deliveryCentavos = (long) (response.body().getValor() * 100);
                    freteCalculado = true;
                    atualizarTotal();
                } else {
                    freteCalculado = false;
                    txtDelivery.setText("Frete indisponível");
                }
            }

            @Override
            public void onFailure(Call<FreteResponseModel> call, Throwable t) {
                freteCalculado = false;
                txtDelivery.setText("Erro no frete");
            }
        });
    }

    private double calcularPesoTotal() {
        double peso = 0;
        for (AnuncioMeuCarrinhoModel item : anuncios_no_carrinho) {
            if (item.getCheckedCarrinho()) {
                Double itemPeso = item.getPeso();
                int quantidade = item.getTotalItem();

                // Se peso for null ou 0, considerar mínimo de 1 (kg ou g, dependendo da API)
                if (itemPeso == null || itemPeso == 0) {
                    itemPeso = 1.0; // peso mínimo
                }

                peso += itemPeso * quantidade;
            }
        }
        return peso;
    }

    private void marcarEnderecoPadraoNaLista() {
        if (enderecoPadraoId == null) return;

        for (EnderecoModel e : listaEnderecos) {
            e.setCheckedAdress(e.getEnderecoId().equals(enderecoPadraoId));
        }

        if (adapterEndereco != null) {
            adapterEndereco.notifyDataSetChanged();
        }
    }

    private void preparandoDialogAdress() {
        carregarEnderecoPadrao();
    }

    private void preparandoDialogPayment() {
        btnPaymentMethod.setOnClickListener(v -> {
            //mostrar_bottom_dialog_payment_method();
        });
    }
    private void carregarEnderecoPadrao() {
        UsuarioModel usuario = new UsuarioModel(ConfiguracaoFirebase.getIdUsuario());

        usuario.buscarEnderecoPadrao(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (!snapshot.exists()) return;

                EnderecoModel endereco = snapshot.getValue(EnderecoModel.class);
                if (endereco == null) return;



                enderecoPadraoId = snapshot.getKey();
                enderecoPadraoCache = endereco;

                if (listaEnderecos != null && adapterEndereco != null) {
                    marcarEnderecoPadraoNaLista();
                }

                txtInformAdress.setVisibility(GONE);
                txtEndereco.setText(
                        endereco.getRua() + "; " +
                                endereco.getNumero() + "..."
                );

                enderecoPadraoCache = endereco;
                atualizarEstadoBotaoAdress();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    // ================================
    // Stripe
    // ================================
    private void getDetailsPayment(long amountCentavos) {

        // Requisição Stripe
        String url = "https://us-central1-analyticsacademy-53039e0f.cloudfunctions.net/stripePayment";
        List<Pair<String, Object>> params = new ArrayList<>();

        params.add(new Pair<>("amount", amountCentavos));

        Fuel.INSTANCE.post(url, params)
                .responseString(new Handler<String>() {

                    @Override
                    public void success(String response) {
                        try {
                            JSONObject result = new JSONObject(response);

                            //Toast.makeText(this, result, Toast.LENGTH_SHORT).show();

                            paymentIntentClientSecret =
                                    result.getString("paymentIntent");

                            PaymentConfiguration.init(
                                    getApplicationContext(),
                                    result.getString("publishableKey")
                            );

                            runOnUiThread(() -> showStripePaymentSheet());

                        } catch (JSONException e) {
                            runOnUiThread(() ->
                                    Toast.makeText(
                                            MeuCarrinhoActivity.this,
                                            "Erro ao processar pagamento",
                                            Toast.LENGTH_SHORT
                                    ).show()
                            );
                        }
                    }

                    @Override
                    public void failure(@NonNull FuelError fuelError) {
                        runOnUiThread(() ->
                                Toast.makeText(
                                        MeuCarrinhoActivity.this,
                                        "Erro ao criar pagamento",
                                        Toast.LENGTH_SHORT
                                ).show()
                        );
                    }
                });
    }
    private void showStripePaymentSheet(){
        final PaymentSheet.Configuration configuration = new PaymentSheet.Configuration.Builder("Analytics Academy, Inc.")
                .customer(customerConfig)
                .allowsDelayedPaymentMethods(true)
                .build();
        paymentSheet.presentWithPaymentIntent(
                paymentIntentClientSecret,
                configuration
        );
    }
    void onPaymentSheetResult(final PaymentSheetResult paymentSheetResult) {
        if (paymentSheetResult instanceof PaymentSheetResult.Canceled) {
            Toast.makeText(getApplicationContext(), "Pagamento Cancelado", Toast.LENGTH_SHORT).show();
        } else if (paymentSheetResult instanceof PaymentSheetResult.Failed) {
            Toast.makeText(getApplicationContext(), ((PaymentSheetResult.Failed) paymentSheetResult).getError().toString(), Toast.LENGTH_SHORT).show();
        } else if (paymentSheetResult instanceof PaymentSheetResult.Completed) {
            // Display for example, an order confirmation screen
            Toast.makeText(getApplicationContext(), "Pagamento Concluído", Toast.LENGTH_SHORT).show();
        }
    }

    // ================================
    // Configura RecyclerView
    // ================================
    private void configurarRecyclerView() {
        anuncios_no_carrinho = new ArrayList<>();
        adapter = new AdapterCarrinhoProduto(
                anuncios_no_carrinho,
                new AdapterCarrinhoProduto.OnCartItemChangeListener() {

                    @Override
                    public void onItemRemoved(int position) {
                        atualizarTotal();
                    }

                    @Override
                    public void onChanged() {
                        atualizarTotal();
                    }
                });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);
        recyclerView.setAdapter(adapter);
        recuperarProdutosFirebase();
    }
    private void configurar_recycler_enderecos(View view) {

        RecyclerView recyclerViewEnderecos =
                view.findViewById(R.id.recyclerVIewSeusEnderecos);

        listaEnderecos = new ArrayList<>();

        adapterEndereco = new AdapterEnderecos(
                listaEnderecos,

                enderecoSelecionado -> {

                    enderecoPadraoCache = enderecoSelecionado;

                    if (formaEnvioSelecionada == FormaEnvio.ENTREGA) {
                        txtDelivery.setText("Calculando...");
                        calcularFrete();
                    }

                    if (bottomSheetDialogAdress != null) {
                        bottomSheetDialogAdress.dismiss();
                    }
                },

                enderecoEditar -> {
                    editar_endereço = true;
                    enderecoPadraoCache = enderecoEditar;
                    mostrar_bottom_dialog_novo_endereco_choise();
                }
        );

        recyclerViewEnderecos.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewEnderecos.setHasFixedSize(true);
        recyclerViewEnderecos.setAdapter(adapterEndereco);

        recuperarEnderecosFirebase();
    }
    private void recuperarProdutosFirebase() {

        final android.app.AlertDialog dialogProdutos = new SpotsDialog.Builder()
                .setContext(this)
                .setMessage("Recuperando itens do carrinho")
                .setCancelable(false)
                .build();

        dialogProdutos.show();

        meuCarrinhoUsuarioRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                anuncios_no_carrinho.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    AnuncioMeuCarrinhoModel item = ds.getValue(AnuncioMeuCarrinhoModel.class);

                    if (item != null) {
                        anuncios_no_carrinho.add(item);
                    }
                }

                if (anuncios_no_carrinho.isEmpty()) {
                    txtNunhumProduto.setVisibility(VISIBLE);
                } else {
                    txtNunhumProduto.setVisibility(GONE);
                }

                Collections.reverse(anuncios_no_carrinho);
                adapter.notifyDataSetChanged();
                atualizarTotal();

                // FECHA O DIALOG AQUI
                if (dialogProdutos.isShowing()) {
                    dialogProdutos.dismiss();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (dialogProdutos.isShowing()) {
                    dialogProdutos.dismiss();
                }
            }
        });
    }
    private void recuperarEnderecosFirebase() {

        final android.app.AlertDialog dialogEnderecos = new SpotsDialog.Builder()
                .setContext(this)
                .setMessage("Recuperando seus dados")
                .setCancelable(false)
                .build();

        dialogEnderecos.show();


        enderecosUsuarioRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                listaEnderecos.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    EnderecoModel endereco = ds.getValue(EnderecoModel.class);
                    if (endereco != null) {
                        endereco.setEnderecoId(ds.getKey());

                        if (enderecoPadraoId != null && enderecoPadraoId.equals(endereco.getEnderecoId())) {
                            endereco.setCheckedAdress(true);

                        } else {
                            endereco.setCheckedAdress(false);
                        }

                        listaEnderecos.add(endereco);
                    }
                }

                if (enderecoPadraoId != null) {
                    marcarEnderecoPadraoNaLista();
                }

                Collections.reverse(listaEnderecos);

                if (adapterEndereco != null) {
                    adapterEndereco.notifyDataSetChanged();
                }

                if (dialogEnderecos.isShowing()) {
                    dialogEnderecos.dismiss();
                }

                atualizarEstadoBotaoAdress();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (dialogEnderecos.isShowing()) {
                    dialogEnderecos.dismiss();
                }

                Toast.makeText(
                        MeuCarrinhoActivity.this,
                        "Erro ao carregar endereços",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    // ================================
    // Atualiza valores do carrinho
    // ================================
    private void atualizarTotal() {
        long totalCentavos = 0;
        double pesoTotalCarrinho = 0;

        // Calcula total e peso do carrinho
        for (AnuncioMeuCarrinhoModel item : anuncios_no_carrinho) {
            if (item.getCheckedCarrinho()) {
                totalCentavos += item.getValorCentavos() * item.getTotalItem();

                Double itemPeso = item.getPeso();
                if (itemPeso == null || itemPeso == 0) {
                    itemPeso = 1.0; // peso mínimo para cálculo de frete
                }
                pesoTotalCarrinho += itemPeso * item.getTotalItem();
            }
        }

        textTotal.setText(formatarMoeda(totalCentavos));

        // Se nenhuma forma de envio selecionada
        if (formaEnvioSelecionada == null) {
            txtDelivery.setText("Selecione a forma de entrega");
            txtTotalOrdem.setText(formatarMoeda(totalCentavos));
            btnEfetuarCompra.setEnabled(false);
            return;
        }

        // Salva peso total no objeto

        // Calcula total com delivery
        totalOrdemCentavos = totalCentavos + deliveryCentavos;
        txtTotalOrdem.setText(formatarMoeda(totalOrdemCentavos));

        // Atualiza exibição do delivery
        if (formaEnvioSelecionada != null && formaEnvioSelecionada == FormaEnvio.ENTREGA) {
            txtDelivery.setText(formatarMoeda(deliveryCentavos));
        } else { // ENTREGA
            if (deliveryCentavos == 0) {
                txtDelivery.setText(
                        pesoTotalCarrinho == 0
                                ? "Frete não calculado (peso do carrinho zerado)"
                                : "Frete grátis"
                );
            } else {
                txtDelivery.setText(formatarMoeda(deliveryCentavos));
            }
        }

        // Habilita botão de compra apenas se forma de envio selecionada
        btnEfetuarCompra.setEnabled(formaEnvioSelecionada != null && totalCentavos > 0);
    }


    private String formatarMoeda(long valorCentavos) {
        BigDecimal valor = BigDecimal
                .valueOf(valorCentavos)
                .divide(BigDecimal.valueOf(100));

        return NumberFormat
                .getCurrencyInstance(new Locale("pt", "BR"))
                .format(valor);
    }

//    private void mostrar_bottom_dialog_payment_method() {
//
//        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
//        View view = LayoutInflater.from(this)
//                .inflate(R.layout.fragment_bottom_sheet_dialog_payment_method, null);
//
//        // Radios
//        RadioButton radioPix = view.findViewById(R.id.radioPix);
//        RadioButton radioCartao = view.findViewById(R.id.radioCartao);
//        RadioButton radioBoleto = view.findViewById(R.id.radioBoleto);
//
//        bottomSheetDialog.setContentView(view);
//
//        // Layout pai (ConstraintLayout clicável)
//        View layoutPix = (View) radioPix.getParent();
//        View layoutCartao = (View) radioCartao.getParent();
//        View layoutBoleto = (View) radioBoleto.getParent();
//
//        // =========================
//        // RESTAURA SELEÇÃO ANTERIOR
//        // =========================
//        radioPix.setChecked(false);
//        radioCartao.setChecked(false);
//        radioBoleto.setChecked(false);
//
//        switch (paymentMethodSelecionado) {
//            case PIX:
//                radioPix.setChecked(true);
//                break;
//            case CARTAO:
//                radioCartao.setChecked(true);
//                break;
//            case BOLETO:
//                radioBoleto.setChecked(true);
//                break;
//        }
//
//        // Listener único
//        View.OnClickListener clickListener = v -> {
//
//            radioPix.setChecked(false);
//            radioCartao.setChecked(false);
//            radioBoleto.setChecked(false);
//
//            if (v == layoutPix || v == radioPix) {
//                radioPix.setChecked(true);
//                paymentMethodSelecionado = PaymentMethod.PIX;
//                imgPaymentMethod.setImageResource(R.drawable.icons8_pix_20);
//                txtPaymentMethod.setText("PIX");
//
//            } else if (v == layoutCartao || v == radioCartao) {
//                radioCartao.setChecked(true);
//                paymentMethodSelecionado = PaymentMethod.CARTAO;
//                imgPaymentMethod.setImageResource(R.drawable.credit_card);
//                txtPaymentMethod.setText("Cartão de crédito");
//
//            } else if (v == layoutBoleto || v == radioBoleto) {
//                radioBoleto.setChecked(true);
//                paymentMethodSelecionado = PaymentMethod.BOLETO;
//                imgPaymentMethod.setImageResource(R.drawable.icons8_boleto_24);
//                txtPaymentMethod.setText("Boleto");
//            }
//
//            bottomSheetDialog.dismiss();
//        };
//
//        // Clique no layout
//        layoutPix.setOnClickListener(clickListener);
//        layoutCartao.setOnClickListener(clickListener);
//        layoutBoleto.setOnClickListener(clickListener);
//
//        // Clique direto no radio
//        radioPix.setOnClickListener(clickListener);
//        radioCartao.setOnClickListener(clickListener);
//        radioBoleto.setOnClickListener(clickListener);
//
//        // === CONFIGURAÇÃO DE ALTURA ===
//        View bottomSheetInternal =
//                bottomSheetDialog.getDelegate()
//                        .findViewById(com.google.android.material.R.id.design_bottom_sheet);
//
//        if (bottomSheetInternal != null) {
//            BottomSheetBehavior<View> behavior =
//                    BottomSheetBehavior.from(bottomSheetInternal);
//
//            DisplayMetrics displayMetrics = new DisplayMetrics();
//            getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
//
//            int screenHeight = displayMetrics.heightPixels;
//
//            ViewGroup.LayoutParams layoutParams =
//                    bottomSheetInternal.getLayoutParams();
//            layoutParams.height = (int) (screenHeight * 0.35f);
//            bottomSheetInternal.setLayoutParams(layoutParams);
//
//            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
//        }
//
//        bottomSheetDialog.show();
//    }
    private void mostrar_bottom_dialog_adress_choise() {

        BottomSheetDialog bottomSheetDialogFrete = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this)
                .inflate(R.layout.fragment_bottom_sheet_dialog_adress_choise_first, null);

        bottomSheetDialogFrete.setContentView(view);

        configurar_recycler_enderecos(view);

        btnConfirmarLocal = view.findViewById(R.id.btnConfirmarLocal);
        btnCancelarLocal = view.findViewById(R.id.btnCancelarLocal);
        btnNovoEndereco = view.findViewById(R.id.constraintLayoutNovoEndereco);


        btnNovoEndereco.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mostrar_bottom_dialog_novo_endereco_choise();
                nome.setText("");
                telefone.setText("");
                cep.setText("");
                estado_cidade.setText("");
                bairro.setText("");
                rua.setText("");
                numero.setText("");
                complemento.setText("");
                switchSalvar.setText("");
            }
        });

        btnConfirmarLocal.setOnClickListener(v -> {
            if (enderecoPadraoCache == null) {
                Toast.makeText(this, "Selecione um endereço", Toast.LENGTH_SHORT).show();
                return;
            }

            txtEndereco.setText(
                    enderecoPadraoCache.getRua() + "; " +
                            enderecoPadraoCache.getNumero() + "..."

            );

            bottomSheetDialogFrete.dismiss();
            ajustarAparencia(1);
        });

        btnCancelarLocal.setOnClickListener(v -> bottomSheetDialogFrete.dismiss());

        // Agora sim o BottomSheet existe internamente
        View bottomSheetInternal = bottomSheetDialogFrete
                .findViewById(com.google.android.material.R.id.design_bottom_sheet);


        if (bottomSheetInternal != null) {
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheetInternal);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
        if (enderecoPadraoCache != null) {
            preencherCamposEndereco(enderecoPadraoCache);
        }
        bottomSheetDialogFrete.show();
    }
    private void mostrar_bottom_dialog_novo_endereco_choise() {

        bottomSheetDialogAdress = new BottomSheetDialog(MeuCarrinhoActivity.this);

        View view = LayoutInflater.from(this)
                .inflate(R.layout.fragment_bottom_sheet_dialog_adress_choise, null);

        bottomSheetDialogAdress.setContentView(view);

        //  Depois faz os findViewById
        nome = view.findViewById(R.id.txtNome);
        telefone = view.findViewById(R.id.txtTelefone);
        cep = view.findViewById(R.id.txtCEP);
        cep.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() == 9) { // #####-###
                    buscarCep(s.toString().replace("-", ""));
                }
            }
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });
        estado_cidade = view.findViewById(R.id.txtEstadoCidade);
        bairro = view.findViewById(R.id.txtBairro);
        rua = view.findViewById(R.id.txtNomeRua);
        numero = view.findViewById(R.id.txtNumero);
        complemento = view.findViewById(R.id.txtComplemento);
        switchSalvar = view.findViewById(R.id.switchSalvarEndereço);
        btnSalvar = view.findViewById(R.id.btnSalvarEndereco);
        btnCancelar = view.findViewById(R.id.btnCancelar);

        btnSalvar.setOnClickListener(v -> validarEndereco());

        btnCancelar.setOnClickListener(v -> bottomSheetDialogAdress.dismiss());

        View bottomSheetInternal = bottomSheetDialogAdress
                .findViewById(com.google.android.material.R.id.design_bottom_sheet);

        if (bottomSheetInternal != null) {
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheetInternal);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }



        if (editar_endereço == true) {
            if (enderecoPadraoCache != null) {
                preencherCamposEndereco(enderecoPadraoCache);
            }
        }

        bottomSheetDialogAdress.show();
    }
    private void validarEndereco() {

        if (nome.getText().toString().trim().isEmpty()) {
            nome.setError("Campo obrigatório");
            return;
        }

        if (telefone.getText().toString().trim().length() != 15) {
            telefone.setError("Telefone inválido");
            return;
        }

        if (cep.getText().toString().trim().isEmpty()) {
            cep.setError("Campo obrigatório");
            return;
        }

        if (estado_cidade.getText().toString().trim().isEmpty()) {
            estado_cidade.setError("Campo obrigatório");
            return;
        }

        if (bairro.getText().toString().trim().isEmpty()) {
            bairro.setError("Campo obrigatório");
            return;
        }

        if (rua.getText().toString().trim().isEmpty()) {
            rua.setError("Campo obrigatório");
            return;
        }

        if (numero.getText().toString().trim().isEmpty()) {
            numero.setError("Campo obrigatório");
            return;
        }

        UsuarioModel usuario = new UsuarioModel(ConfiguracaoFirebase.getIdUsuario());

        EnderecoModel endereco = new EnderecoModel(nome.getText().toString(), cep.getText().toString(), ufJson, cidadeJson, bairro.getText().toString(), rua.getText().toString(), numero.getText().toString(), complemento.getText().toString(), telefone.getText().toString());

        usuario.salvarEndereco(endereco, switchSalvar.isChecked());
        recuperarEnderecosFirebase();

        editar_endereço = false;;

        txtInformAdress.setText("Local e entrega");
        txtEndereco.setText(
                ruaJson + "; " +
                        numero.getText().toString() + "; " +
                        bairroJson
        );

        bottomSheetDialogAdress.dismiss();

        enderecoPadraoCache = endereco;
        atualizarEstadoBotaoAdress();
    }
    private void preencherCamposEndereco(EnderecoModel endereco) {

        enderecoPadraoCache = endereco;

        // Só preenche se o BottomSheet estiver aberto
        if (nome == null) return;

        nome.setText(endereco.getRemetente());
        telefone.setText(endereco.getTelefone());
        cep.setText(endereco.getCep());
        estado_cidade.setText(endereco.getEstado() + " - " + endereco.getCidade());
        bairro.setText(endereco.getBairro());
        rua.setText(endereco.getRua());
        numero.setText(endereco.getNumero());
        complemento.setText(endereco.getComplemento());
    }
    private void buscarCep(String cepDigitado) {

        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url("https://viacep.com.br/ws/" + cepDigitado + "/json/")
                .build();

        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onResponse(@NonNull okhttp3.Call call, @NonNull okhttp3.Response response) throws IOException {
                if (!response.isSuccessful()) return;

                try {
                    JSONObject json = new JSONObject(response.body().string());

                    if (json.has("erro")) {
                        runOnUiThread(() -> cep.setError("CEP inválido"));
                        return;
                    }

                    ufJson = json.getString("uf");
                    cidadeJson = json.getString("localidade");
                    bairroJson = json.getString("bairro");
                    ruaJson = json.getString("logradouro");

                    runOnUiThread(() -> {
                        estado_cidade.setText(ufJson + " - " + cidadeJson);
                        bairro.setText(bairroJson);
                        rua.setText(ruaJson);
                    });


                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(@NonNull okhttp3.Call call, @NonNull IOException e) {
                runOnUiThread(() ->
                        cep.setError("Erro ao buscar CEP")
                );
            }

        });

    }
    private void configurarReferenciasFirebase() {
        meuCarrinhoUsuarioRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("meu_carrinho")
                .child(ConfiguracaoFirebase.getIdUsuario());

        usuarioRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("usuarios")
                .child(ConfiguracaoFirebase.getIdUsuario());

        enderecosUsuarioRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("usuarios")
                .child(ConfiguracaoFirebase.getIdUsuario())
                .child("enderecos");
    }
    private void configurandoBotoes() {
        // Pagamento
        btnEfetuarCompra.setOnClickListener(v -> {

            if (totalOrdemCentavos <= 0) {
                Toast.makeText(this,
                        "Inclua pelo menos um item ao carrinho",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (formaEnvioSelecionada == null) {
                Toast.makeText(this,
                        "Selecione a forma de entrega ou retirada",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            getDetailsPayment(totalOrdemCentavos);
        });

        // Botão opção de ENVIO
        btnEnvio.setOnClickListener(v -> {

            if (enderecoPadraoCache == null){
                mostrar_bottom_dialog_novo_endereco_choise();
                return;
            }

            formaEnvioSelecionada = FormaEnvio.ENTREGA;

            freteCalculado = false;
            deliveryCentavos = 0;

            btnEnvio.setBackgroundResource(R.drawable.background_gray_border_blue);
            btnRetirada.setBackgroundResource(R.drawable.background_gray_border);

            txtDescFormaEnvio.setText(
                    "Entrega no endereço informado, conforme disponibilidade de frete."
            );

            txtDelivery.setText("Calculando...");
            calcularFrete();
            atualizarTotal();
        });


        // Botão opção de RETIRADA
        btnRetirada.setOnClickListener(v -> {
            formaEnvioSelecionada = FormaEnvio.RETIRADA;

            btnRetirada.setBackgroundResource(R.drawable.background_gray_border_blue);
            btnEnvio.setBackgroundResource(R.drawable.background_gray_border);

            deliveryCentavos = TAXA_RETIRADA_IFRJ;

            txtDescFormaEnvio.setText(
                    "Retirada em ponto estratégico no IFRJ.\n" +
                    "A taxa cobre logística e organização da entrega."
            );

            atualizarTotal();
        });

    }

    private void configuracao_navegationbar_statusbar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.azul2));
            window.setNavigationBarColor(ContextCompat.getColor(this, R.color.cinza_nav_bar));
        }

        setSupportActionBar(toolbar);

        toolbar.setTitle("Meu carrinho");
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);


    }

    // ==============================
    // Configurando retorno para tela principal
    //===============================
    @Override
    public boolean onSupportNavigateUp() {
        finish(); // volta para a activity anterior
        return true;
    }


    // ================================
    // Inicialização dos componentes
    // ================================
    private void inicializacao() {
        recyclerView = findViewById(R.id.recyclerCarrinho);
        textTotal = findViewById(R.id.textTotal);
        txtTotalOrdem = findViewById(R.id.txtTotalOrdem);
        btnEfetuarCompra = findViewById(R.id.btnConfirmar);
        toolbar = findViewById(R.id.toolbar_meu_carrinho);
        txtDelivery = findViewById(R.id.txtDelivery);
        btnPaymentMethod = findViewById(R.id.btnPaymentMethod);
        btnAdress = findViewById(R.id.btnAdress);
        txtPaymentMethod = findViewById(R.id.txtPaymentMethod);
        imgPaymentMethod = findViewById(R.id.imgPaymentMethod);
        txtEndereco = findViewById(R.id.txtEndereco);
        txtInformAdress = findViewById(R.id.txtInformAdress);
        recyclerViewOpcaoEnvio = findViewById(R.id.recyclerViewOpcaoEnvio);
        btnEnvio = findViewById(R.id.btnEnvio);
        btnRetirada = findViewById(R.id.btnRetirada);
        txtDescFormaEnvio = findViewById(R.id.txtDescFormaEnvio);
        mainLayout = findViewById(R.id.main_chat);
        txtNunhumProduto = findViewById(R.id.txtNunhumProduto);
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();
    }
}
