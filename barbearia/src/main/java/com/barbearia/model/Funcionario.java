package com.barbearia.model;

public class Funcionario {
    private int id;
    private String codigo;
    private String nome;
    private String telefone;
    private String email;
    private String cargo;

    public Funcionario() {}

    public Funcionario(int id, String codigo, String nome, String telefone, String email, String cargo) {
        this.id = id; this.codigo = codigo; this.nome = nome;
        this.telefone = telefone; this.email = email; this.cargo = cargo;
    }

    public int    getId()          { return id; }
    public void   setId(int v)     { id = v; }
    public String getCodigo()      { return codigo; }
    public void   setCodigo(String v)   { codigo = v; }
    public String getNome()        { return nome; }
    public void   setNome(String v)     { nome = v; }
    public String getTelefone()    { return telefone; }
    public void   setTelefone(String v) { telefone = v; }
    public String getEmail()       { return email; }
    public void   setEmail(String v)    { email = v; }
    public String getCargo()       { return cargo; }
    public void   setCargo(String v)    { cargo = v; }

    @Override public String toString() { return codigo + " – " + nome; }
}
