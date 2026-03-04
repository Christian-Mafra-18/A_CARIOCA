package com.boss.analyticsacademy;

public class ExpressionNormalizer {

    public static String normalize(String input) {

        String normalized = input
                .replace("×", "*")
                .replace("÷", "/")
                .replace("π", "pi")
                // Ans continua simbólico, Engine substitui pelo valor
                .replace("₁₀", "10^")
                .replace("²", "^2")

                // raiz enésima: xˣ√(y) → root(x,y)
                .replaceAll("([^\\s]+)ˣ√\\(([^)]+)\\)", "root($1,$2)")

                // raiz quadrada: √(y) → sqrt(y)
                .replaceAll("√\\(([^)]+)\\)", "sqrt($1)");

        // 🔒 Fecha parênteses automaticamente (log(, sin(, etc)
        normalized = closeParentheses(normalized);

        return normalized;
    }

    private static String closeParentheses(String expr) {
        int open = 0;
        int close = 0;

        for (char c : expr.toCharArray()) {
            if (c == '(') open++;
            if (c == ')') close++;
        }

        StringBuilder sb = new StringBuilder(expr);
        while (close < open) {
            sb.append(')');
            close++;
        }

        return sb.toString();
    }
}
