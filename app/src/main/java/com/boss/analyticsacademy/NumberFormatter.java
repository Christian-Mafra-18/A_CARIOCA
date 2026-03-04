package com.boss.analyticsacademy;

import com.boss.analyticsacademy.model.CalculationResult;
import com.boss.analyticsacademy.model.CalculatorViewModel;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public class NumberFormatter {

    public static CalculationResult format(
            double value,
            CalculatorViewModel.NotationMode mode,
            int fixedDecimals,
            int scientificDigits
    )

    {
        switch (mode) {
            case FIX:
                return formatFix(value, fixedDecimals);//, scientificDigits);

            case SCI:
                return formatScientific(value, scientificDigits);

            default:
                return formatNormal(value);
        }

    }

    // ---------- FIX ----------
    private static CalculationResult formatFix(
            double value,
            int fixedDecimals
//            int scientificDigits
    ) {
        BigDecimal bd = BigDecimal
                .valueOf(value)
                .setScale(fixedDecimals, RoundingMode.HALF_UP);

//        // Se ultrapassar 13 dígitos → SCI automático
//        if (needsScientific(bd)) {
//            return formatScientific(value, 13);//, scientificDigits);
//        }

        String display = bd.toPlainString();

        return new CalculationResult(
                false,
                display,
                null,
                display
        );
    }

    // ---------- SCI ----------
    private static CalculationResult formatScientific(double value, int decimals) {
//
//        // Em SCI: casas decimais = sigDigits - 1
//        int decimals = Math.max(significantDigits - 1, 0);

        String pattern = "%." + decimals + "e";
        String formatted = String.format(Locale.US, pattern, value);

        String[] parts = formatted.split("e");

        // Converte expoente para inteiro
        int exp = Integer.parseInt(parts[1]);

        // Formata expoente com 2 dígitos
        String exponent = String.format(Locale.US, "%02d", Math.abs(exp));

        // Reaplica sinal se negativo
        if (exp < 0) exponent = "-" + exponent;

        return new CalculationResult(
                false,
                parts[0],
                exponent,
                parts[0] + exponent
        );
    }

    // ---------- NORMAL ----------
    private static CalculationResult formatNormal(double v) {

        // Se for inteiro, remove .0
        if (v == Math.rint(v)) {
            String display = String.valueOf((long) v);
            return new CalculationResult(false, display, null, display);
        }

        // Caso contrário, mostra normalmente
        String display = Double.toString(v);
        return new CalculationResult(false, display, null, display);
    }

    // ---------- REGRA ---------- Cnoverter acima de 13 digitos para Sci
    private static boolean needsScientific(BigDecimal bd) {
        return bd.precision() > 13;
    }
}
