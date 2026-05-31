package com.boss.analyticsacademy.model;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

public class VendedorModel implements Serializable {

    // 1. Informações Básicas e Pessoais
    private String idUsuario;
    private String nomeCompleto;
    private String cpf;
    private String dataNascimento;
    private String sexo;
    private String telefoneWhatsapp;

    // 2. Endereço
    private String cep;
    private String rua;
    private String numero;
    private String complemento;
    private String bairro;
    private String pais = "Brasil";

    // 3. Dados da Loja
    private String nomeLoja;
    private String slugLoja;
    private String descricaoLoja;
    private String urlLogo;
    private String urlBannerLoja;
    private String categoriaPrincipal;
    private List<String> subcategorias;
    private String politicaTroca = "Política padrão: 7 dias para devolução por arrependimento.";
    private String politicaCancelamento = "Cancelamento gratuito antes do envio do produto.";
    private String prazoEnvio; // Ex: "24h", "48h"
    private String horarioAtendimento;

    // 4. Tipo de Vendedor e Dados Específicos
    private boolean isPessoaJuridica;

    // Dados PJ
    private String razaoSocial;
    private String nomeFantasia;
    private String cnpj;
    private String inscricaoEstadual;
    private String inscricaoMunicipal;
    private String cnaePrincipal;
    private String regimeTributario;
    private String dataAbertura;
    private String enderecoComercial;
    private String telefoneComercial;
    private String emailComercial;

    // Responsável Legal (PJ)
    private String nomeSocioResponsavel;
    private String cpfSocio;
    private double participacaoSocietaria;

    // 5. Dados Bancários
    private String tipoConta; // Corrente/Poupança
    private String banco;
    private String agencia;
    private String conta;
    private String digitoConta;
    private String titularConta;
    private String cpfCnpjTitular;
    private String chavePix;
    private String metodoPreferidoSaque;

    // 6. Segurança e Metadados
    private String ipCadastro;
    private long dataCadastro;
    private String dispositivo;
    private Map<String, Double> geolocalizacao;
    private boolean consentimentoTermos;
    private String versaoTermos;

    // 7. Status e Controle
    private String status; // pendente, documentacao_pendente, em_analise, aprovado, rejeitado, suspenso

    // 8. Operacional
    private String prazoMedioEnvio;
    private List<String> transportadorasAceitas;
    private boolean aceitaRetirada;
    private double freteGratisAcimaDe;
    private String diasUteisOperacao;

    // 9. URLs de Documentos (Storage)
    private String urlFotoDocumento;
    private String urlSelfieVerificacao;
    private String urlComprovanteResidencia;
    private String urlSelfieComDocumento; // Para PF
    private String urlDocumentoSocio; // Para PJ

    public VendedorModel() {
        // Construtor vazio para Firebase
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public void setNomeCompleto(String nomeCompleto) {
        this.nomeCompleto = nomeCompleto;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(String dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getTelefoneWhatsapp() {
        return telefoneWhatsapp;
    }

    public void setTelefoneWhatsapp(String telefoneWhatsapp) {
        this.telefoneWhatsapp = telefoneWhatsapp;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public String getRua() {
        return rua;
    }

    public void setRua(String rua) {
        this.rua = rua;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getComplemento() {
        return complemento;
    }

    public void setComplemento(String complemento) {
        this.complemento = complemento;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getNomeLoja() {
        return nomeLoja;
    }

    public void setNomeLoja(String nomeLoja) {
        this.nomeLoja = nomeLoja;
    }

    public String getSlugLoja() {
        return slugLoja;
    }

    public void setSlugLoja(String slugLoja) {
        this.slugLoja = slugLoja;
    }

    public String getDescricaoLoja() {
        return descricaoLoja;
    }

    public void setDescricaoLoja(String descricaoLoja) {
        this.descricaoLoja = descricaoLoja;
    }

    public String getUrlLogo() {
        return urlLogo;
    }

    public void setUrlLogo(String urlLogo) {
        this.urlLogo = urlLogo;
    }

    public String getUrlBannerLoja() {
        return urlBannerLoja;
    }

    public void setUrlBannerLoja(String urlBannerLoja) {
        this.urlBannerLoja = urlBannerLoja;
    }

    public String getCategoriaPrincipal() {
        return categoriaPrincipal;
    }

    public void setCategoriaPrincipal(String categoriaPrincipal) {
        this.categoriaPrincipal = categoriaPrincipal;
    }

    public List<String> getSubcategorias() {
        return subcategorias;
    }

    public void setSubcategorias(List<String> subcategorias) {
        this.subcategorias = subcategorias;
    }

    public String getPoliticaTroca() {
        return politicaTroca;
    }

    public void setPoliticaTroca(String politicaTroca) {
        this.politicaTroca = politicaTroca;
    }

    public String getPoliticaCancelamento() {
        return politicaCancelamento;
    }

    public void setPoliticaCancelamento(String politicaCancelamento) {
        this.politicaCancelamento = politicaCancelamento;
    }

    public String getPrazoEnvio() {
        return prazoEnvio;
    }

    public void setPrazoEnvio(String prazoEnvio) {
        this.prazoEnvio = prazoEnvio;
    }

    public String getHorarioAtendimento() {
        return horarioAtendimento;
    }

    public void setHorarioAtendimento(String horarioAtendimento) {
        this.horarioAtendimento = horarioAtendimento;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public String getNomeFantasia() {
        return nomeFantasia;
    }

    public void setNomeFantasia(String nomeFantasia) {
        this.nomeFantasia = nomeFantasia;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getInscricaoEstadual() {
        return inscricaoEstadual;
    }

    public void setInscricaoEstadual(String inscricaoEstadual) {
        this.inscricaoEstadual = inscricaoEstadual;
    }

    public String getInscricaoMunicipal() {
        return inscricaoMunicipal;
    }

    public void setInscricaoMunicipal(String inscricaoMunicipal) {
        this.inscricaoMunicipal = inscricaoMunicipal;
    }

    public String getCnaePrincipal() {
        return cnaePrincipal;
    }

    public void setCnaePrincipal(String cnaePrincipal) {
        this.cnaePrincipal = cnaePrincipal;
    }

    public String getRegimeTributario() {
        return regimeTributario;
    }

    public void setRegimeTributario(String regimeTributario) {
        this.regimeTributario = regimeTributario;
    }

    public String getDataAbertura() {
        return dataAbertura;
    }

    public void setDataAbertura(String dataAbertura) {
        this.dataAbertura = dataAbertura;
    }

    public String getEnderecoComercial() {
        return enderecoComercial;
    }

    public void setEnderecoComercial(String enderecoComercial) {
        this.enderecoComercial = enderecoComercial;
    }

    public String getTelefoneComercial() {
        return telefoneComercial;
    }

    public void setTelefoneComercial(String telefoneComercial) {
        this.telefoneComercial = telefoneComercial;
    }

    public String getEmailComercial() {
        return emailComercial;
    }

    public void setEmailComercial(String emailComercial) {
        this.emailComercial = emailComercial;
    }

    public String getNomeSocioResponsavel() {
        return nomeSocioResponsavel;
    }

    public void setNomeSocioResponsavel(String nomeSocioResponsavel) {
        this.nomeSocioResponsavel = nomeSocioResponsavel;
    }

    public String getCpfSocio() {
        return cpfSocio;
    }

    public void setCpfSocio(String cpfSocio) {
        this.cpfSocio = cpfSocio;
    }

    public double getParticipacaoSocietaria() {
        return participacaoSocietaria;
    }

    public void setParticipacaoSocietaria(double participacaoSocietaria) {
        this.participacaoSocietaria = participacaoSocietaria;
    }

    public String getTipoConta() {
        return tipoConta;
    }

    public void setTipoConta(String tipoConta) {
        this.tipoConta = tipoConta;
    }

    public String getBanco() {
        return banco;
    }

    public void setBanco(String banco) {
        this.banco = banco;
    }

    public String getAgencia() {
        return agencia;
    }

    public void setAgencia(String agencia) {
        this.agencia = agencia;
    }

    public String getConta() {
        return conta;
    }

    public void setConta(String conta) {
        this.conta = conta;
    }

    public String getDigitoConta() {
        return digitoConta;
    }

    public void setDigitoConta(String digitoConta) {
        this.digitoConta = digitoConta;
    }

    public String getTitularConta() {
        return titularConta;
    }

    public void setTitularConta(String titularConta) {
        this.titularConta = titularConta;
    }

    public String getCpfCnpjTitular() {
        return cpfCnpjTitular;
    }

    public void setCpfCnpjTitular(String cpfCnpjTitular) {
        this.cpfCnpjTitular = cpfCnpjTitular;
    }

    public String getChavePix() {
        return chavePix;
    }

    public void setChavePix(String chavePix) {
        this.chavePix = chavePix;
    }

    public String getMetodoPreferidoSaque() {
        return metodoPreferidoSaque;
    }

    public void setMetodoPreferidoSaque(String metodoPreferidoSaque) {
        this.metodoPreferidoSaque = metodoPreferidoSaque;
    }

    public String getIpCadastro() {
        return ipCadastro;
    }

    public void setIpCadastro(String ipCadastro) {
        this.ipCadastro = ipCadastro;
    }

    public long getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(long dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public String getDispositivo() {
        return dispositivo;
    }

    public void setDispositivo(String dispositivo) {
        this.dispositivo = dispositivo;
    }

    public Map<String, Double> getGeolocalizacao() {
        return geolocalizacao;
    }

    public void setGeolocalizacao(Map<String, Double> geolocalizacao) {
        this.geolocalizacao = geolocalizacao;
    }

    public boolean isConsentimentoTermos() {
        return consentimentoTermos;
    }

    public void setConsentimentoTermos(boolean consentimentoTermos) {
        this.consentimentoTermos = consentimentoTermos;
    }

    public String getVersaoTermos() {
        return versaoTermos;
    }

    public void setVersaoTermos(String versaoTermos) {
        this.versaoTermos = versaoTermos;
    }

    public String getPrazoMedioEnvio() {
        return prazoMedioEnvio;
    }

    public void setPrazoMedioEnvio(String prazoMedioEnvio) {
        this.prazoMedioEnvio = prazoMedioEnvio;
    }

    public List<String> getTransportadorasAceitas() {
        return transportadorasAceitas;
    }

    public void setTransportadorasAceitas(List<String> transportadorasAceitas) {
        this.transportadorasAceitas = transportadorasAceitas;
    }

    public boolean isAceitaRetirada() {
        return aceitaRetirada;
    }

    public void setAceitaRetirada(boolean aceitaRetirada) {
        this.aceitaRetirada = aceitaRetirada;
    }

    public double getFreteGratisAcimaDe() {
        return freteGratisAcimaDe;
    }

    public void setFreteGratisAcimaDe(double freteGratisAcimaDe) {
        this.freteGratisAcimaDe = freteGratisAcimaDe;
    }

    public String getDiasUteisOperacao() {
        return diasUteisOperacao;
    }

    public void setDiasUteisOperacao(String diasUteisOperacao) {
        this.diasUteisOperacao = diasUteisOperacao;
    }

    public String getUrlFotoDocumento() {
        return urlFotoDocumento;
    }

    public void setUrlFotoDocumento(String urlFotoDocumento) {
        this.urlFotoDocumento = urlFotoDocumento;
    }

    public String getUrlSelfieVerificacao() {
        return urlSelfieVerificacao;
    }

    public void setUrlSelfieVerificacao(String urlSelfieVerificacao) {
        this.urlSelfieVerificacao = urlSelfieVerificacao;
    }

    public String getUrlComprovanteResidencia() {
        return urlComprovanteResidencia;
    }

    public void setUrlComprovanteResidencia(String urlComprovanteResidencia) {
        this.urlComprovanteResidencia = urlComprovanteResidencia;
    }

    public String getUrlSelfieComDocumento() {
        return urlSelfieComDocumento;
    }

    public void setUrlSelfieComDocumento(String urlSelfieComDocumento) {
        this.urlSelfieComDocumento = urlSelfieComDocumento;
    }

    public String getUrlDocumentoSocio() {
        return urlDocumentoSocio;
    }

    public void setUrlDocumentoSocio(String urlDocumentoSocio) {
        this.urlDocumentoSocio = urlDocumentoSocio;
    }

    public String getIdUsuario() { return idUsuario; }
    public void setIdUsuario(String idUsuario) { this.idUsuario = idUsuario; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isPessoaJuridica() { return isPessoaJuridica; }
    public void setPessoaJuridica(boolean pessoaJuridica) { isPessoaJuridica = pessoaJuridica; }

}