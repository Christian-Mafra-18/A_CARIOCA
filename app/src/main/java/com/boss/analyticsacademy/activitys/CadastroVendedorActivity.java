package com.boss.analyticsacademy.activitys;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.fragments.CadastroVendedorStep1Fragment;
import com.boss.analyticsacademy.fragments.CadastroVendedorStep2Fragment;
import com.boss.analyticsacademy.fragments.CadastroVendedorStep3Fragment;
import com.boss.analyticsacademy.fragments.CadastroVendedorStep4PFFragment;
import com.boss.analyticsacademy.fragments.CadastroVendedorStep4PJFragment;
import com.boss.analyticsacademy.fragments.CadastroVendedorStep5Fragment;
import com.boss.analyticsacademy.fragments.CadastroVendedorStep6Fragment;
import com.boss.analyticsacademy.model.VendedorModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.Objects;
import java.util.UUID;

public class CadastroVendedorActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private View mainLayout;
    private Button buttonAnterior;
    private Button buttonProximo;

    private VendedorModel vendedorModel;
    private int currentStep = 0;
    private final int TOTAL_STEPS = 6; // Considerando 6 etapas principais

    private FirebaseAuth auth;
    private DatabaseReference firebaseRef;
    private StorageReference storageRef;

    // ActivityResultLauncher para selecionar imagens
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private String currentUploadType; // Para saber qual campo do VendedorModel atualizar

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro_vendedor);

        inicializarComponentes();
        configurarToolbar();
        configurarJanela();
        inicializarFirebase();
        inicializarVendedorModel();
        configurarBotoesNavegacao();
        configurarImagePickerLauncher();

        if (savedInstanceState == null) {
            showStep(0);
        }
    }

    private void inicializarComponentes() {
        toolbar = findViewById(R.id.toolbar);
        mainLayout = findViewById(R.id.main_chat);
        buttonAnterior = findViewById(R.id.button_anterior);
        buttonProximo = findViewById(R.id.button_proximo);
    }

    private void configurarToolbar() {
        toolbar.setTitle("Cadastro de Vendedor");
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
    }

    private void configurarJanela() {
        ViewCompat.setOnApplyWindowInsetsListener(mainLayout, (v, insets) -> {
            Insets systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            toolbar.setPadding(
                    toolbar.getPaddingLeft(),
                    systemBarsInsets.top,
                    toolbar.getPaddingRight(),
                    toolbar.getPaddingBottom()
            );
            mainLayout.setPadding(
                    mainLayout.getPaddingLeft(),
                    mainLayout.getPaddingTop(),
                    mainLayout.getPaddingRight(),
                    systemBarsInsets.bottom
            );

            return insets;
        });

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.transparente));
            window.setNavigationBarColor(ContextCompat.getColor(this, R.color.gray));
        }
    }

    private void inicializarFirebase() {
        auth = FirebaseAuth.getInstance();
        firebaseRef = FirebaseDatabase.getInstance().getReference();
        storageRef = FirebaseStorage.getInstance().getReference();
    }

    private void inicializarVendedorModel() {
        vendedorModel = new VendedorModel();
        // Definir valores padrão ou carregar de algum lugar se for edição
        vendedorModel.setStatus("pendente");
        vendedorModel.setPoliticaTroca("Política padrão: 7 dias para devolução por arrependimento.");
        vendedorModel.setPoliticaCancelamento("Cancelamento gratuito antes do envio do produto.");
        vendedorModel.setPais("Brasil");
        vendedorModel.setVersaoTermos("1.0");

        // Preencher idUsuario com o UID do Firebase Auth
        if (auth.getCurrentUser() != null) {
            vendedorModel.setIdUsuario(auth.getCurrentUser().getUid());
        }
    }

    private void configurarBotoesNavegacao() {
        buttonAnterior.setOnClickListener(v -> {
            if (currentStep > 0) {
                currentStep--;
                showStep(currentStep);
            }
        });

        buttonProximo.setOnClickListener(v -> {
            Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.frame_layout_cadastro_vendedor);
            boolean isValid = false;

            // Valida e coleta dados do fragmento atual
            if (currentFragment instanceof CadastroVendedorStep1Fragment) {
                CadastroVendedorStep1Fragment fragment = (CadastroVendedorStep1Fragment) currentFragment;
                if (fragment.validarDados()) {
                    fragment.coletarDados();
                    isValid = true;
                }
            } else if (currentFragment instanceof CadastroVendedorStep2Fragment) {
                CadastroVendedorStep2Fragment fragment = (CadastroVendedorStep2Fragment) currentFragment;
                if (fragment.validarDados()) {
                    fragment.coletarDados();
                    isValid = true;
                }
            } else if (currentFragment instanceof CadastroVendedorStep3Fragment) {
                CadastroVendedorStep3Fragment fragment = (CadastroVendedorStep3Fragment) currentFragment;
                if (fragment.validarDados()) {
                    fragment.coletarDados();
                    isValid = true;
                }
            } else if (currentFragment instanceof CadastroVendedorStep4PFFragment) {
                CadastroVendedorStep4PFFragment fragment = (CadastroVendedorStep4PFFragment) currentFragment;
                if (fragment.validarDados()) {
                    fragment.coletarDados();
                    isValid = true;
                }
            } else if (currentFragment instanceof CadastroVendedorStep4PJFragment) {
                CadastroVendedorStep4PJFragment fragment = (CadastroVendedorStep4PJFragment) currentFragment;
                if (fragment.validarDados()) {
                    fragment.coletarDados();
                    isValid = true;
                }
            } else if (currentFragment instanceof CadastroVendedorStep5Fragment) {
                CadastroVendedorStep5Fragment fragment = (CadastroVendedorStep5Fragment) currentFragment;
                if (fragment.validarDados()) {
                    fragment.coletarDados();
                    isValid = true;
                }
            } else if (currentFragment instanceof CadastroVendedorStep6Fragment) {
                CadastroVendedorStep6Fragment fragment = (CadastroVendedorStep6Fragment) currentFragment;
                if (fragment.validarDados()) {
                    fragment.coletarDados();
                    isValid = true;
                }
            }

            if (isValid) {
                if (currentStep < TOTAL_STEPS - 1) {
                    currentStep++;
                    showStep(currentStep);
                } else {
                    // Última etapa, finalizar cadastro
                    salvarCadastroVendedor();
                }
            } else {
                Toast.makeText(this, "Preencha todos os campos obrigatórios para continuar.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurarImagePickerLauncher() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (imageUri != null) {
                            uploadImageToFirebaseStorage(imageUri, currentUploadType);
                        }
                    }
                });
    }

    public void pickImage(String uploadType) {
        currentUploadType = uploadType;
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private void uploadImageToFirebaseStorage(Uri imageUri, String uploadType) {
        if (vendedorModel.getIdUsuario() == null || vendedorModel.getIdUsuario().isEmpty()) {
            Toast.makeText(this, "Erro: ID de usuário não encontrado para upload.", Toast.LENGTH_LONG).show();
            return;
        }

        String fileName = UUID.randomUUID().toString() + ".jpg";
        StorageReference imageRef = storageRef.child("vendedores").child(vendedorModel.getIdUsuario()).child(uploadType).child(fileName);

        imageRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    String downloadUrl = uri.toString();
                    // Atualiza o VendedorModel com a URL do documento
                    switch (uploadType) {
                        case "logo":
                            vendedorModel.setUrlLogo(downloadUrl);
                            break;
                        case "banner_loja":
                            vendedorModel.setUrlBannerLoja(downloadUrl);
                            break;
                        case "foto_documento":
                            vendedorModel.setUrlFotoDocumento(downloadUrl);
                            break;
                        case "selfie_verificacao":
                            vendedorModel.setUrlSelfieVerificacao(downloadUrl);
                            break;
                        case "selfie_com_documento":
                            vendedorModel.setUrlSelfieComDocumento(downloadUrl);
                            break;
                        case "comprovante_residencia":
                            vendedorModel.setUrlComprovanteResidencia(downloadUrl);
                            break;
                        case "documento_socio":
                            vendedorModel.setUrlDocumentoSocio(downloadUrl);
                            break;
                    }
                    Toast.makeText(CadastroVendedorActivity.this, uploadType + " uploaded!", Toast.LENGTH_SHORT).show();
                }))
                .addOnFailureListener(e -> Toast.makeText(CadastroVendedorActivity.this, "Falha no upload de " + uploadType + ": " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void showStep(int step) {
        Fragment fragment = null;
        String title = "";

        // Lógica para determinar o fragmento da etapa 4 (PF ou PJ)
        if (step == 3) {
            if (vendedorModel.isPessoaJuridica()) {
                fragment = new CadastroVendedorStep4PJFragment();
                title = "Documentação (PJ)";
            } else {
                fragment = new CadastroVendedorStep4PFFragment();
                title = "Documentação (PF)";
            }
        } else {
            switch (step) {
                case 0:
                    fragment = new CadastroVendedorStep1Fragment();
                    title = "Informações Básicas";
                    break;
                case 1:
                    fragment = new CadastroVendedorStep2Fragment();
                    title = "Endereço";
                    break;
                case 2:
                    fragment = new CadastroVendedorStep3Fragment();
                    title = "Dados da Loja";
                    break;
                case 4:
                    fragment = new CadastroVendedorStep5Fragment();
                    title = "Dados Bancários e Operacionais";
                    break;
                case 5:
                    fragment = new CadastroVendedorStep6Fragment();
                    title = "Termos e Segurança";
                    break;
            }
        }

        if (fragment != null) {
            toolbar.setTitle(title);
            FragmentManager fragmentManager = getSupportFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_cadastro_vendedor, fragment);
            fragmentTransaction.commit();
        }

        updateNavigationButtons();
    }

    private void updateNavigationButtons() {
        buttonAnterior.setVisibility(currentStep > 0 ? View.VISIBLE : View.GONE);
        buttonProximo.setText(currentStep == TOTAL_STEPS - 1 ? "Finalizar" : "Próximo");
    }

    // Método para os Fragments acessarem o VendedorModel
    public VendedorModel getVendedorModel() {
        return vendedorModel;
    }

    private void salvarCadastroVendedor() {
        if (vendedorModel.getIdUsuario() == null || vendedorModel.getIdUsuario().isEmpty()) {
            Toast.makeText(this, "Erro: ID de usuário não encontrado. Faça login novamente.", Toast.LENGTH_LONG).show();
            return;
        }

        // Coletar metadados de segurança
        vendedorModel.setDataCadastro(System.currentTimeMillis());
        // TODO: Implementar coleta de IP, Dispositivo e Geolocalização
        // Exemplo: vendedorModel.setIpCadastro(getIpAddress());
        // Exemplo: vendedorModel.setDispositivo(Build.MODEL);
        // Exemplo: vendedorModel.setGeolocalizacao(getCurrentLocation());

        firebaseRef.child("vendedores").child(vendedorModel.getIdUsuario()).setValue(vendedorModel)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(CadastroVendedorActivity.this, "Cadastro de vendedor finalizado com sucesso!", Toast.LENGTH_LONG).show();
                        finish(); // Fecha a activity após o cadastro
                    } else {
                        Toast.makeText(CadastroVendedorActivity.this, "Erro ao salvar cadastro: " + Objects.requireNonNull(task.getException()).getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        if (currentStep > 0) {
            currentStep--;
            showStep(currentStep);
            return true;
        }
        finish();
        return true;
    }
}