package com.barbearia.controller;

import com.barbearia.dao.ServicoDAO;
import com.barbearia.exception.DAOException;
import com.barbearia.exception.ValidacaoException;
import com.barbearia.model.Servico;
import com.barbearia.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class ServicosController implements Initializable {

    @FXML private TextField fieldCodigo, fieldNome, fieldValor, fieldDuracao, fieldDescricao, fieldPesquisa;
    @FXML private TableView<Servico> tableServicos;
    @FXML private TableColumn<Servico,Integer> colId;
    @FXML private TableColumn<Servico,String>  colCodigo, colNome, colDescricao, colValor, colDuracao;

    private final ServicoDAO dao = new ServicoDAO();
    private Servico selecionado = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId      .setCellValueFactory(new PropertyValueFactory<>("id"));
        colCodigo  .setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colNome    .setCellValueFactory(new PropertyValueFactory<>("nome"));
        colDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colValor   .setCellValueFactory(new PropertyValueFactory<>("valorFormatado"));
        colDuracao .setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(data.getValue().getDuracao() + " min"));

        tableServicos.getSelectionModel().selectedItemProperty().addListener(
            (obs, old, novo) -> { if (novo != null) preencherFormulario(novo); });

        carregarTabela(null);
    }

    @FXML private void handleSalvar() {
        try {
            Servico s = lerFormulario();
            if (selecionado == null) {
                dao.inserir(s);
                AlertUtil.info("Sucesso", "Serviço inserido com sucesso!");
            } else {
                s.setId(selecionado.getId());
                dao.alterar(s);
                AlertUtil.info("Sucesso", "Serviço alterado com sucesso!");
            }
            handleLimpar();
            carregarTabela(null);
        } catch (ValidacaoException e) {
            AlertUtil.erro("Validação", e.getMessage());
        } catch (DAOException e) {
            AlertUtil.erro("Erro no banco", e.getMessage());
        }
    }

    @FXML private void handleExcluir() {
        if (selecionado == null) { AlertUtil.erro("Atenção", "Selecione um serviço na tabela."); return; }
        if (!AlertUtil.confirmar("Excluir", "Deseja excluir o serviço '" + selecionado.getNome() + "'?")) return;
        try {
            dao.excluir(selecionado.getId());
            AlertUtil.info("Sucesso", "Serviço excluído.");
            handleLimpar();
            carregarTabela(null);
        } catch (DAOException e) {
            AlertUtil.erro("Erro no banco", e.getMessage());
        }
    }

    @FXML private void handlePesquisar() {
        carregarTabela(fieldPesquisa.getText());
    }

    @FXML private void handleTodos() {
        fieldPesquisa.clear();
        carregarTabela(null);
    }

    @FXML private void handleLimpar() {
        selecionado = null;
        fieldCodigo.clear(); fieldNome.clear(); fieldValor.clear();
        fieldDuracao.clear(); fieldDescricao.clear();
        tableServicos.getSelectionModel().clearSelection();
    }

    private void carregarTabela(String filtro) {
        try {
            List<Servico> lista = (filtro == null || filtro.isBlank())
                ? dao.listarTodos() : dao.buscarPorNome(filtro);
            tableServicos.setItems(FXCollections.observableArrayList(lista));
        } catch (DAOException e) {
            AlertUtil.erro("Erro", e.getMessage());
        }
    }

    private void preencherFormulario(Servico s) {
        selecionado = s;
        fieldCodigo  .setText(s.getCodigo());
        fieldNome    .setText(s.getNome());
        fieldValor   .setText(String.format("%.2f", s.getValor()).replace(".", ","));
        fieldDuracao .setText(String.valueOf(s.getDuracao()));
        fieldDescricao.setText(s.getDescricao() != null ? s.getDescricao() : "");
    }

    private Servico lerFormulario() throws ValidacaoException {
        Servico s = new Servico();
        s.setCodigo(fieldCodigo.getText().trim());
        s.setNome(fieldNome.getText().trim());
        s.setDescricao(fieldDescricao.getText().trim());
        try {
            s.setValor(Double.parseDouble(fieldValor.getText().replace(",", ".")));
        } catch (NumberFormatException e) {
            throw new ValidacaoException("Valor", "deve ser um número válido");
        }
        try {
            s.setDuracao(Integer.parseInt(fieldDuracao.getText().trim()));
        } catch (NumberFormatException e) {
            throw new ValidacaoException("Duração", "deve ser um número inteiro");
        }
        return s;
    }
}
