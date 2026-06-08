package com.barbearia.controller;

import com.barbearia.dao.FuncionarioDAO;
import com.barbearia.exception.DAOException;
import com.barbearia.exception.ValidacaoException;
import com.barbearia.model.Funcionario;
import com.barbearia.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class FuncionariosController implements Initializable {

    @FXML private TextField fieldCodigo, fieldNome, fieldCargo, fieldTelefone, fieldEmail, fieldPesquisa;
    @FXML private TableView<Funcionario> tableFuncionarios;
    @FXML private TableColumn<Funcionario,Integer> colId;
    @FXML private TableColumn<Funcionario,String>  colCodigo, colNome, colCargo, colTel, colEmail;

    private final FuncionarioDAO dao = new FuncionarioDAO();
    private Funcionario selecionado = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId    .setCellValueFactory(new PropertyValueFactory<>("id"));
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colNome  .setCellValueFactory(new PropertyValueFactory<>("nome"));
        colCargo .setCellValueFactory(new PropertyValueFactory<>("cargo"));
        colTel   .setCellValueFactory(new PropertyValueFactory<>("telefone"));
        colEmail .setCellValueFactory(new PropertyValueFactory<>("email"));
        tableFuncionarios.getSelectionModel().selectedItemProperty().addListener(
            (obs, old, novo) -> { if (novo != null) preencherFormulario(novo); });
        carregarTabela(null);
    }

    @FXML private void handleSalvar() {
        try {
            Funcionario f = lerFormulario();
            if (selecionado == null) {
                dao.inserir(f);
                AlertUtil.info("Sucesso", "Funcionário inserido com sucesso!");
            } else {
                f.setId(selecionado.getId());
                dao.alterar(f);
                AlertUtil.info("Sucesso", "Funcionário alterado com sucesso!");
            }
            handleLimpar(); carregarTabela(null);
        } catch (ValidacaoException e) {
            AlertUtil.erro("Validação", e.getMessage());
        } catch (DAOException e) {
            AlertUtil.erro("Erro no banco", e.getMessage());
        }
    }

    @FXML private void handleExcluir() {
        if (selecionado == null) { AlertUtil.erro("Atenção", "Selecione um funcionário."); return; }
        if (!AlertUtil.confirmar("Excluir", "Excluir funcionário '" + selecionado.getNome() + "'?")) return;
        try {
            dao.excluir(selecionado.getId());
            AlertUtil.info("Sucesso", "Funcionário excluído.");
            handleLimpar(); carregarTabela(null);
        } catch (DAOException e) {
            AlertUtil.erro("Erro no banco", e.getMessage());
        }
    }

    @FXML private void handlePesquisar() { carregarTabela(fieldPesquisa.getText()); }
    @FXML private void handleTodos()     { fieldPesquisa.clear(); carregarTabela(null); }

    @FXML private void handleLimpar() {
        selecionado = null;
        fieldCodigo.clear(); fieldNome.clear(); fieldCargo.clear();
        fieldTelefone.clear(); fieldEmail.clear();
        tableFuncionarios.getSelectionModel().clearSelection();
    }

    private void carregarTabela(String filtro) {
        try {
            List<Funcionario> lista = (filtro == null || filtro.isBlank())
                ? dao.listarTodos() : dao.buscarPorNome(filtro);
            tableFuncionarios.setItems(FXCollections.observableArrayList(lista));
        } catch (DAOException e) {
            AlertUtil.erro("Erro", e.getMessage());
        }
    }

    private void preencherFormulario(Funcionario f) {
        selecionado = f;
        fieldCodigo  .setText(f.getCodigo());
        fieldNome    .setText(f.getNome());
        fieldCargo   .setText(f.getCargo());
        fieldTelefone.setText(f.getTelefone() != null ? f.getTelefone() : "");
        fieldEmail   .setText(f.getEmail()    != null ? f.getEmail()    : "");
    }

    private Funcionario lerFormulario() throws ValidacaoException {
        Funcionario f = new Funcionario();
        f.setCodigo(fieldCodigo.getText().trim());
        f.setNome(fieldNome.getText().trim());
        f.setCargo(fieldCargo.getText().trim());
        f.setTelefone(fieldTelefone.getText().trim());
        f.setEmail(fieldEmail.getText().trim());
        return f;
    }
}
