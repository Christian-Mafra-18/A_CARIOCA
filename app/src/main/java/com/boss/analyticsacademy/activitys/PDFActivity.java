package com.boss.analyticsacademy.activitys;

import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.boss.analyticsacademy.R;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import com.github.chrisbanes.photoview.PhotoView;
import android.widget.EditText;
import android.widget.TextView;


public class PDFActivity extends AppCompatActivity {


    private PhotoView pdfImageView;

    private PdfRenderer pdfRenderer;
    private PdfRenderer.Page currentPage;
    private ParcelFileDescriptor fileDescriptor;

    private int pageIndex = 0;
    private Button btnNext, btnPrev;
    private TextView pageIndicator;
    private EditText pageInput;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pdfactivity);
        inicializacao();
        configuracao_navegationbar_statusbar();

        pdfImageView = findViewById(R.id.pdf_image);

        try {
            // ABRE O PDF CONFORME O NOME PASSADO
            openRenderer(getIntent().getStringExtra("nome"));
            showPage(pageIndex);
        } catch (IOException e) {
            e.printStackTrace();
        }

        btnNext.setOnClickListener(v -> {
            if (pageIndex < pdfRenderer.getPageCount() - 1) {
                pageIndex++;
                showPage(pageIndex);
            }
        });

        btnPrev.setOnClickListener(v -> {
            if (pageIndex > 0) {
                pageIndex--;
                showPage(pageIndex);
            }
        });

        pageInput.setOnEditorActionListener((v, actionId, event) -> {
            String texto = pageInput.getText().toString().trim();

            if (!texto.isEmpty()) {
                int pagina = Integer.parseInt(texto) - 1;

                if (pagina >= 0 && pagina < pdfRenderer.getPageCount()) {
                    pageIndex = pagina;
                    showPage(pageIndex);
                }

                pageInput.setText("");
                pageInput.clearFocus();
            }
            return true;
        });

    }
    private void openRenderer(String assetFileName) throws IOException {
        File file = new File(getCacheDir(), assetFileName);
        if (!file.exists()) {
            try (InputStream asset = getAssets().open(assetFileName);
                 FileOutputStream output = new FileOutputStream(file)) {
                byte[] buffer = new byte[1024];
                int size;
                while ((size = asset.read(buffer)) != -1) {
                    output.write(buffer, 0, size);
                }
            }
        }

        fileDescriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
        pdfRenderer = new PdfRenderer(fileDescriptor);
    }
    private void showPage(int index) {
        if (pdfRenderer.getPageCount() <= index) return;

        if (currentPage != null) currentPage.close();

        currentPage = pdfRenderer.openPage(index);
        Bitmap bitmap = Bitmap.createBitmap(
                currentPage.getWidth(),
                currentPage.getHeight(),
                Bitmap.Config.ARGB_8888
        );
        currentPage.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);

        pdfImageView.setImageBitmap(bitmap);
        atualizarIndicadorPagina();
    }
    private void atualizarIndicadorPagina() {
        int total = pdfRenderer.getPageCount();
        pageIndicator.setText((pageIndex + 1) + " / " + total);
    }
    @Override
    protected void onDestroy() {
        try {
            if (currentPage != null) currentPage.close();
            if (pdfRenderer != null) pdfRenderer.close();
            if (fileDescriptor != null) fileDescriptor.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        super.onDestroy();
    }
    private void configuracao_navegationbar_statusbar() {
        getWindow().setStatusBarColor(ContextCompat.getColor(getApplicationContext(), R.color.bg_pdf_view));
        getWindow().setNavigationBarColor(ContextCompat.getColor(getApplicationContext(),R.color.bg_pdf_view_control));
    }
    private void inicializacao() {
        btnNext = findViewById(R.id.btn_next);
        btnPrev = findViewById(R.id.btn_prev);
        pageIndicator = findViewById(R.id.page_indicator);
        pageInput = findViewById(R.id.page_input);
    }
}