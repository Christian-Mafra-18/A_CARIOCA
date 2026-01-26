package com.boss.analyticsacademy.utils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class Correios {

    private static final String URL_PRECO = "http://ws.correios.com.br/calculador/CalcPrecoPrazo.aspx";

    /**
     * Consulta o preço de envio via Correios.
     *
     * @param nCdServico Código do serviço (ex: "40010" SEDEX, "41106" PAC)
     * @param sCepOrigem CEP de origem
     * @param sCepDestino CEP de destino
     * @param nVlPeso Peso da encomenda em kg (ex: 1.0)
     * @param nCdFormato Formato da encomenda (1=Caixa/Pacote, 2=Rolo/Prisma, 3=Envelope)
     * @param nVlComprimento Comprimento em cm
     * @param nVlAltura Altura em cm
     * @param nVlLargura Largura em cm
     * @param nVlDiametro Diâmetro em cm (apenas para formato 2)
     * @return XML retornado pela API com preço e prazo
     */
    public String consultarPreco(
            String nCdServico,
            String sCepOrigem,
            String sCepDestino,
            double nVlPeso,
            int nCdFormato,
            double nVlComprimento,
            double nVlAltura,
            double nVlLargura,
            double nVlDiametro
    ) {
        try {
            String urlStr = URL_PRECO +
                    "?nCdEmpresa=&sDsSenha=" +
                    "&sCepOrigem=" + URLEncoder.encode(sCepOrigem, "UTF-8") +
                    "&sCepDestino=" + URLEncoder.encode(sCepDestino, "UTF-8") +
                    "&nVlPeso=" + nVlPeso +
                    "&nCdFormato=" + nCdFormato +
                    "&nVlComprimento=" + nVlComprimento +
                    "&nVlAltura=" + nVlAltura +
                    "&nVlLargura=" + nVlLargura +
                    "&nVlDiametro=" + nVlDiametro +
                    "&sCdMaoPropria=n" +
                    "&nVlValorDeclarado=0" +
                    "&sCdAvisoRecebimento=n" +
                    "&nCdServico=" + URLEncoder.encode(nCdServico, "UTF-8") +
                    "&StrRetorno=xml";

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            String inputLine;
            StringBuilder response = new StringBuilder();

            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();

            return response.toString();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


}