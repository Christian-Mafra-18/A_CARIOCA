package com.boss.analyticsacademy.model;


import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.google.firebase.database.DatabaseReference;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class AnuncioModel implements Serializable {
    // 1. Identificação do Produto
    private String idVendedor;
    private String idAnuncio;
    private String sku;

    // 2. Informações Básicas
    private String titulo;
    private String descricao;
    private String categoria;
    private String marca;
    private String estado;

    // 3. Preço e Comercial
    private long valorCentavos;
    private String valorString;
    private long valorCentavosAntigo;
    private String valorStringAntigo;
    private int descontoPercentual;

    private List<String> cupons;

    // 4. Estoque e Vendas
    private int estoque;
    private int vendidos;

    // 5. Avaliação
    private Double avaliacao;

    // 6. Mídia (Imagens)
    private List<String> fotos;
    private int imagen;

    // 7. Logística
    private double peso;
    private Dimensoes dimensoes;

    // 8. Contato
    private String telefone;

    // 9. Status
    private boolean ativo;

    // 10. Datas
    private String dataCriacao;
    private String dataAtualizacao;

    // Construtor vazio (necessário para Firebase)
    public AnuncioModel() {
        DatabaseReference anuncioRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("meus_anuncios");
        setIdAnuncio(anuncioRef.push().getKey());
    }

    public void salvar(){

        // Salvar meus_anuncios
        String idUsuario = ConfiguracaoFirebase.getIdUsuario();
        DatabaseReference anuncioRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("meus_anuncios");

        setIdVendedor(idUsuario);

        anuncioRef.child(idUsuario)
                .child(getIdAnuncio())
                .setValue(this);

        //Salvar Publico
        salvarPublico();

        //Indicies
        salvarIndicePorVendedor();
        salvarIndicePorCategoria();
    }

    private void salvarIndicePorCategoria() {

        if (getIdVendedor() == null || getCategoria() == null || getIdAnuncio() == null) return;

        DatabaseReference ref = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("indice_anuncios_por_vendedor_categoria")
                .child(getIdVendedor())
                .child(getCategoria())
                .child(getIdAnuncio());

        ref.setValue(true);
    }

    private void salvarIndicePorVendedor() {

        if (getIdVendedor() == null || getIdAnuncio() == null) return;

        DatabaseReference ref = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("indice_anuncios_por_vendedor")
                .child(getIdVendedor())
                .child(getIdAnuncio());

        ref.setValue(true);
    }

    public void salvarPublico(){

        DatabaseReference db = ConfiguracaoFirebase.getFirebaseDatabase();

        // 🔹 Estrutura principal (para listagens por categoria)
        db.child("anuncios")
                .child(getEstado())
                .child(getCategoria())
                .child(getIdAnuncio())
                .setValue(this);

        // 🔹 Estrutura otimizada (lookup direto por ID)
        db.child("anuncios_detalhe")
                .child(getIdAnuncio())
                .setValue(this);
    }


    public String getIdVendedor() {
        return idVendedor;
    }

    public void setIdVendedor(String idVendedor) {
        this.idVendedor = idVendedor;
    }

    public int getImagen() {
        return imagen;
    }

    public void setImagen(int imagen) {
        this.imagen = imagen;
    }

    public void setValorString(String valorString) {
        this.valorString = valorString;
    }

    public long getValorCentavos() {
        return valorCentavos;
    }

    public Double getAvaliacao() {
        return avaliacao;
    }

    public void setAvaliacao(Double avaliacao) {
        this.avaliacao = avaliacao;
    }

    public void setValorCentavos(long valorCentavos) {
        this.valorCentavos = valorCentavos;
    }

    public int getDescontoPercentual() {
        return descontoPercentual;
    }

    public int getDscontoPercentual() {return descontoPercentual;}

    public void setDescontoPercentual(int descontoPercentual) {this.descontoPercentual = descontoPercentual;}

    public long getValorCentavosAntigo() {return valorCentavosAntigo;}

    public void setValorCentavosAntigo(long valorCentavosAntigo) {this.valorCentavosAntigo = valorCentavosAntigo;}

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public List<String> getFotos() {return fotos;}

    public void setFotos(List<String> fotos) {
        this.fotos = fotos;
    }

    public String getIdAnuncio() {
        return idAnuncio;
    }

    public void setIdAnuncio(String idAnuncio) {
        this.idAnuncio = idAnuncio;
    }

    public String getNome() {
        return titulo;
    }

    public void setNome(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getValorString() {
        return valorString;
    }

    public void setValor(String valorFormatado, long novoValorCentavos) {

        //Novo valor Antigo
        setValorCentavosAntigo(this.valorCentavos);
        setValorStringAntigo(this.valorString);

        // Atualiza valores
        this.valorCentavos = novoValorCentavos;
        this.valorString = valorFormatado;

        // 🔹 Calcula desconto
        if (getValorCentavosAntigo() > 0 && novoValorCentavos < getValorCentavosAntigo()) {

            double percentual =
                    ((double) (getValorCentavosAntigo() - novoValorCentavos) / getValorCentavosAntigo()) * 100;

            this.descontoPercentual = (int) Math.round(percentual);
            this.valorCentavosAntigo = getValorCentavosAntigo();

        } else {
            this.descontoPercentual = 0;
            this.valorCentavosAntigo = 0;
        }
    }


    public List<String> getCupons() {
        return cupons;
    }

    public void setCupons(List<String> cupons) {
        this.cupons = cupons;
    }

    public int getEstoque() {
        return estoque;
    }

    public void setEstoque(int estoque) {
        this.estoque = estoque;
    }

    public int getVendidos() {
        return vendidos;
    }

    public void setVendidos(int vendidos) {
        this.vendidos = vendidos;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public List<String> getImagens() {

        return fotos;
    }

    public void setImagens(List<String> imagens) {
        this.fotos = imagens;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public Dimensoes getDimensoes() {
        return dimensoes;
    }

    public void setDimensoes(Dimensoes dimensoes) {
        this.dimensoes = dimensoes;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public String getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(String dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public String getDataAtualizacao() {
        return dataAtualizacao;
    }

    public void setDataAtualizacao(String dataAtualizacao) {
        this.dataAtualizacao = dataAtualizacao;
    }

    public String getValorStringAntigo() {
        return valorStringAntigo;
    }

    public void setValorStringAntigo(String valorStringAntigo) {
        this.valorStringAntigo = valorStringAntigo;
    }

    public static class Dimensoes {
        private double largura;
        private double altura;
        private double profundidade;

        public Dimensoes() {}

        public Dimensoes(double largura, double altura, double profundidade) {
            this.largura = largura;
            this.altura = altura;
            this.profundidade = profundidade;
        }

        public Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            map.put("largura", largura);
            map.put("altura", altura);
            map.put("profundidade", profundidade);
            return map;
        }

        public static Dimensoes fromMap(Map<String, Object> map) {
            return new Dimensoes(
                    (Double) map.get("largura"),
                    (Double) map.get("altura"),
                    (Double) map.get("profundidade")
            );
        }

        public double getLargura() {
            return largura;
        }

        public void setLargura(double largura) {
            this.largura = largura;
        }

        public double getAltura() {
            return altura;
        }

        public void setAltura(double altura) {
            this.altura = altura;
        }


        public double getProfundidade() {
            return profundidade;
        }

        public void setProfundidade(double profundidade) {
            this.profundidade = profundidade;
        }


    }
}
