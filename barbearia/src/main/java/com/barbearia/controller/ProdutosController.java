package com.barbearia.controller;

import com.barbearia.exception.ValidacaoException;
import com.barbearia.model.Produto;
import com.barbearia.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class ProdutosController implements Initializable {

    @FXML private TextField fieldNome, fieldMarca, fieldCategoria, fieldPreco, fieldQtd, fieldPesquisa;
    @FXML private TableView<Produto> tableProdutos;
    @FXML private TableColumn<Produto,Integer> colId, colQtd;
    @FXML private TableColumn<Produto,String>  colNome, colMarca, colCategoria, colPreco;

    // ── Coleção principal (sem banco) ────────────────────────
    private final List<Produto> colecao = new ArrayList<>();
    private int proximoId = 1;
    private Produto selecionado = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId       .setCellValueFactory(new PropertyValueFactory<>("id"));
        colNome     .setCellValueFactory(new PropertyValueFactory<>("nome"));
        colMarca    .setCellValueFactory(new PropertyValueFactory<>("marca"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colPreco    .setCellValueFactory(new PropertyValueFactory<>("precoFormatado"));
        colQtd      .setCellValueFactory(new PropertyValueFactory<>("quantidade"));

        // Dados iniciais de exemplo
        colecao.add(new Produto(proximoId++, "Shampoo Anticaspa",   "Clear",      "Shampoo",     25.90, 10));
        colecao.add(new Produto(proximoId++, "Óleo para Barba",     "Barba&Cia",  "Tratamento",  39.90,  5));
        colecao.add(new Produto(proximoId++, "Pomada Modeladora",   "Loreal",     "Modelador",   29.90,  8));
        colecao.add(new Produto(proximoId++, "Condicionador",       "Pantene",    "Condicionador",22.50, 6));
        colecao.add(new Produto(proximoId++, "Gel Fixador Forte",   "Tresemmé",   "Fixador",     18.00, 12));

        tableServicos();
        tableProdutos.getSelectionModel().selectedItemProperty().addListener(
            (obs, old, novo) -> { if (novo != null) preencherFormulario(novo); });
        atualizar(colecao);
    }

    @FXML private void handleSalvar() {
        try {
            Produto p = lerFormulario();
            if (selecionado == null) {
                p.setId(proximoId++);
                colecao.add(p);
                AlertUtil.info("Sucesso", "Produto adicionado à coleção!");
            } else {
                p.setId(selecionado.getId());
                int idx = colecao.indexOf(selecionado);
                colecao.set(idx, p);
                AlertUtil.info("Sucesso", "Produto alterado na coleção!");
            }
            handleLimpar();
            atualizar(colecao);
        } catch (ValidacaoException e) {
            AlertUtil.erro("Validação", e.getMessage());
        }
    }

    @FXML private void handleExcluir() {
        if (selecionado == null) { AlertUtil.erro("Atenção", "Selecione um produto."); return; }
        if (!AlertUtil.confirmar("Excluir", "Excluir produto '" + selecionado.getNome() + "'?")) return;
        colecao.remove(selecionado);
        handleLimpar();
        atualizar(colecao);
    }

    @FXML private void handlePesquisar() {
        String filtro = fieldPesquisa.getText().toLowerCase().trim();
        if (filtro.isBlank()) { atualizar(colecao); return; }
        List<Produto> filtrado = colecao.stream()
            .filter(p -> p.getNome().toLowerCase().contains(filtro)
                      || p.getMarca().toLowerCase().contains(filtro)
                      || p.getCategoria().toLowerCase().contains(filtro))
            .collect(Collectors.toList());
        atualizar(filtrado);
    }

    @FXML private void handleTodos() {
        fieldPesquisa.clear();
        atualizar(colecao);
    }

    @FXML private void handleLimpar() {
        selecionado = null;
        fieldNome.clear(); fieldMarca.clear(); fieldCategoria.clear();
        fieldPreco.clear(); fieldQtd.clear();
        tableProdutos.getSelectionModel().clearSelection();
    }

    private void atualizar(List<Produto> lista) {
        ObservableList<Produto> obs = FXCollections.observableArrayList(lista);
        tableProdutos.setItems(obs);
    }

    private void preencherFormulario(Produto p) {
        selecionado = p;
        fieldNome.setText(p.getNome());
        fieldMarca.setText(p.getMarca());
        fieldCategoria.setText(p.getCategoria());
        fieldPreco.setText(String.format("%.2f", p.getPreco()).replace(".", ","));
        fieldQtd.setText(String.valueOf(p.getQuantidade()));
    }

    private Produto lerFormulario() throws ValidacaoException {
        String nome = fieldNome.getText().trim();
        String marca = fieldMarca.getText().trim();
        String cat = fieldCategoria.getText().trim();
        if (nome.isBlank()) throw new ValidacaoException("Nome", "não pode ser vazio");
        if (marca.isBlank()) throw new ValidacaoException("Marca", "não pode ser vazia");
        if (cat.isBlank()) throw new ValidacaoException("Categoria", "não pode ser vazia");
        double preco;
        int qtd;
        try {
            preco = Double.parseDouble(fieldPreco.getText().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new ValidacaoException("Preço", "deve ser um número válido");
        }
        try {
            qtd = Integer.parseInt(fieldQtd.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacaoException("Quantidade", "deve ser um número inteiro");
        }
        return new Produto(0, nome, marca, cat, preco, qtd);
    }

    private void tableServicos() { /* somente para manter semântica de configuração */ }
}
