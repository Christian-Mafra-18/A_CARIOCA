package com.boss.analyticsacademy.utils;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import java.util.Arrays;
import java.util.List;

/**
 * Classe auxiliar para gerenciar a animação de "seta direcional" em um TextView.
 */
public class AnimationHelper {

    private final TextView textView;
    private final Handler handler;
    private boolean isRunning = false;
    private final long delayMillis = 200L; // Intervalo de tempo entre cada frame da animação

    // Sequência de estados da animação
    private final List<String> animationFrames = Arrays.asList(
            ">>>>   ", // Posição 1
            " >>>>  ", // Posição 2
            "  >>>> ", // Posição 3
            "   >>>>", // Posição 4
            "    >>>", // Posição 4
            "     >>", // Posição 4
            ">     >", // Posição 4
            ">>     ", // Posição 4
            ">>>    "  // Apagado (reinicia o ciclo)
    );

    private int currentFrameIndex = 0;

    private final Runnable runnable = new Runnable() {
        @Override
        public void run() {
            if (!isRunning) return;

            // Atualiza o texto do TextView com o frame atual
            textView.setText(animationFrames.get(currentFrameIndex));

            // Avança para o próximo frame
            currentFrameIndex = (currentFrameIndex + 1) % animationFrames.size();

            // Agenda a próxima execução
            handler.postDelayed(this, delayMillis);
        }
    };

    public AnimationHelper(TextView textView) {
        this.textView = textView;
        // Garante que o Handler use o Looper da thread principal (UI thread)
        this.handler = new Handler(Looper.getMainLooper());
    }

    /**
     * Inicia a animação.
     */
    public void startAnimation() {
        if (isRunning) return;
        isRunning = true;
        currentFrameIndex = 0; // Garante que a animação comece do início
        handler.post(runnable);
    }

    /**
     * Para a animação e limpa o TextView.
     */
    public void stopAnimation() {
        isRunning = false;
        handler.removeCallbacks(runnable);
        textView.setText(""); // Opcional: limpa o texto ao parar
    }


}
