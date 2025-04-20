package com.boss.analyticsacademy.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProdutoModel {
    private String id;
    private String nome;
    private String descricao;
    private String categoria;
    private double preco;
    private int estoque;
    private String marca;
    private List<String> imagens;
    private String sku;
    private double peso;
    private Dimensoes dimensoes;
    private boolean ativo;
    private String dataCriacao;
    private String dataAtualizacao;

    // Construtor vazio (necessário para Firebase)
    public ProdutoModel() {}

    // Construtor completo
    public ProdutoModel(String id, String nome, String descricao, String categoria, double preco, int estoque,
                   String marca, List<String> imagens, String sku, double peso, Dimensoes dimensoes,
                   boolean ativo, String dataCriacao, String dataAtualizacao) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.categoria = categoria;
        this.preco = preco;
        this.estoque = estoque;
        this.marca = marca;
        this.imagens = imagens;
        this.sku = sku;
        this.peso = peso;
        this.dimensoes = dimensoes;
        this.ativo = ativo;
        this.dataCriacao = dataCriacao;
        this.dataAtualizacao = dataAtualizacao;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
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

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }

    public int getEstoque() {
        return estoque;
    }

    public void setEstoque(int estoque) {
        this.estoque = estoque;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public List<String> getImagens() {
        return imagens;
    }

    public void setImagens(List<String> imagens) {
        this.imagens = imagens;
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

    // Método para salvar no Firebase Firestore
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("nome", nome);
        map.put("descricao", descricao);
        map.put("categoria", categoria);
        map.put("preco", preco);
        map.put("estoque", estoque);
        map.put("marca", marca);
        map.put("imagens", imagens);
        map.put("sku", sku);
        map.put("peso", peso);
        map.put("dimensoes", dimensoes != null ? dimensoes.toMap() : null);
        map.put("ativo", ativo);
        map.put("dataCriacao", dataCriacao);
        map.put("dataAtualizacao", dataAtualizacao);
        return map;
    }

    // Método estático opcional para reconstruir um Produto a partir do Firestore
    public static ProdutoModel fromMap(Map<String, Object> map) {
        ProdutoModel produto = new ProdutoModel();
        produto.setId((String) map.get("id"));
        produto.setNome((String) map.get("nome"));
        produto.setDescricao((String) map.get("descricao"));
        produto.setCategoria((String) map.get("categoria"));
        produto.setPreco((Double) map.get("preco"));
        produto.setEstoque(((Long) map.get("estoque")).intValue()); // Firestore salva int como Long
        produto.setMarca((String) map.get("marca"));
        produto.setImagens((List<String>) map.get("imagens"));
        produto.setSku((String) map.get("sku"));
        produto.setPeso((Double) map.get("peso"));

        Map<String, Object> dimMap = (Map<String, Object>) map.get("dimensoes");
        if (dimMap != null) {
            produto.setDimensoes(Dimensoes.fromMap(dimMap));
        }

        produto.setAtivo((Boolean) map.get("ativo"));
        produto.setDataCriacao((String) map.get("dataCriacao"));
        produto.setDataAtualizacao((String) map.get("dataAtualizacao"));
        return produto;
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
