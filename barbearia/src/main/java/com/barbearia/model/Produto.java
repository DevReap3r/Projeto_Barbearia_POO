package com.barbearia.model;

/** Produto de revenda (estoque interno) – armazenado APENAS em coleção, sem banco */
public class Produto {
    private int    id;
    private String nome;
    private String marca;
    private String categoria;
    private double preco;
    private int    quantidade;

    public Produto() {}

    public Produto(int id, String nome, String marca, String categoria, double preco, int quantidade) {
        this.id = id; this.nome = nome; this.marca = marca;
        this.categoria = categoria; this.preco = preco; this.quantidade = quantidade;
    }

    public int    getId()            { return id; }
    public void   setId(int v)       { id = v; }
    public String getNome()          { return nome; }
    public void   setNome(String v)  { nome = v; }
    public String getMarca()         { return marca; }
    public void   setMarca(String v) { marca = v; }
    public String getCategoria()     { return categoria; }
    public void   setCategoria(String v) { categoria = v; }
    public double getPreco()         { return preco; }
    public void   setPreco(double v) { preco = v; }
    public int    getQuantidade()    { return quantidade; }
    public void   setQuantidade(int v) { quantidade = v; }

    public String getPrecoFormatado() {
        return String.format("R$ %.2f", preco).replace(".", ",");
    }
}
