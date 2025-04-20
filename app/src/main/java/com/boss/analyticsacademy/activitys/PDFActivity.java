package com.boss.analyticsacademy.activitys;

import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GestureDetectorCompat;

import com.boss.analyticsacademy.R;
import com.github.chrisbanes.photoview.PhotoView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public class PDFActivity extends AppCompatActivity {

    private PhotoView pdfImageView;
    private PdfRenderer pdfRenderer;
    private PdfRenderer.Page currentPage;
    private ParcelFileDescriptor fileDescriptor;

    private int pageIndex = 0;
    private GestureDetectorCompat gestureDetector;
    private TextView pageIndicator;
    private EditText pageInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pdfactivity);

        pdfImageView = findViewById(R.id.pdf_image);
        pageIndicator = findViewById(R.id.page_indicator);
        pageInput = findViewById(R.id.page_input);

        try {
            openRenderer("cloretosinsoluveis.pdf");
            showPage(pageIndex);
        } catch (IOException e) {
            e.printStackTrace();
        }

        gestureDetector = new GestureDetectorCompat(this, new GestureDetector.SimpleOnGestureListener() {
            private static final int SWIPE_THRESHOLD = 100;
            private static final int SWIPE_VELOCITY_THRESHOLD = 100;

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                float diffX = e2.getX() - e1.getX();
                float diffY = e2.getY() - e1.getY();

                if (Math.abs(diffX) > Math.abs(diffY)) {
                    if (Math.abs(diffX) > SWIPE_THRESHOLD && Math.abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                        if (diffX > 0) {
                            showPreviousPage();
                        } else {
                            showNextPage();
                        }
                        return true;
                    }
                }
                return false;
            }
        });

        pdfImageView.setOnTouchListener((v, event) -> {
            gestureDetector.onTouchEvent(event);
            return false; // Permite que PhotoView continue a funcionar com zoom/pan
        });

        pageInput.setOnEditorActionListener((textView, i, keyEvent) -> {
            String input = pageInput.getText().toString();
            try {
                int targetPage = Integer.parseInt(input) - 1;
                if (targetPage >= 0 && targetPage < pdfRenderer.getPageCount()) {
                    pageIndex = targetPage;
                    showPage(pageIndex);
                } else {
                    Toast.makeText(this, "Página inválida", Toast.LENGTH_SHORT).show();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Número inválido", Toast.LENGTH_SHORT).show();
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
                currentPage.getWidth(), currentPage.getHeight(), Bitmap.Config.ARGB_8888);
        currentPage.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);

        pdfImageView.setImageBitmap(bitmap);
        updatePageIndicator();
    }

    private void updatePageIndicator() {
        pageIndicator.setText(String.format("Página %d de %d", pageIndex + 1, pdfRenderer.getPageCount()));
    }

    private void showNextPage() {
        if (pageIndex < pdfRenderer.getPageCount() - 1) {
            pageIndex++;
            showPage(pageIndex);
        }
    }

    private void showPreviousPage() {
        if (pageIndex > 0) {
            pageIndex--;
            showPage(pageIndex);
        }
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
}
