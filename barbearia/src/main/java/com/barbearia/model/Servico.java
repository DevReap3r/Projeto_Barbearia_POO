package com.barbearia.model;

public class Servico {
    private int id;
    private String codigo;
    private String nome;
    private String descricao;
    private double valor;
    private int duracao; // minutos

    public Servico() {}

    public Servico(int id, String codigo, String nome, String descricao, double valor, int duracao) {
        this.id = id; this.codigo = codigo; this.nome = nome;
        this.descricao = descricao; this.valor = valor; this.duracao = duracao;
    }

    // Getters e Setters
    public int    getId()        { return id; }
    public void   setId(int v)   { id = v; }
    public String getCodigo()    { return codigo; }
    public void   setCodigo(String v) { codigo = v; }
    public String getNome()      { return nome; }
    public void   setNome(String v)   { nome = v; }
    public String getDescricao() { return descricao; }
    public void   setDescricao(String v) { descricao = v; }
    public double getValor()     { return valor; }
    public void   setValor(double v)  { valor = v; }
    public int    getDuracao()   { return duracao; }
    public void   setDuracao(int v)   { duracao = v; }

    public String getValorFormatado() {
        return String.format("R$ %.2f", valor).replace(".", ",");
    }

    @Override public String toString() { return nome; }
}
