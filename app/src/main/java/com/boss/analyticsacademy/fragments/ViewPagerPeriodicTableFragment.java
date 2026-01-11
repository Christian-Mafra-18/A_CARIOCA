package com.boss.analyticsacademy.fragments;

import static android.view.View.VISIBLE;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.AdapterRespostaCientisa;
import com.boss.analyticsacademy.model.ElementoModel;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class ViewPagerPeriodicTableFragment extends Fragment {
    private GridLayout gridLayout, gridLayoutDireita, gridLayoutSuperior;
    private Context context;
    private TextView txtDistribuicao, txtFechar, txtFechar2, textViewFalaCientista;
    private RecyclerView recyclerViewRespostasCientista;

    private List<String> falasCientista;
    private List<ElementoModel> listaElementoModels;
    private List<ElementoModel> listaFiltrada; // lista exibida
    private ImageView imageFritz;

    private String[] listGridSuperior = {"1\n1A", "2\n2A", "3\n3B", "4\n4B", "5\n5B", "6\n6B", "7\n7B", "8\n8B", "9\n8B", "10\n8B", "11\n1B", "12\n2B", "13\n3A", "14\n4A", "15\n5A", "16\n6A", "17\n7A", "18\n8A"};
    private ArrayList<ElementoModel> listaRespostasCientista = new ArrayList<>();
    private CardView cardAzul, cardviewRespostas;

    private EditText editTextPerguntaAoFritz;
    private AdapterRespostaCientisa adapterRespostaCientisa;

    public ViewPagerPeriodicTableFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_view_pager_periodic_table, container, false);
        inicializacao(view);

        context = requireContext(); // guarda o contexto para reutilizar

        prepararGridDireita(context);
        prepararGridSuperior(context);
        organizarElementos(context);
        escolherFalaDoCientista();
        prepararResultadosDeBusca(context);

        return view;
    }

    private void prepararResultadosDeBusca(Context context) {
        // Inicializa as listas
        listaFiltrada = new ArrayList<>();
        listaElementoModels = carregarElementosDoJson(); // sua lista original



        LinearLayoutManager layoutManager = new LinearLayoutManager(context, LinearLayoutManager.VERTICAL,false);
        recyclerViewRespostasCientista.setLayoutManager(layoutManager);
        recyclerViewRespostasCientista.setHasFixedSize(true);
        //Config Adapter
        listaRespostasCientista.clear();
        adapterRespostaCientisa = new AdapterRespostaCientisa(listaFiltrada, getContext(), this);
        recyclerViewRespostasCientista.setAdapter(adapterRespostaCientisa);


        editTextPerguntaAoFritz.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                cardviewRespostas.setVisibility(VISIBLE);
                txtFechar2.setVisibility(VISIBLE);
                filtrarLista(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

    }

    private void filtrarLista(String texto) {
        String termo = texto.trim().toLowerCase();
        listaFiltrada.clear();

        if (termo.isEmpty()) {
            // se quiser mostrar tudo quando vazio:
            listaFiltrada.addAll(listaElementoModels);
            adapterRespostaCientisa.notifyDataSetChanged();
            return;
        }

        for (ElementoModel e : listaElementoModels) {
            if (e.getNome().toLowerCase().contains(termo)
                    || e.getSimbolo().toLowerCase().contains(termo)) {
                listaFiltrada.add(e);
            }
        }

        adapterRespostaCientisa.notifyDataSetChanged();
    }

    private void mostrarFalaDoCientista() {
        if (textViewFalaCientista.getVisibility() == View.GONE) {
            textViewFalaCientista.setAlpha(0f);
            textViewFalaCientista.setVisibility(VISIBLE);
            txtFechar.setVisibility(VISIBLE);

            escolherFalaDoCientista(); // troca a fala
            textViewFalaCientista.animate().alpha(1f).setDuration(300).start();
        }
    }

    private void escolherFalaDoCientista() {
        // Função simples pra escolher uma fala aleatória para oa cientista
        falasCientista = carregarFalasDoTXT();
        Random random = new Random();
        textViewFalaCientista.setText(falasCientista.get(random.nextInt(falasCientista.size())));
    }

    private void organizarElementos(Context context) {
        // ORGANIZA OS ELEMENTOS
        listaElementoModels = carregarElementosDoJson();
        for (ElementoModel elementoModel : listaElementoModels) {
            if (!elementoModel.getSimbolo().isEmpty()) {
                adicionarElementoNoGrid(elementoModel);
            }
        }
    }

    private void prepararGridSuperior(Context context) {
        // LISTA OS NOMES DAS COLUNAS
        for (int i = 0; i < listGridSuperior.length; i++) {
            TextView familia_coluna = new TextView(context);

            // Divide o texto em duas partes: número (linha de cima) e grupo (linha de baixo)
            String[] partes = listGridSuperior[i].split("\n");
            String linhaCima = partes[0];
            String linhaBaixo = partes[1];

            // Formata a segunda linha em amarelo e negrito
            String textoHtml = "<font color='#C4C4C4'>" + linhaCima + "</font><br>" +
                    "<font color='#FFFC77'><b>" + linhaBaixo + "</b></font>";

            // Define o texto com HTML formatado
            familia_coluna.setText(Html.fromHtml(textoHtml));
            familia_coluna.setGravity(Gravity.CENTER);
            familia_coluna.setTextSize(12);
            familia_coluna.setLineSpacing(2f, 1f);

            // Define o fundo (drawable personalizado)
            familia_coluna.setBackground(ContextCompat.getDrawable(context, R.drawable.preto_transparente));

            // Define o posicionamento dentro do GridLayout
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.rowSpec = GridLayout.spec(0);       // Cabeçalho (linha 0)
            params.columnSpec = GridLayout.spec(i);    // Coluna variável
            params.width = 80;
            params.height = 80;
            params.setMargins(4, 0, 4, 0);

            familia_coluna.setLayoutParams(params);
            gridLayoutSuperior.addView(familia_coluna);
        }
    }

    private void prepararGridDireita(Context context) {
        for (int i = 1; i <= 9; i++){
            TextView number_of_line = new TextView(context);
            //familia_coluna.setVisibility(View.INVISIBLE);
            number_of_line.setText(String.valueOf(i));

            // Formata a segunda linha em amarelo e negrito
            String textoHtml = "<font color='#FFFC77'><b>" + i + "</b></font>";//"<font color='#C4C4C4'>" + i + "</font><br>";

            // Define o texto com HTML formatado
            number_of_line.setText(Html.fromHtml(textoHtml));
            number_of_line.setTextSize(12);

            number_of_line.setTextColor(Color.parseColor("#FFFFFF")); // branco

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.rowSpec = GridLayout.spec(i - 1);
            params.columnSpec = GridLayout.spec(0);
            params.width = 30;
            params.height = 95;
            //Define o espaços
            if (i == 1 || i == 7) {
                params.setMargins(0, 4, 0, 20);
            } else {
                params.setMargins(0, 4, 0, 4);
            }
            // Centraliza o TextView dentro da célula do GridLayout
            params.setGravity(Gravity.CENTER); // <--- ESSENCIAL

            number_of_line.setLayoutParams(params);
            gridLayoutDireita.addView(number_of_line);
        }
    }

    private void inicializacao(View view) {
        textViewFalaCientista = view.findViewById(R.id.textViewFalaCientista);
        cardAzul = view.findViewById(R.id.cardAzul);

        imageFritz = view.findViewById(R.id.imageFritz);
        imageFritz.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mostrarFalaDoCientista();
            }
        });

        txtFechar = view.findViewById(R.id.txtFechar);
        txtFechar.setOnClickListener(v -> {
            txtFechar.setVisibility(View.GONE);
            textViewFalaCientista.animate()
                    .alpha(0f)
                    .setDuration(300)
                    .withEndAction(() -> {
                        textViewFalaCientista.setVisibility(View.GONE);
                    })
                    .start();
        });

        txtFechar2 = view.findViewById(R.id.txtFechar2);
        cardviewRespostas = view.findViewById(R.id.cardviewRespostas);
        txtFechar2.setOnClickListener(v -> {
            cardviewRespostas.animate()
                    .alpha(0f)
                    .setDuration(300)
                    .withEndAction(() -> {
                        txtFechar2.setVisibility(View.GONE);
                        cardviewRespostas.setVisibility(View.GONE);
                    })
                    .start();
        });

        gridLayout = view.findViewById(R.id.gridTabela); // seu layout precisa ter esse ID
        gridLayoutSuperior = view.findViewById(R.id.gridTabelaSuperior); // seu layout precisa ter esse ID
        gridLayoutDireita = view.findViewById(R.id.gridTabelaDireita); // seu layout precisa ter esse ID
        recyclerViewRespostasCientista = view.findViewById(R.id.recyclerViewRespostasCientista);
        editTextPerguntaAoFritz = view.findViewById(R.id.editTextPerguntaAoFritz);
    }

    private List<ElementoModel> carregarElementosDoJson() {
        List<ElementoModel> elementoModels = new ArrayList<>();
        try {
            InputStream is = context.getAssets().open("elementos.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, "UTF-8");

            JSONArray jsonArray = new JSONArray(json);

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                ElementoModel elementoModel = new ElementoModel(
                        obj.getString("simbolo"),
                        obj.getString("nome"),
                        obj.getInt("numeroAtomico"),
                        obj.getDouble("massaAtomica"),
                        obj.getInt("grupo"),
                        obj.getInt("periodo"),
                        obj.getInt("linha"),
                        obj.getInt("coluna"),
                        obj.getString("grupoDeElementos"),
                        obj.getString("imagem"),
                        obj.getString("distribuicaoEletronica"),
                        obj.getBoolean("radioatividade")
                );
                elementoModels.add(elementoModel);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return elementoModels;
    }
    private List<String> carregarFalasDoTXT() {
        List<String> falas = new ArrayList<>();

        try {
            // Abre o arquivo "falas_cientista.txt" na pasta assets
            InputStream is = context.getAssets().open("falas_cientista.txt");
            BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"));

            String linha;
            while ((linha = reader.readLine()) != null) {
                // Ignora linhas em branco
                if (!linha.trim().isEmpty()) {
                    falas.add(linha.trim());
                }
            }

            reader.close();
            is.close();

        } catch (IOException e) {
            e.printStackTrace();
        }

        return falas;
    }

    private void adicionarElementoNoGrid(ElementoModel elementoModel) {
        CardView cardView = new CardView(context);
        cardView.setCardBackgroundColor(Color.parseColor("#331133"));
        cardView.setRadius(6);
        cardView.setCardElevation(6);

        RelativeLayout relativeLayout = new RelativeLayout(context);

        switch (elementoModel.getGrupo_de_elementos()) {
            case "Metais alcalinos":
                relativeLayout.setBackgroundResource(R.drawable.familia_metais_alcalinos);
                break;
            case "Metais alcalino-terrosos":
                relativeLayout.setBackgroundResource(R.drawable.familia_metais_alcalinos_terrosos);
                break;
            case "Metais de transição":
                relativeLayout.setBackgroundResource(R.drawable.familia_metais_de_transicao);
                break;
            case "Metais pós-transição":
                relativeLayout.setBackgroundResource(R.drawable.familia_metais_pos_transicao);
                break;
            case "Semimetais":
                relativeLayout.setBackgroundResource(R.drawable.familia_semimetais);
                break;
            case "Ametais reativos":
                relativeLayout.setBackgroundResource(R.drawable.familia_ametais_reativos);
                break;
            case "Gases nobres":
                relativeLayout.setBackgroundResource(R.drawable.familia_gases_nobres);
                break;
            case "Lantanídeos":
                relativeLayout.setBackgroundResource(R.drawable.familia_lantanideos);
                break;
            case "Actinídeos":
                relativeLayout.setBackgroundResource(R.drawable.familia_actinideos);
                break;
            case "Propriedades desconhecidas":
                relativeLayout.setBackgroundResource(R.drawable.familia_propriedades_desconhecidas);
                break;
        }

        TextView numeroAtomico = new TextView(context);
        numeroAtomico.setId(View.generateViewId());
        numeroAtomico.setText(String.valueOf(elementoModel.getNumeroAtomico()));
        numeroAtomico.setTextSize(8);
        numeroAtomico.setTextColor(ContextCompat.getColor(context, R.color.numeroAtomico));
        RelativeLayout.LayoutParams paramsNumero = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        paramsNumero.addRule(RelativeLayout.ALIGN_PARENT_START);
        paramsNumero.setMargins(10, 4, 0, 0);
        numeroAtomico.setLayoutParams(paramsNumero);

        TextView simbolo = new TextView(context);
        simbolo.setId(View.generateViewId());
        simbolo.setText(elementoModel.getSimbolo());
        simbolo.setTextSize(16);
        simbolo.setTextColor(Color.WHITE);
        simbolo.setTypeface(Typeface.DEFAULT_BOLD);
        RelativeLayout.LayoutParams paramsSimbolo = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        paramsSimbolo.addRule(RelativeLayout.BELOW, numeroAtomico.getId());
        paramsSimbolo.addRule(RelativeLayout.CENTER_HORIZONTAL);
        simbolo.setLayoutParams(paramsSimbolo);

        TextView nome = new TextView(context);
        nome.setId(View.generateViewId());
        nome.setText(elementoModel.getNome());
        nome.setTextSize(7);
        nome.setTextColor(ContextCompat.getColor(context, R.color.numeroAtomico));
        RelativeLayout.LayoutParams paramsNome = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT,
                RelativeLayout.LayoutParams.WRAP_CONTENT
        );
        paramsNome.addRule(RelativeLayout.BELOW, simbolo.getId());
        paramsNome.setMargins(0,0,0,8);
        paramsNome.addRule(RelativeLayout.CENTER_HORIZONTAL);
        nome.setLayoutParams(paramsNome);

        ImageView imageRadioatividade = new ImageView(context);
        imageRadioatividade.setId(View.generateViewId());
        imageRadioatividade.setImageResource(R.drawable.icons8_radioativo_30);
        // Define tamanho fixo (em dp)
        int tamanhoDp = 8; // ajuste conforme o visual desejado
        float escala = context.getResources().getDisplayMetrics().density;
        int tamanhoPx = (int) (tamanhoDp * escala + 0.5f);

        RelativeLayout.LayoutParams paramsimageRadioatividade = new RelativeLayout.LayoutParams(
                tamanhoPx,
                tamanhoPx
        );

        // Alinha verticalmente ao símbolo
        paramsimageRadioatividade.addRule(RelativeLayout.ALIGN_TOP, numeroAtomico.getId());
        paramsimageRadioatividade.addRule(RelativeLayout.ALIGN_BOTTOM, numeroAtomico.getId());

        // Posiciona à direita do símbolo, mas antes da borda direita
        paramsimageRadioatividade.addRule(RelativeLayout.ALIGN_PARENT_END);
        paramsimageRadioatividade.setMargins(8, 0, 8, 0);
        imageRadioatividade.setLayoutParams(paramsimageRadioatividade);

        relativeLayout.addView(numeroAtomico);
        relativeLayout.addView(simbolo);
        relativeLayout.addView(nome);
        if (elementoModel.getRadioativo()){
            relativeLayout.addView(imageRadioatividade);
        }

        cardView.addView(relativeLayout);

        cardView.setOnClickListener(v -> mostrar_bottom_dialog(elementoModel));

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.rowSpec = GridLayout.spec(elementoModel.getLinha());
        params.columnSpec = GridLayout.spec(elementoModel.getColuna());
        params.width = 80;
        params.height = RelativeLayout.LayoutParams.WRAP_CONTENT;
        Toast.makeText(context, String.valueOf(RelativeLayout.LayoutParams.WRAP_CONTENT), Toast.LENGTH_SHORT);


        //Define o espaços
        if (elementoModel.getNumeroAtomico() > 57 && elementoModel.getNumeroAtomico() < 72) {
            params.setMargins(4, 20, 4, 4);
        } else if (elementoModel.getNumeroAtomico() == 1) {
            params.setMargins(4, 4, 4, 20);
        } else {
            params.setMargins(4, 4, 4, 4);
        }

        cardView.setLayoutParams(params);

        gridLayout.addView(cardView);
    }

    public void mostrar_bottom_dialog(ElementoModel elementoModel) {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(context);
        View view = LayoutInflater.from(context).inflate(R.layout.fragment_bottom_sheet_element_details, null);
        bottomSheetDialog.setContentView(view);

        View bottomSheetInternal = bottomSheetDialog.getDelegate().findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheetInternal != null) {
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheetInternal);

            DisplayMetrics displayMetrics = new DisplayMetrics();
            requireActivity().getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
            int screenHeight = displayMetrics.heightPixels;

            ViewGroup.LayoutParams layoutParams = bottomSheetInternal.getLayoutParams();
            layoutParams.height = (int) (screenHeight * 8.5 / 10.0);
            bottomSheetInternal.setLayoutParams(layoutParams);

            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }

        TextView txt1 = view.findViewById(R.id.textViewTitNom); // Este é o seu textViewTitNom
        TextView txt2 = view.findViewById(R.id.textView55);
        TextView txt3 = view.findViewById(R.id.textView58);
        TextView txt4 = view.findViewById(R.id.textView59);
        TextView txt6 = view.findViewById(R.id.textView61);
        TextView txt9 = view.findViewById(R.id.textView64);
        ImageView iamgeRadioatividade = view.findViewById(R.id.iamgeRadioatividade);
        TextView txtMassaAtomica = view.findViewById(R.id.txtMassaAtomica);
        ImageView img_element = view.findViewById(R.id.img_element);
        CardView cardViewElementoBottomDialog = view.findViewById(R.id.cardViewElementoBottomDialog);

        // Colore a barra e o box do elemento
        switch (elementoModel.getGrupo_de_elementos()) {
            case "Metais alcalinos":
                txt1.setBackgroundResource(R.drawable.familia_metais_alcalinos_transparente);
                cardViewElementoBottomDialog.setBackgroundResource(R.drawable.familia_metais_alcalinos_transparente);
                break;
            case "Metais alcalino-terrosos":
                txt1.setBackgroundResource(R.drawable.familia_metais_alcalinos_terrosos_transparente);
                cardViewElementoBottomDialog.setBackgroundResource(R.drawable.familia_metais_alcalinos_terrosos_transparente);
                break;
            case "Metais de transição":
                txt1.setBackgroundResource(R.drawable.familia_metais_de_transicao_transparente);
                cardViewElementoBottomDialog.setBackgroundResource(R.drawable.familia_metais_de_transicao_transparente);
                break;
            case "Metais pós-transição":
                txt1.setBackgroundResource(R.drawable.familia_metais_pos_transicao_transparente);
                cardViewElementoBottomDialog.setBackgroundResource(R.drawable.familia_metais_pos_transicao_transparente);
                break;
            case "Semimetais":
                txt1.setBackgroundResource(R.drawable.familia_semimetais_transparente);
                cardViewElementoBottomDialog.setBackgroundResource(R.drawable.familia_semimetais_transparente);
                break;
            case "Ametais reativos":
                txt1.setBackgroundResource(R.drawable.familia_ametais_reativos_transparente);
                cardViewElementoBottomDialog.setBackgroundResource(R.drawable.familia_ametais_reativos_transparente);
                break;
            case "Gases nobres":
                txt1.setBackgroundResource(R.drawable.familia_gases_nobres_transparente);
                cardViewElementoBottomDialog.setBackgroundResource(R.drawable.familia_gases_nobres_transparente);
                break;
            case "Lantanídeos":
                txt1.setBackgroundResource(R.drawable.familia_lantanideos_transparente);
                cardViewElementoBottomDialog.setBackgroundResource(R.drawable.familia_lantanideos_transparente);
                break;
            case "Actinídeos":
                txt1.setBackgroundResource(R.drawable.familia_actinideos_transparente);
                cardViewElementoBottomDialog.setBackgroundResource(R.drawable.familia_actinideos_transparente);
                break;
            case "Propriedades desconhecidas":
                txt1.setBackgroundResource(R.drawable.familia_propriedades_desconhecidas);
                cardViewElementoBottomDialog.setBackgroundResource(R.drawable.familia_propriedades_desconhecidas);
                break;
        }


        int resId = getResources().getIdentifier(elementoModel.getImagem(), "drawable", requireActivity().getPackageName());
        img_element.setImageResource(resId != 0 ? resId : R.drawable.imagem_padrao);

        final String textoOriginalTitNom = elementoModel.getGrupo_de_elementos();
        txt1.setText(textoOriginalTitNom); // Define o texto inicial do textViewTitNom

        txt2.setText(String.valueOf(elementoModel.getNumeroAtomico()));
        txt3.setText(elementoModel.getSimbolo());
        txt4.setText(elementoModel.getNome());
        txtMassaAtomica.setText(String.valueOf(elementoModel.getMassaAtomica()));
        txt6.setText(String.valueOf(elementoModel.getColuna()));
        txt9.setText(String.valueOf(elementoModel.getGrupo()));
        if (elementoModel.getRadioativo()){
            iamgeRadioatividade.setVisibility(VISIBLE);
        }

        txtDistribuicao = view.findViewById(R.id.txt_distribuicao_eletronica);

        List<String> subNiveis = Arrays.asList("1s", "2s", "2p", "3s", "3p", "4s", "3d", "4p", "5s", "4d", "5p", "6s", "4f", "5d", "6p", "7s", "5f", "6d", "7p");
        String distribuicaoNormal = elementoModel.getGetDistribuicaoEletronica();
        List<String> distribuicaoList = Arrays.asList(distribuicaoNormal.trim().split(" "));
        StringBuilder distribuicaoFormatada = new StringBuilder();
        for (int i = 0; i < distribuicaoList.size(); i++) {
            String subnivel = subNiveis.get(i);
            String eletrons = distribuicaoList.get(i);
            distribuicaoFormatada
                    .append(subnivel)
                    .append(sobrescrito(eletrons))
                    .append(" ");
        }
        txtDistribuicao.setText(distribuicaoFormatada.toString().trim());

        CardView imageViewOrbital = view.findViewById(R.id.cardViewOrbital);
        if (imageViewOrbital != null) {
            final float scale = view.getResources().getDisplayMetrics().density;
            final int originalHeightPx = (int) (70 * scale + 0.5f);
            final boolean[] isExpanded = {false};
            imageViewOrbital.setOnClickListener(v_click -> {
                final int startHeight = imageViewOrbital.getHeight();
                final int targetHeight;
                if (!isExpanded[0]) {
                    targetHeight = imageViewOrbital.getWidth();
                } else {
                    targetHeight = originalHeightPx;
                }
                ValueAnimator va = ValueAnimator.ofInt(startHeight, targetHeight);
                va.setDuration(300);
                va.addUpdateListener(animation -> {
                    imageViewOrbital.getLayoutParams().height = (Integer) animation.getAnimatedValue();
                    imageViewOrbital.requestLayout();
                });
                va.start();
                isExpanded[0] = !isExpanded[0];
            });
        }

        // --- Manus: Início da lógica para atualizar textViewTitNom com base no scroll ---
        // IMPORTANTE: Adicione o ID android:id="@+id/nestedScrollViewDetails"
        // ao NestedScrollView no seu arquivo de layout fragment_bottom_sheet_element_details.xml
        NestedScrollView nestedScrollView = view.findViewById(R.id.nestedScrollViewDetails);

        if (nestedScrollView != null && cardViewElementoBottomDialog != null && txt1 != null) {
            // Variável para rastrear o estado de visibilidade anterior do cardViewElementoBottomDialog.
            // true se visível, false se não visível (ou seja, texto do txt1 foi alterado).
            final boolean[] cardViewEstavaVisivelNoTopo = {true};

            nestedScrollView.setOnScrollChangeListener(new NestedScrollView.OnScrollChangeListener() {
                @Override
                public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                    if (cardViewElementoBottomDialog == null || txt1 == null) return;

                    // Coordenadas do cardViewElementoBottomDialog na tela
                    int[] locationCard = new int[2];
                    cardViewElementoBottomDialog.getLocationOnScreen(locationCard);
                    int cardTopOnScreen = locationCard[1];
                    int cardBottomOnScreen = cardTopOnScreen + cardViewElementoBottomDialog.getHeight();

                    // Coordenadas do NestedScrollView na tela
                    int[] locationScroll = new int[2];
                    v.getLocationOnScreen(locationScroll);
                    int scrollTopOnScreen = locationScroll[1];

                    // Condição: cardViewElementoBottomDialog não é mais visível no topo da área de scroll
                    // Isso acontece quando a borda inferior do cardView está acima da borda superior do NestedScrollView.
                    boolean cardNaoEstaVisivelNoTopo = cardBottomOnScreen < scrollTopOnScreen;

                    if (cardNaoEstaVisivelNoTopo) {
                        // Se o card não está visível no topo e antes estava (ou o texto era o original)
                        if (cardViewEstavaVisivelNoTopo[0]) {
                            txt1.setText(elementoModel.getNome() + " - " + elementoModel.getSimbolo());
                            cardViewEstavaVisivelNoTopo[0] = false;
                        }
                    } else {
                        // Se o card está visível no topo (total ou parcialmente) e antes não estava (ou o texto era o alternativo)
                        if (!cardViewEstavaVisivelNoTopo[0]) {
                            txt1.setText(textoOriginalTitNom);
                            cardViewEstavaVisivelNoTopo[0] = true;
                        }
                    }
                }
            });
        }
        // --- Manus: Fim da lógica para atualizar textViewTitNom ---

        bottomSheetDialog.show();
    }

    public String sobrescrito(String texto) {
        String str = "";
        for (char ch : texto.toCharArray()) {
            switch (ch) {
                case '0': str += "⁰"; break;
                case '1': str += "¹"; break;
                case '2': str += "²"; break;
                case '3': str += "³"; break;
                case '4': str += "⁴"; break;
                case '5': str += "⁵"; break;
                case '6': str += "⁶"; break;
                case '7': str += "⁷"; break;
                case '8': str += "⁸"; break;
                case '9': str += "⁹"; break;
                default: str += ch; break;
            }
        }
        return str;
    }
}