package com.boss.analyticsacademy.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ValidationUtils {

    /**
     * Valida um CPF. Esta é uma validação básica de formato e dígitos. Para produção,
     * considere uma validação mais robusta que inclua todos os dígitos verificadores.
     * @param cpf O CPF a ser validado.
     * @return true se o CPF for válido, false caso contrário.
     */
    public static boolean isValidCPF(String cpf) {
        if (cpf == null || cpf.length() != 11 || cpf.matches("(\\d)\\1{10}")) {
            return false;
        }
        try {
            Long.parseLong(cpf);
        } catch (NumberFormatException e) {
            return false;
        }

        // Implementação básica dos dígitos verificadores (apenas para exemplo)
        // Para uma validação completa, é necessário calcular os dois dígitos.
        // Exemplo simplificado: verifica se não são todos iguais e se tem 11 dígitos numéricos.
        Pattern pattern = Pattern.compile("(\\d{3})\\.?(\\d{3})\\.?(\\d{3})\\-?(\\d{2})");
        Matcher matcher = pattern.matcher(cpf);
        return matcher.matches();
    }

    /**
     * Valida um CNPJ. Esta é uma validação básica de formato e dígitos. Para produção,
     * considere uma validação mais robusta que inclua todos os dígitos verificadores.
     * @param cnpj O CNPJ a ser validado.
     * @return true se o CNPJ for válido, false caso contrário.
     */
    public static boolean isValidCNPJ(String cnpj) {
        if (cnpj == null || cnpj.length() != 14 || cnpj.matches("(\\d)\\1{13}")) {
            return false;
        }
        try {
            Long.parseLong(cnpj);
        } catch (NumberFormatException e) {
            return false;
        }

        // Exemplo simplificado: verifica se não são todos iguais e se tem 14 dígitos numéricos.
        Pattern pattern = Pattern.compile("(\\d{2})\\.?(\\d{3})\\.?(\\d{3})\\/?(\\d{4})\\-?(\\d{2})");
        Matcher matcher = pattern.matcher(cnpj);
        return matcher.matches();
    }

    /**
     * Valida um endereço de e-mail.
     * @param email O e-mail a ser validado.
     * @return true se o e-mail for válido, false caso contrário.
     */
    public static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    /**
     * Valida se uma string é vazia ou nula.
     * @param text A string a ser validada.
     * @return true se a string for vazia ou nula, false caso contrário.
     */
    public static boolean isEmpty(String text) {
        return text == null || text.trim().isEmpty();
    }
}