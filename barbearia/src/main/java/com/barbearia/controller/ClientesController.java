package com.barbearia.controller;

import com.barbearia.dao.ClienteDAO;
import com.barbearia.exception.DAOException;
import com.barbearia.exception.ValidacaoException;
import com.barbearia.model.Cliente;
import com.barbearia.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class ClientesController implements Initializable {

    @FXML private TextField fieldNome, fieldTelefone, fieldEmail, fieldCpf, fieldPesquisa;
    @FXML private DatePicker fieldNasc;
    @FXML private TableView<Cliente> tableClientes;
    @FXML private TableColumn<Cliente,Integer> colId;
    @FXML private TableColumn<Cliente,String>  colNome, colTelefone, colEmail, colCpf, colNasc;

    private static final DateTimeFormatter FMT_DB   = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter FMT_EXIB = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ClienteDAO dao = new ClienteDAO();
    private Cliente selecionado = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId      .setCellValueFactory(new PropertyValueFactory<>("id"));
        colNome    .setCellValueFactory(new PropertyValueFactory<>("nome"));
        colTelefone.setCellValueFactory(new PropertyValueFactory<>("telefone"));
        colEmail   .setCellValueFactory(new PropertyValueFactory<>("email"));
        colCpf     .setCellValueFactory(new PropertyValueFactory<>("cpf"));
        colNasc    .setCellValueFactory(new PropertyValueFactory<>("dataNasc"));

        // Formato brasileiro no DatePicker
        fieldNasc.setConverter(new javafx.util.StringConverter<LocalDate>() {
            @Override public String toString(LocalDate d)   { return d != null ? d.format(FMT_EXIB) : ""; }
            @Override public LocalDate fromString(String s) {
                if (s == null || s.isBlank()) return null;
                try { return LocalDate.parse(s, FMT_EXIB); } catch (Exception e) { return null; }
            }
        });

        tableClientes.getSelectionModel().selectedItemProperty().addListener(
            (obs, old, novo) -> { if (novo != null) preencherFormulario(novo); });
        carregarTabela(null);
    }

    @FXML private void handleSalvar() {
        try {
            Cliente c = lerFormulario();
            if (selecionado == null) {
                dao.inserir(c);
                AlertUtil.info("Sucesso", "Cliente inserido com sucesso!");
            } else {
                c.setId(selecionado.getId());
                dao.alterar(c);
                AlertUtil.info("Sucesso", "Cliente alterado com sucesso!");
            }
            handleLimpar(); carregarTabela(null);
        } catch (ValidacaoException e) {
            AlertUtil.erro("Validação", e.getMessage());
        } catch (DAOException e) {
            AlertUtil.erro("Erro no banco", e.getMessage());
        }
    }

    @FXML private void handleExcluir() {
        if (selecionado == null) { AlertUtil.erro("Atenção", "Selecione um cliente."); return; }
        if (!AlertUtil.confirmar("Excluir", "Excluir cliente '" + selecionado.getNome() + "'?")) return;
        try {
            dao.excluir(selecionado.getId());
            AlertUtil.info("Sucesso", "Cliente excluído.");
            handleLimpar(); carregarTabela(null);
        } catch (DAOException e) {
            AlertUtil.erro("Erro no banco", e.getMessage());
        }
    }

    @FXML private void handlePesquisar() { carregarTabela(fieldPesquisa.getText()); }
    @FXML private void handleTodos()     { fieldPesquisa.clear(); carregarTabela(null); }

    @FXML private void handleLimpar() {
        selecionado = null;
        fieldNome.clear(); fieldTelefone.clear(); fieldEmail.clear();
        fieldCpf.clear(); fieldNasc.setValue(null);
        tableClientes.getSelectionModel().clearSelection();
    }

    private void carregarTabela(String filtro) {
        try {
            List<Cliente> lista = (filtro == null || filtro.isBlank())
                ? dao.listarTodos() : dao.buscarPorNome(filtro);
            tableClientes.setItems(FXCollections.observableArrayList(lista));
        } catch (DAOException e) {
            AlertUtil.erro("Erro", e.getMessage());
        }
    }

    private void preencherFormulario(Cliente c) {
        selecionado = c;
        fieldNome.setText(c.getNome());
        fieldTelefone.setText(c.getTelefone());
        fieldEmail.setText(c.getEmail() != null ? c.getEmail() : "");
        fieldCpf.setText(c.getCpf() != null ? c.getCpf() : "");
        if (c.getDataNasc() != null && !c.getDataNasc().isBlank()) {
            try { fieldNasc.setValue(LocalDate.parse(c.getDataNasc(), FMT_DB)); }
            catch (Exception e) { fieldNasc.setValue(null); }
        } else {
            fieldNasc.setValue(null);
        }
    }

    private Cliente lerFormulario() throws ValidacaoException {
        Cliente c = new Cliente();
        c.setNome(fieldNome.getText().trim());
        c.setTelefone(fieldTelefone.getText().trim());
        c.setEmail(fieldEmail.getText().trim());
        c.setCpf(fieldCpf.getText().trim());
        LocalDate nasc = fieldNasc.getValue();
        c.setDataNasc(nasc != null ? nasc.format(FMT_DB) : "");
        return c;
    }
}
