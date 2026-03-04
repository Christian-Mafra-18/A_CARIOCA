package com.boss.analyticsacademy.activitys;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.fragments.PerfilFragment;
import com.boss.analyticsacademy.fragments.ViewPagerCalculadoraFragment;
import com.boss.analyticsacademy.fragments.ViewPagerRankingFragment;
import com.boss.analyticsacademy.fragments.ViewPagerConteudoFragment;
import com.boss.analyticsacademy.fragments.ViewPagerPeriodicTableFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class PrincipalActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private BottomNavigationView navigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        configurandoStatusBarENavigationBar();
        setContentView(R.layout.activity_principal);

        inicializacao();
        configurandoNavegacao();

    }
    private void inicializacao() {
        navigation = findViewById(R.id.navigation);
    }
    private void configurandoStatusBarENavigationBar() {
        setWindowsFlag(this, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, true);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        //getWindow().setStatusBarColor(ContextCompat.getColor(getApplicationContext(), R.color.laranja_claro));
        getWindow().setNavigationBarColor(ContextCompat.getColor(getApplicationContext(),R.color.cor_tema));
        getWindow().setNavigationBarContrastEnforced(true);
        // Configura a Toolbar como a ActionBar
        setSupportActionBar(toolbar);
    }

    private static void setWindowsFlag(Activity activity, final int Bits, boolean on) {
        Window win = activity.getWindow();
        WindowManager.LayoutParams winParms = win.getAttributes();
        if (on) winParms.flags |= Bits;
        else {
            winParms.flags &= ~Bits;
        }
        win.setAttributes(winParms);
    }

    private void configurandoNavegacao() {
        // Tela inicial
        loadFragment(new ViewPagerConteudoFragment());

        navigation.setOnItemSelectedListener(item -> {
            Fragment fragment = null;

            int id = item.getItemId();
            if (id == R.id.nav_conteudo) {
                fragment = new ViewPagerConteudoFragment();

            } else if (id == R.id.nav_tabela_periodica) {
                fragment = new ViewPagerPeriodicTableFragment();

            } else if (id == R.id.nav_calculadora) {
                fragment = new ViewPagerCalculadoraFragment();
//                startActivity(new Intent(getApplicationContext(), CalculadoraActivity.class));

            } else if (id == R.id.nav_loja) {
                startActivity(new Intent(getApplicationContext(), StoreActivity.class));
            }
//            } else if (id == R.id.nav_ranking) {
//                fragment = new ViewPagerRankingFragment();
//
//            } else if (id == R.id.nav_perfil) {
//                fragment = new PerfilFragment();
//            }

            return loadFragment(fragment);
        });
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.container_fragment, fragment)
                    .commit();
            return true;
        }
        return false;
    }
}