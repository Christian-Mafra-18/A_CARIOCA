package com.boss.analyticsacademy.activitys;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import androidx.appcompat.widget.SearchView;

import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.AdapterProdutos;

import com.denzcoskun.imageslider.ImageSlider;
import com.denzcoskun.imageslider.constants.ScaleTypes;
import com.denzcoskun.imageslider.models.SlideModel;

import java.util.ArrayList;
import java.util.List;

public class StoreActivity extends AppCompatActivity {
    private RecyclerView recyclerProduto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this); // Habilita o modo EdgeToEdge para tela cheia
        setContentView(R.layout.activity_store);

        if(Build.VERSION.SDK_INT>=19 && Build.VERSION.SDK_INT<21){
            setWindowsFlag(this, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, true);
        }
        if(Build.VERSION.SDK_INT>=19){
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
        if(Build.VERSION.SDK_INT<21){
            setWindowsFlag(this,WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS,false);
            getWindow().setStatusBarColor(Color.TRANSPARENT);
        }
        getWindow().setStatusBarColor(ContextCompat.getColor(getApplicationContext(), R.color.laranja));
        getWindow().setNavigationBarColor(ContextCompat.getColor(getApplicationContext(),R.color.cor_tema_escuro));



        // Configura a Toolbar como a ActionBar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);



        // Ajusta o padding para acomodar as barras do sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //        ImageSlider imageSlider = findViewById(R.id.slider);
        //        List<SlideModel> slideModels = new ArrayList<>();
        //        slideModels.add(new SlideModel(R.drawable.spider, ScaleTypes.FIT));
        //        slideModels.add(new SlideModel(R.drawable.jack, ScaleTypes.FIT));
        //        slideModels.add(new SlideModel(R.drawable.ozark, ScaleTypes.FIT));
        //        slideModels.add(new SlideModel(R.drawable.retro, ScaleTypes.FIT));

        List<SlideModel> imageList = new ArrayList<>(); // Create image list

        // imageList.add(SlideModel("String Url" or R.drawable)
        // imageList.add(SlideModel("String Url" or R.drawable, "title") You can add title
        imageList.add(new SlideModel(R.drawable.banner_ifrj_promocao, ScaleTypes.FIT));
        imageList.add(new SlideModel(R.drawable.anion, "Obrigado Deus", ScaleTypes.FIT));
        imageList.add(new SlideModel(R.drawable.aniong5, "Leve o laboratório para sua casa", ScaleTypes.FIT));
        imageList.add(new SlideModel(R.drawable.kps, "Produto de Solubilidade", ScaleTypes.FIT));
        imageList.add(new SlideModel(R.drawable.image1, "Mas e a Quimioluminescência...?", ScaleTypes.FIT));
        ImageSlider imageSlider = findViewById(R.id.slider);
        imageSlider.setImageList(imageList);

        // Configura o RecyclerView
        recyclerProduto = findViewById(R.id.recyclerProdutos);

        // Configurar adapter
        AdapterProdutos adapter = new AdapterProdutos();

        // Configura o RecyclerView com duas colunas
        RecyclerView.LayoutManager layoutManager = new GridLayoutManager(getApplicationContext(), 2);
        recyclerProduto.setLayoutManager(layoutManager);
        recyclerProduto.setHasFixedSize(true);
        recyclerProduto.setAdapter(adapter);



    }

    // Infla o menu na Toolbar
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu_store, menu); // Infla o arquivo de menu
        return true;
    }


    // Configura o SearchView
    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        SearchView searchView = (SearchView) menu.findItem(R.id.action_search).getActionView();

        // Define o listener para o SearchView
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                // Lógica para quando o usuário envia a pesquisa
                // Exemplo: buscar produtos
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                // Lógica de autocomplete ou filtragem enquanto o usuário digita
                return true;
            }
        });

        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_cart) {
            abrirCarrinho();
            return true;
        } else if (id == R.id.action_profile) {
            abrirPerfil();
            return true;
        }


        return super.onOptionsItemSelected(item);
    }

    private void abrirCarrinho() {
        // Aqui você pode iniciar uma nova activity, por exemplo:
        // startActivity(new Intent(this, CarrinhoActivity.class));
        // Por enquanto, vamos apenas mostrar um toast:
        Toast.makeText(this, "Abrindo carrinho...", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(getApplicationContext(), FragmentsActivity.class);
        intent.putExtra("fragments",4);
        startActivity(intent);
    }

    private void abrirPerfil() {
        // Aqui você pode iniciar uma nova activity de perfil, ex:
        // startActivity(new Intent(this, PerfilActivity.class));
        Toast.makeText(this, "Abrindo perfil...", Toast.LENGTH_SHORT).show();
    }

    private static void setWindowsFlag(Activity activity, final int Bits, boolean on) {
        Window win = activity.getWindow();
        WindowManager.LayoutParams winParms = win.getAttributes();
        if (on) {
            winParms.flags |= Bits;
        } else {
            winParms.flags &= ~Bits;
        }
        win.setAttributes(winParms);
    }
}