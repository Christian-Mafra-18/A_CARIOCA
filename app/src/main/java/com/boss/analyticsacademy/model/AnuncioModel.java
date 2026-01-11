package com.boss.analyticsacademy.model;


import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.google.firebase.database.DatabaseReference;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class AnuncioModel implements Serializable {
    private Double avaliacao;
    private String idAnuncio;
    private String estado;
    private String categoria;
    private String titulo;
    private String valorString;
    private long valorCentavos;    // Ex: 125000
    private String telefone;
    private String descricao;
    private List<String> fotos;
    private int estoque;
    private int descontoPercentual;
    private long valor_antigo;
    private int vendidos;
    private String marca;
    private int imagen;
    private String sku;
    private double peso;
    private Dimensoes dimensoes;
    private boolean ativo;
    private String dataCriacao;
    private String dataAtualizacao;
    private List<String> nomesFotos;

    // Construtor vazio (necessário para Firebase)
    public AnuncioModel() {
        DatabaseReference anuncioRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("meus_anuncios");
        setIdAnuncio(anuncioRef.push().getKey());
    }

    public void salvar(){
        String idUsuario = ConfiguracaoFirebase.getIdUsuario();
        DatabaseReference anuncioRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("meus_anuncios");

        anuncioRef.child(idUsuario)
                .child(getIdAnuncio())
                .setValue(this);

        salvarPublico();
    }

    public void salvarPublico(){

        DatabaseReference anuncioRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("anuncios");

        anuncioRef.child(getEstado())
                .child(getCategoria())
                .child(getIdAnuncio())
                .setValue(this);
    }

//    public List<StorageReference> getUrlsImagensStorage() {
//        // Se não houver ID do anúncio ou nomes de fotos, retorna uma lista vazia.
//        if (idAnuncio == null || idAnuncio.isEmpty() || nomesFotos == null || nomesFotos.isEmpty()) {
//            return new ArrayList<>();
//        }
//
//        List<StorageReference> urlsCompletas = new ArrayList<>();
//        StorageReference storageRef = FirebaseStorage.getInstance().getReference();
//
//        for (String nomeFoto : nomesFotos) {
//            StorageReference caminhoCompleto = storageRef.child("imagens")
//                    .child("anuncios")
//                    .child(idAnuncio)
//                    .child(nomeFoto);
//            urlsCompletas.add(caminhoCompleto);
//        }
//
//        return urlsCompletas;
//    }


    public Double getAvaliacao() {
        return avaliacao;
    }

    public void setAvaliacao(Double avaliacao) {
        this.avaliacao = avaliacao;
    }

    public void setValorString(String valorString) {
        this.valorString = valorString;
    }

    public long getValorCentavos() {
        return valorCentavos;
    }

    public void setValorCentavos(long valorCentavos) {
        this.valorCentavos = valorCentavos;
    }

    public int getDescontoPercentual() {
        return descontoPercentual;
    }

    public int getDscontoPercentual() {return descontoPercentual;}

    public void setDescontoPercentual(int descontoPercentual) {this.descontoPercentual = descontoPercentual;}

    public long getValor_antigo() {return valor_antigo;}

    public void setValor_antigo(long valor_antigo) {this.valor_antigo = valor_antigo;}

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

    public int getImagen() {
        return imagen;
    }
    public void setImagen(int imagen) {
        this.imagen = imagen;
    }
    public List<String> getNomesFotos() {
        return nomesFotos;
    }
    public void setNomesFotos(List<String> nomesFotos) {
        this.nomesFotos = nomesFotos;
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

    // 🔥 SET VALOR (CORRETO E SEGURO)
    public void setValor(String valorFormatado, long novoValorCentavos) {

        long valorAntigo = this.valorCentavos;

        // Atualiza valores
        this.valorCentavos = novoValorCentavos;
        this.valorString = valorFormatado;

        // 🔹 Calcula desconto
        if (valorAntigo > 0 && novoValorCentavos < valorAntigo) {

            double percentual =
                    ((double) (valorAntigo - novoValorCentavos) / valorAntigo) * 100;

            this.descontoPercentual = (int) Math.round(percentual);
            this.valor_antigo = valorAntigo;

        } else {
            this.descontoPercentual = 0;
            this.valor_antigo = 0;
        }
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
