package com.barbearia.model;

public class Reserva {
    private int id;
    private Cliente cliente;
    private Funcionario funcionario;
    private Servico servico;
    private String dataReserva;   // YYYY-MM-DD
    private String horaReserva;   // HH:MM
    private String status;
    private String observacao;

    public Reserva() {}

    public int         getId()            { return id; }
    public void        setId(int v)       { id = v; }
    public Cliente     getCliente()       { return cliente; }
    public void        setCliente(Cliente v)         { cliente = v; }
    public Funcionario getFuncionario()   { return funcionario; }
    public void        setFuncionario(Funcionario v) { funcionario = v; }
    public Servico     getServico()       { return servico; }
    public void        setServico(Servico v)         { servico = v; }
    public String      getDataReserva()   { return dataReserva; }
    public void        setDataReserva(String v)      { dataReserva = v; }
    public String      getHoraReserva()   { return horaReserva; }
    public void        setHoraReserva(String v)      { horaReserva = v; }
    public String      getStatus()        { return status; }
    public void        setStatus(String v)           { status = v; }
    public String      getObservacao()    { return observacao; }
    public void        setObservacao(String v)       { observacao = v; }

    // Campos derivados para TableView
    public String getNomeCliente()      { return cliente != null     ? cliente.getNome()     : ""; }
    public String getNomeFuncionario()  { return funcionario != null ? funcionario.getNome() : ""; }
    public String getNomeServico()      { return servico != null     ? servico.getNome()     : ""; }
    public String getDataFormatada() {
        if (dataReserva == null || dataReserva.length() < 10) return dataReserva;
        String[] p = dataReserva.split("-");
        return p[2] + "/" + p[1] + "/" + p[0]; // DD/MM/YYYY
    }
}
