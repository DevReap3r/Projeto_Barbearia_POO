package com.barbearia.model;

public class Cliente {
    private int id;
    private String nome;
    private String telefone;
    private String email;
    private String cpf;
    private String dataNasc;

    public Cliente() {}

    public Cliente(int id, String nome, String telefone, String email, String cpf, String dataNasc) {
        this.id = id; this.nome = nome; this.telefone = telefone;
        this.email = email; this.cpf = cpf; this.dataNasc = dataNasc;
    }

    public int    getId()           { return id; }
    public void   setId(int v)      { id = v; }
    public String getNome()         { return nome; }
    public void   setNome(String v)      { nome = v; }
    public String getTelefone()     { return telefone; }
    public void   setTelefone(String v)  { telefone = v; }
    public String getEmail()        { return email; }
    public void   setEmail(String v)     { email = v; }
    public String getCpf()          { return cpf; }
    public void   setCpf(String v)       { cpf = v; }
    public String getDataNasc()     { return dataNasc; }
    public void   setDataNasc(String v)  { dataNasc = v; }

    @Override public String toString() { return nome; }
}
