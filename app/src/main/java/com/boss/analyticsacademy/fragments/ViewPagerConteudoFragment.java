package com.boss.analyticsacademy.fragments;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;
import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.activitys.CadastrarAnuncioActivity;
import com.boss.analyticsacademy.activitys.CalculadoraActivity;
import com.boss.analyticsacademy.activitys.PrincipalActivity;
import com.boss.analyticsacademy.activitys.ShortBookActivity;
import com.boss.analyticsacademy.activitys.StoreActivity;
import com.boss.analyticsacademy.adapter.AdapterCartazVertical;
import com.boss.analyticsacademy.adapter.AdapterGameMap;
import com.boss.analyticsacademy.model.CartazHorizontalModel;
import com.boss.analyticsacademy.model.CartazVerticalModel;
import com.boss.analyticsacademy.model.MapGameModel;
import com.boss.analyticsacademy.utils.AnimationHelper;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ViewPagerConteudoFragment extends Fragment {
    private RecyclerView recyclerNovidades, recyclerMapaGame;
    private NestedScrollView nestedScrollView2;
    private List<CartazVerticalModel> listacartazVerticalModels = new ArrayList<>();
    private List<CartazHorizontalModel> listcartazHorizontalModels = new ArrayList<>();
    private List<MapGameModel> listMapGameModel = new ArrayList<>();
    private CardView cardViewLabSimulator, cardViewPerguntasElementares, cardViewShopp, cardViewCalculator;
    private TextView txtReagente1, txtReagente2, animatedTextView;
    private ConstraintLayout constrainLayoutReagente1, constraintLayoutDentro, constraintLayouHistoriaAberta;
    private float posicaoInicialX_Reagente1 = 0f;
    private AnimationHelper animationHelper;
    private ImageView imageDestino;
    private List<String> falasCientista;
    private Context context;
    private TextView txtFechar, textViewFalaCientista;
    private ImageView imageBia;




    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_view_pager_conteudo, container, false);
        initialization(view);

        preparaNavegationBatEStatusBar();

        /**
         * configuraOsBotoesParaOutrasPaginas();
         */

        configuraRecycleViewLivros();

        escolherFalaDoCientista();

        /**
         * configuraRecycleViewHistoria();
         * configura_corrida_cientista(view, this.getContext());
         **/

        return view;
    }


    private void escolherFalaDoCientista() {
        // Função simples pra escolher uma fala aleatória para oa cientista
        falasCientista = carregarFalasDoTXT();
        Random random = new Random();
        textViewFalaCientista.setText(falasCientista.get(random.nextInt(falasCientista.size())));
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

    private void mostrarFalaDoCientista() {
        textViewFalaCientista.animate()
                .alpha(0f)
                .setDuration(500)
                .withEndAction(() -> {
                    textViewFalaCientista.setVisibility(View.GONE);
                })
                .start();
        txtFechar.setVisibility(View.GONE);

        textViewFalaCientista.setAlpha(0f);
        textViewFalaCientista.setVisibility(VISIBLE);
        txtFechar.setVisibility(VISIBLE);

        escolherFalaDoCientista(); // troca a fala
        textViewFalaCientista.animate().alpha(1f).setDuration(500).start();

    }


    /**
        private void configura_corrida_cientista(View v, Context context) {
            txtReagente1.setText(sobrescrito("Na+"));
            txtReagente2.setText(sobrescrito("Cl-"));

            Glide.with(this)
                    .asGif()
                    .load(R.drawable.gif2)
                    .into(imageDestino);

            ImageView fritz = v.findViewById(R.id.imageFritz);
            Glide.with(this)
                    .asGif()
                    .load(R.drawable.gif4)
                    .into(fritz);

            CardView area = v.findViewById(R.id.cardAzul);

            constrainLayoutReagente1.setOnTouchListener(new View.OnTouchListener() {
                float dX;

                @Override
                public boolean onTouch(View view, MotionEvent event) {

                    switch (event.getAction()) {

                        case MotionEvent.ACTION_DOWN:
                            dX = view.getX() - event.getRawX();
                            break;

                        case MotionEvent.ACTION_MOVE:
                            float newX = event.getRawX() + dX;

                            // impede ultrapassar limites
                            if (newX >= 0 && newX + view.getWidth() <= area.getWidth()) {
                                view.setX(newX);
                            }

                            // Quando chegar perto da borda direita → dispara ação
                            if (newX + view.getWidth() > area.getWidth() - 80) {
                                if (verificarColisao(fritz, imageDestino)) {
                                    expandirCardAzul(area);
                                    retornarConstrainLayoutReagente1();
                                    constraintLayoutDentro.setVisibility(GONE);
                                    constraintLayouHistoriaAberta.setVisibility(VISIBLE);
                                }
                            }
                            break;
                    }
                    return true;
                }
            });

            // Instancia o helper de animação
            animationHelper = new AnimationHelper(animatedTextView);

            // Inicia a animação
            animationHelper.startAnimation();
        }
    **/

    /**
     *     public String sobrescrito(String texto) {
     *         StringBuilder str = new StringBuilder();
     *
     *         for (char ch : texto.toCharArray()) {
     *             switch (ch) {
     *                 case '0': str.append("⁰"); break;
     *                 case '1': str.append("¹"); break;
     *                 case '2': str.append("²"); break;
     *                 case '3': str.append("³"); break;
     *                 case '4': str.append("⁴"); break;
     *                 case '5': str.append("⁵"); break;
     *                 case '6': str.append("⁶"); break;
     *                 case '7': str.append("⁷"); break;
     *                 case '8': str.append("⁸"); break;
     *                 case '9': str.append("⁹"); break;
     *                 case '+': str.append("⁺"); break;
     *                 case '-': str.append("⁻"); break;
     *                 default:  str.append(ch);  break;
     *             }
     *         }
     *
     *         return str.toString();
     *     }
     **/


    /**    private void retornarConstrainLayoutReagente1() {
     constrainLayoutReagente1.animate()
     .x(posicaoInicialX_Reagente1)
     .setDuration(300)
     .start();
     }**/


    /**    * private boolean verificarColisao(View v1, View v2) {
         *         Rect r1 = new Rect();
         *         Rect r2 = new Rect();
         *
         *         v1.getHitRect(r1);
         *         v2.getHitRect(r2);
         *
         *         return Rect.intersects(r1, r2);
         *     }
         **/

    /**     * private void expandirCardAzul(CardView cardAzul) {
         *         int marginTopPx = (int) (50 * cardAzul.getResources().getDisplayMetrics().density);
         *         int marginBottomPx = (int) (8 * cardAzul.getResources().getDisplayMetrics().density);
         *
         *         int alturaInicial = -1;
         *
         *         // Altura visível da tela
         *         int alturaDisponivel = cardAzul.getRootView().getHeight();
         *
         *         // Altura final REAL
         * //        int alturaFinal = alturaDisponivel - marginTopPx - marginBottomPx;
         *         int alturaFinal = ViewGroup.LayoutParams.MATCH_PARENT;
         *
         *         // AGORA SIM: anima de verdadeiro → verdadeiro
         *         ValueAnimator animator = ValueAnimator.ofInt(alturaInicial, alturaFinal);
         *         animator.setDuration(500);
         *
         *         ViewGroup.MarginLayoutParams params =
         *                 (ViewGroup.MarginLayoutParams) cardAzul.getLayoutParams();
         *
         *         // 🔥 aplique a margem ANTES da animação
         *         params.setMargins(0, marginTopPx, 0, marginBottomPx);
         *         cardAzul.setLayoutParams(params);
         *
         *         animator.addUpdateListener(animation -> {
         *             params.width = ViewGroup.LayoutParams.MATCH_PARENT;
         *             params.height = (int) animation.getAnimatedValue();
         *
         *             params.setMargins(0, marginTopPx, 0, marginBottomPx);
         *             cardAzul.setLayoutParams(params);
         *         });
         *
         *         nestedScrollView2.setVisibility(GONE);
         *
         *         animator.start();
         *
         *         cardAzul.setAlpha(0f);
         *         cardAzul.animate()
         *                 .alpha(1f)
         *                 .setDuration(300)
         *                 .start();
         *     }**/
    private void initialization(View view) {
        context = getContext();

        /**  ÁREA DO JOGO
         *         constraintLayoutDentro  = view.findViewById(R.id.constraintLayoutDentro);
         *         constraintLayoutDentro.setVisibility(VISIBLE);
         *         constraintLayouHistoriaAberta  = view.findViewById(R.id.constraintLayouHistoriaAberta);
         *         constraintLayouHistoriaAberta.setVisibility(GONE);
         *         imageDestino  = view.findViewById(R.id.imageView28);
         *         animatedTextView = view.findViewById(R.id.animatedTextView);
         *         txtReagente1 = view.findViewById(R.id.txtReagente1);
         *         txtReagente2 = view.findViewById(R.id.txtReagente2);
         *         constrainLayoutReagente1 = view.findViewById(R.id.constrainLayoutReagente1);
         *         constrainLayoutReagente1.post(() -> {
         *             posicaoInicialX_Reagente1 = constrainLayoutReagente1.getX();
         *         });
         *         recyclerMapaGame = view.findViewById(R.id.recyclerMapaGame);
         */

        /** Boõtes LOJA, LAB SIMULATOR, CALCULADORA, PERGUNDAS **/
        cardViewLabSimulator = view.findViewById(R.id.cardViewLabSimulator);
        cardViewPerguntasElementares = view.findViewById(R.id.cardViewPerguntasElementares);
        cardViewShopp = view.findViewById(R.id.cardViewShopp);
        cardViewCalculator = view.findViewById(R.id.cardViewCalculator);
        recyclerNovidades = view.findViewById(R.id.recyclerNovidades);
        nestedScrollView2 = view.findViewById(R.id.nestedScrollView2);

        imageBia = view.findViewById(R.id.imageBia);
        imageBia.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                mostrarFalaDoCientista();
            }
        });

        textViewFalaCientista = view.findViewById(R.id.textViewFalaCientista);

        txtFechar = view.findViewById(R.id.txtFechar);
        txtFechar.setOnClickListener(v -> {
            textViewFalaCientista.animate()
                    .alpha(0f)
                    .setDuration(300)
                    .withEndAction(() -> {
                        textViewFalaCientista.setVisibility(View.GONE);
                    })
                    .start();
            txtFechar.setVisibility(View.GONE);
        });
    }
    public void preparaCartazVertical(){
        CartazVerticalModel g = new CartazVerticalModel(R.drawable.cloretosinsoluveisroteiro,"cloretosinsoluveis.pdf","O primeiro grupo de cátions é caracterizado por conter cátions que precipitam com o cloreto","");
        this.listacartazVerticalModels.add(g);
        g = new CartazVerticalModel(R.drawable.quimica_geral_capa,"game_maps.png","O primeiro grupo de cátions é caracterizado por conter cátions que precipitam com o cloreto","");
        this.listacartazVerticalModels.add(g);
        g = new CartazVerticalModel(R.drawable.quimica_organica_capa,"Em breve","Em breve","");
        this.listacartazVerticalModels.add(g);
        g = new CartazVerticalModel(R.drawable.fis_qui_capa, "Em breve", "Em breve","");
        this.listacartazVerticalModels.add(g);
        g = new CartazVerticalModel(R.drawable.ingles_tecnico_capa,"Em breve","Em breve","");
        this.listacartazVerticalModels.add(g);
        g = new CartazVerticalModel(R.drawable.a10,"Em breve","Em breve","");
        this.listacartazVerticalModels.add(g);
    }

    public void preparaMapas(){
        MapGameModel g = new MapGameModel(R.drawable.patenom2, R.drawable.bia5);
        this.listMapGameModel.add(g);
    }

    /**
     * private void mostrar_bottom_dialog() {
     *
     *         Context context = getContext();
     *         if (context == null) return;
     *
     *         BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(context);
     *
     *         View view = LayoutInflater.from(getContext())
     *                 .inflate(R.layout.fragment_bottom_sheet_dialog_calculator, null);
     *
     *         bottomSheetDialog.setContentView(view);
     *
     *         CardView cardViewBtnConvertCalc = view.findViewById(R.id.cardViewBtnConvertCalc);
     *         cardViewBtnConvertCalc.setOnClickListener(v -> {
     *             startActivity(new Intent(requireContext(), CalculadoraActivity.class));
     *             bottomSheetDialog.dismiss();
     *         });
     *
     *
     *
     *         View bottomSheetInternal = bottomSheetDialog.findViewById(
     *                 com.google.android.material.R.id.design_bottom_sheet
     *         );
     *
     *         if (bottomSheetInternal != null) {
     *             BottomSheetBehavior<View> behavior =
     *                     BottomSheetBehavior.from(bottomSheetInternal);
     *
     * //                DisplayMetrics displayMetrics = new DisplayMetrics();
     * //                requireActivity().getWindowManager()
     * //                        .getDefaultDisplay().getMetrics(displayMetrics);
     * //
     * //                int screenHeight = displayMetrics.heightPixels;
     * //
     * //                ViewGroup.LayoutParams layoutParams =
     * //                        bottomSheetInternal.getLayoutParams();
     * //
     * //                layoutParams.height = screenHeight;
     * //                bottomSheetInternal.setLayoutParams(layoutParams);
     *
     *             behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
     *         }
     *
     *         //  MUDA A NAVIGATION BAR DO DIALOG
     *         if (bottomSheetDialog.getWindow() != null) {
     *             bottomSheetDialog.getWindow().setNavigationBarColor(
     *                     ContextCompat.getColor(
     *                             requireContext(),
     *                             com.google.android.material.R.color.material_dynamic_primary10
     *                     )
     *             );
     *         }
     *
     *         bottomSheetDialog.show();
     *     }
     */


    /**  private void configuraOsBotoesParaOutrasPaginas(){
     *         cardViewPerguntasElementares.setOnClickListener(new View.OnClickListener() {
     *             @Override
     *             public void onClick(View v) {
     *                 startActivity(new Intent(getContext(), ShortBookActivity.class));
     *             }
     *         });
     *         cardViewShopp.setOnClickListener(new View.OnClickListener() {
     *             @Override
     *             public void onClick(View v) {
     *                 startActivity(new Intent(getContext(), StoreActivity.class));
     *             }
     *         });
     *         cardViewLabSimulator.setOnClickListener(new View.OnClickListener() {
     *             @Override
     *             public void onClick(View v) {
     *                 //startActivity(new Intent(getContext(), NovoExperimentoFragment.class));
     *                 startActivity(new Intent(getContext(), CadastrarAnuncioActivity.class));
     *
     *             }
     *         });
     *         cardViewCalculator.setOnClickListener(new View.OnClickListener() {
     *             @Override
     *             public void onClick(View v) {
     *                 mostrar_bottom_dialog();
     *                 //getActivity().getWindow().setNavigationBarColor(ContextCompat.getColor(getActivity().getApplicationContext(), R.color.laranja));
     *             }
     *         });
     *     }
     */

    private void configuraRecycleViewLivros(){
        //Configurando RecyclerView Novidades
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL,false);
        recyclerNovidades.setLayoutManager(layoutManager);
        recyclerNovidades.setHasFixedSize(true);
        //Config Adapter
        listacartazVerticalModels.clear();
        preparaCartazVertical();
        AdapterCartazVertical adapterCartazVertical = new AdapterCartazVertical(listacartazVerticalModels,context);
        recyclerNovidades.setAdapter(adapterCartazVertical);
    }

    /**  private void configuraRecycleViewHistoria(){
     *         //Configurando RecyclerView Game
     *         LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL,false);
     *         recyclerMapaGame.setLayoutManager(layoutManager);
     *         recyclerMapaGame.setHasFixedSize(true);
     *         //Config Adapter
     *         listMapGameModel.clear();
     *         preparaMapas();
     *         AdapterGameMap adapterGameMaps = new AdapterGameMap(listMapGameModel, getContext());
     *         recyclerMapaGame.setAdapter(adapterGameMaps);
     *     }
     */

    private void preparaNavegationBatEStatusBar(){
        Activity activity = getActivity();
        if (activity == null) return;

        if (Build.VERSION.SDK_INT >= 19 && Build.VERSION.SDK_INT < 21) {
            setWindowsFlag(activity, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, true);
        }
        if (Build.VERSION.SDK_INT >= 19) {
            activity.getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
        if (Build.VERSION.SDK_INT >= 21) {
            setWindowsFlag(activity, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, false);
            activity.getWindow().setStatusBarColor(Color.TRANSPARENT);
        }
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