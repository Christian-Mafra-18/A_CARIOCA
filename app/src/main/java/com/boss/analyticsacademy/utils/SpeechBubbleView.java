package com.boss.analyticsacademy.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class SpeechBubbleView extends View {

    private Paint fillPaint;
    private Paint strokePaint;
    private Path bubblePath;
    private RectF bubbleRect;

    private float cornerRadius = 20f;
    private float tailSize = 30f;
    private float strokeWidth = 3f;
    private boolean isTailLeft = true; // true para rabicho à esquerda, false para direita

    public SpeechBubbleView(Context context) {
        super(context);
        init();
    }

    public SpeechBubbleView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SpeechBubbleView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        // Configuração do Paint para o preenchimento (Fundo Branco)
        fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setColor(Color.WHITE);
        fillPaint.setStyle(Paint.Style.FILL);

        // Configuração do Paint para a borda (Borda Preta)
        strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        strokePaint.setColor(Color.BLACK);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(strokeWidth);

        bubblePath = new Path();
        bubbleRect = new RectF();
    }

    /**
     * Define se o rabicho deve apontar para a esquerda ou direita.
     * @param isLeft true para esquerda, false para direita.
     */
    public void setTailLeft(boolean isLeft) {
        this.isTailLeft = isLeft;
        invalidate(); // Redesenha a view
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        // Define a área do corpo principal do balão
        float left = isTailLeft ? tailSize : strokeWidth;
        float top = strokeWidth;
        float right = isTailLeft ? width - strokeWidth : width - tailSize;
        float bottom = height - strokeWidth;

        bubbleRect.set(left, top, right, bottom);

        // Limpa o Path para o novo desenho
        bubblePath.reset();

        // 1. Desenha o corpo principal do balão (Retângulo Arredondado)
        bubblePath.addRoundRect(bubbleRect, cornerRadius, cornerRadius, Path.Direction.CW);

        // 2. Desenha o Rabicho (Triângulo)
        float tailBaseY = height * 0.7f; // Posição vertical do rabicho (70% da altura)
        float tailTipY = tailBaseY + tailSize / 2;
        float tailTipX = isTailLeft ? strokeWidth : width - strokeWidth;

        if (isTailLeft) {
            // Rabicho à esquerda
            bubblePath.moveTo(left, tailBaseY); // Ponto de conexão com o corpo
            bubblePath.lineTo(tailTipX, tailTipY); // Ponta do rabicho
            bubblePath.lineTo(left, tailBaseY + tailSize); // Outro ponto de conexão
        } else {
            // Rabicho à direita
            bubblePath.moveTo(right, tailBaseY); // Ponto de conexão com o corpo
            bubblePath.lineTo(tailTipX, tailTipY); // Ponta do rabicho
            bubblePath.lineTo(right, tailBaseY + tailSize); // Outro ponto de conexão
        }

        // 3. Preenche e Desenha a Borda
        canvas.drawPath(bubblePath, fillPaint);
        canvas.drawPath(bubblePath, strokePaint);
    }
}