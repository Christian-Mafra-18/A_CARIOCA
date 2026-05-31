package com.boss.analyticsacademy.activitys;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import com.boss.analyticsacademy.fragments.MeusAnunciosFragment;
import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.fragments.*;

public class FragmentsActivity extends AppCompatActivity {
    private LoginFragment loginFragment;
    private QuemSomosFragment quemSomosFragment;
    private ViewPagerExperimentosFragment viewPagerExperimentosFragment;
    private FluxogramaInterativoFragment fluxogramaInterativoFragment;
    private MeusAnunciosFragment meusAnunciosFragment;
    private ContatosFragment contatosFragment;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fragments);



        Bundle numFragments = getIntent().getExtras();
        int numero = numFragments.getInt("fragments");
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();

        if (numero == 1) {
//            getWindow().setStatusBarColor(ContextCompat.getColor(getApplicationContext(), R.color.transparente));
//            loginOuCadastroFragment = new LoginOuCadastroFragment();
//            transaction.replace(R.id.frameConteudo2, loginOuCadastroFragment);
            configurarStatusBarNavegationBar();
        } else if (numero == 2) {
            getWindow().setNavigationBarColor(ContextCompat.getColor(getApplicationContext(), R.color.cor_tema_claro));
            getWindow().setStatusBarColor(ContextCompat.getColor(getApplicationContext(), R.color.transparente));
            viewPagerExperimentosFragment = new ViewPagerExperimentosFragment();
            transaction.replace(R.id.frameConteudo2, viewPagerExperimentosFragment);
            configurarStatusBarNavegationBar();
        } else if (numero == 3) {
            getWindow().setNavigationBarColor(ContextCompat.getColor(getApplicationContext(),R.color.gray));
            getWindow().setStatusBarColor(ContextCompat.getColor(getApplicationContext(), R.color.cor_tema_escuro));
            loginFragment = new LoginFragment();
            transaction.replace(R.id.constraint, loginFragment);
            configurarStatusBarNavegationBar();
        } else if (numero == 4) {
//            getWindow().setNavigationBarColor(ContextCompat.getColor(getApplicationContext(), R.color.gray));
//            getWindow().setStatusBarColor(ContextCompat.getColor(getApplicationContext(), R.color.azul));
//            storeCarrinhoFragment = new Store_Carrinho_Fragment();
//            transaction.replace(R.id.constraint, storeCarrinhoFragment);
            configurarStatusBarNavegationBar();
        } else if (numero == 6) {
            getWindow().setNavigationBarColor(ContextCompat.getColor(getApplicationContext(), R.color.black));
            getWindow().setStatusBarColor(ContextCompat.getColor(getApplicationContext(), R.color.transparente));
            fluxogramaInterativoFragment = new FluxogramaInterativoFragment();
            transaction.replace(R.id.frameConteudo2, fluxogramaInterativoFragment);
            configurarStatusBarNavegationBar();
        } else if (numero == 7) {
            getWindow().setNavigationBarColor(ContextCompat.getColor(getApplicationContext(), R.color.gray));
            getWindow().setStatusBarColor(ContextCompat.getColor(getApplicationContext(), R.color.transparente));
            quemSomosFragment = new QuemSomosFragment();
            transaction.replace(R.id.frameConteudo2, quemSomosFragment);
            configurarStatusBarNavegationBar();
        } else if (numero == 8) {
            getWindow().setNavigationBarColor(ContextCompat.getColor(getApplicationContext(), R.color.gray));
            getWindow().setStatusBarColor(ContextCompat.getColor(getApplicationContext(), R.color.transparente));
            contatosFragment = new ContatosFragment();
            transaction.replace(R.id.frameConteudo2, contatosFragment);
        } else if (numero == 9) {
            getWindow().setNavigationBarColor(ContextCompat.getColor(getApplicationContext(), R.color.azul2));
            getWindow().setStatusBarColor(ContextCompat.getColor(getApplicationContext(), R.color.cinza_nav_bar));
            meusAnunciosFragment = new MeusAnunciosFragment();
            transaction.replace(R.id.frameConteudo2, meusAnunciosFragment);
            configurarStatusBarNavegationBar();
        }

        transaction.commit();
    }

    private void configurarStatusBarNavegationBar(){
        // Configura status bar transparente
        if (Build.VERSION.SDK_INT >= 19 && Build.VERSION.SDK_INT < 21) {
            setWindowsFlag(this, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, true);
        }
        if (Build.VERSION.SDK_INT >= 19) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            );
        }
        if (Build.VERSION.SDK_INT >= 21) {
            setWindowsFlag(this, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, false);
            getWindow().setStatusBarColor(Color.TRANSPARENT);
        }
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
