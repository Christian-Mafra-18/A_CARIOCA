package com.boss.analyticsacademy.historico;

import com.boss.analyticsacademy.model.HistoricoEvent;
import com.boss.analyticsacademy.utils.HistoricoUtil;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HistoricoManager {

    private static HistoricoManager instance;
    private final DatabaseReference databaseRef;

    private HistoricoManager() {
        // Inicializa a referência para o Realtime Database
        databaseRef = FirebaseDatabase.getInstance().getReference("historicos");
    }

    public static synchronized HistoricoManager getInstance() {
        if (instance == null) {
            instance = new HistoricoManager();
        }
        return instance;
    }

    /**
     * Método central para registrar eventos no Realtime Database.
     */
    public void registrarEvento(
            String tipoEvento,
            String usuarioId,
            String tipoUsuario,
            String referenciaId,
            String referenciaTipo,
            String tituloCustomizado,
            String descricaoCustomizada,
            Map<String, Object> dadosExtras,
            boolean visivelParaUsuario,
            String previousScreen,
            String entryPoint
    ) {
        // Cria um novo nó com ID único usando .push()
        DatabaseReference novoHistoricoRef = databaseRef
                .child(tipoUsuario.toLowerCase())
                .child(usuarioId)
                .push();

        String id = novoHistoricoRef.getKey();
        long timestamp = System.currentTimeMillis();
        String dataFormatada = HistoricoUtil.formatarDataParaUI(timestamp);

        // Dados de inteligência e contexto
        String sessionId = HistoricoUtil.getCurrentSessionId();
        String deviceModel = HistoricoUtil.getDeviceModel();
        String androidVersion = HistoricoUtil.getAndroidVersion();
        boolean isEmulator = HistoricoUtil.isEmulator();

        HistoricoEvent event = new HistoricoEvent(
                id,
                tipoEvento,
                usuarioId,
                tipoUsuario,
                referenciaId,
                referenciaTipo,
                tituloCustomizado != null ? tituloCustomizado : HistoricoUtil.gerarTituloPadrao(tipoEvento),
                descricaoCustomizada != null ? descricaoCustomizada : HistoricoUtil.gerarDescricaoPadrao(tipoEvento, referenciaId),
                dadosExtras,
                timestamp,
                dataFormatada,
                HistoricoUtil.getIpPlaceholder(), // IP placeholder conforme discutido
                "APP",
                visivelParaUsuario,
                "ATIVO",
                sessionId,
                deviceModel,
                androidVersion,
                isEmulator,
                null, // Latitude (futuro)
                null, // Longitude (futuro)
                previousScreen,
                entryPoint
        );

        // O Firebase Realtime Database já é assíncrono por padrão
        novoHistoricoRef.setValue(event);

        // Opcional: Criar um índice global por pedido para auditoria rápida
        if (referenciaId != null && "PEDIDO".equals(referenciaTipo)) {
            databaseRef.getParent().child("historicos_por_pedido")
                    .child(referenciaId)
                    .child(id)
                    .setValue(true);
        }
    }

    // --- Métodos de Conveniência ---

    public void registrarPedidoCriado(String idPedido, String idComprador, double valorTotal, int itens, String prevScreen, String entry) {
        Map<String, Object> extras = new HashMap<>();
        extras.put("valorTotal", valorTotal);
        extras.put("itens", itens);

        registrarEvento(
                "PEDIDO_CRIADO",
                idComprador,
                "COMPRADOR",
                idPedido,
                "PEDIDO",
                "Pedido Realizado",
                null,
                extras,
                true,
                prevScreen,
                entry
        );
    }

    public void registrarAnuncioVisualizado(String idProd, String idComp, String nomeProd, String prevScreen, String entry) {
        Map<String, Object> extras = new HashMap<>();
        extras.put("nomeProduto", nomeProd);

        registrarEvento("ANUNCIO_VISUALIZADO", idComp, "COMPRADOR", idProd, "PRODUTO",
                "Produto Visualizado", "Você viu: " + nomeProd, extras, false, prevScreen, entry);
    }

    public void registrarProdutoEditado(String idProd, String idVend, List<String> campos, String prevScreen, String entry) {
        Map<String, Object> extras = new HashMap<>();
        extras.put("camposAlterados", campos);

        registrarEvento("PRODUTO_EDITADO", idVend, "VENDEDOR", idProd, "PRODUTO",
                "Produto Editado", null, extras, false, prevScreen, entry);
    }
}