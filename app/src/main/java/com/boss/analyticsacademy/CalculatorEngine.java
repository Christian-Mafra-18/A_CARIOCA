package com.boss.analyticsacademy;

import com.boss.analyticsacademy.model.CalculationResult;
import com.boss.analyticsacademy.model.CalculatorViewModel;

import org.mariuszgromada.math.mxparser.Expression;
import org.mariuszgromada.math.mxparser.mXparser;

public class CalculatorEngine {

    public static CalculationResult evaluate(
            String expression,
            boolean isRad,
            CalculatorViewModel.NotationMode notationMode,
            int fixedDecimals,
            int scientificDigits,
            String lastAnswer
    )
    {
        try {
            // 1. Normalização
            String normalized = ExpressionNormalizer.normalize(expression);

            // 2. Substituição do Ans
            normalized = normalized.replace("Ans", lastAnswer);

            // 3. Ângulo
            if (isRad) {
                mXparser.setRadiansMode();
            } else {
                mXparser.setDegreesMode();
            }

            // 4. Avaliação
            Expression exp = new Expression(normalized);
            double value = exp.calculate();

            if (Double.isNaN(value) || Double.isInfinite(value)) {
                return error();
            }

            // 5. Formatação (correta)
            return NumberFormatter.format(
                    value,
                    notationMode,
                    fixedDecimals,
                    scientificDigits
            );


        } catch (Exception e) {
            return error();
        }
    }

    private static CalculationResult error() {
        return new CalculationResult(
                true,
                "Erro",
                null,
                ""
        );
    }
}
