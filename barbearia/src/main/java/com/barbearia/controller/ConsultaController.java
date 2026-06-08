package com.barbearia.controller;

import com.barbearia.dao.ReservaDAO;
import com.barbearia.exception.DAOException;
import com.barbearia.model.Reserva;
import com.barbearia.util.AlertUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class ConsultaController implements Initializable {

    @FXML private TextField filtCliente, filtFuncionario, filtServico, filtData;
    @FXML private ComboBox<String> filtStatus;
    @FXML private Label labelTotal;

    @FXML private TableView<Reserva> tableConsulta;
    @FXML private TableColumn<Reserva,Integer> colId;
    @FXML private TableColumn<Reserva,String>  colCliente, colFuncionario, colServico,
                                                colValor, colData, colHora, colStatus, colObs;

    private final ReservaDAO dao = new ReservaDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarColunas();
        filtStatus.getItems().addAll("Todos","Agendado","Confirmado","Cancelado","Concluido");
        filtStatus.getSelectionModel().selectFirst();
        handleConsultar(); // carrega todos ao abrir
    }

    private void configurarColunas() {
        colId         .setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getId()).asObject());
        colCliente    .setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNomeCliente()));
        colFuncionario.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNomeFuncionario()));
        colServico    .setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNomeServico()));
        colValor      .setCellValueFactory(data -> new SimpleStringProperty(
            data.getValue().getServico() != null
                ? data.getValue().getServico().getValorFormatado() : ""));
        colData       .setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDataFormatada()));
        colHora       .setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getHoraReserva()));
        colStatus     .setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));
        colObs        .setCellValueFactory(data -> new SimpleStringProperty(
            data.getValue().getObservacao() != null ? data.getValue().getObservacao() : ""));

        // Badge colorido para status
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); setText(null); return; }
                Label badge = new Label(item);
                String estilo = switch (item) {
                    case "Confirmado" -> "badge-green";
                    case "Cancelado"  -> "badge-red";
                    case "Concluido"  -> "badge-gray";
                    default           -> "badge-blue";
                };
                badge.getStyleClass().add(estilo);
                setGraphic(badge); setText(null);
            }
        });
    }

    @FXML private void handleConsultar() {
        try {
            String cliente     = filtCliente.getText().trim();
            String funcionario = filtFuncionario.getText().trim();
            String servico     = filtServico.getText().trim();
            String data        = filtData.getText().trim();
            String status      = filtStatus.getSelectionModel().getSelectedItem();

            List<Reserva> resultado = dao.buscarComFiltros(
                cliente, funcionario, servico, data, status);

            tableConsulta.setItems(FXCollections.observableArrayList(resultado));
            labelTotal.setText("Total encontrado: " + resultado.size() + " registro(s)");
        } catch (DAOException e) {
            AlertUtil.erro("Erro na consulta", e.getMessage());
        }
    }

    @FXML private void handleLimpar() {
        filtCliente.clear();
        filtFuncionario.clear();
        filtServico.clear();
        filtData.clear();
        filtStatus.getSelectionModel().selectFirst();
        handleConsultar();
    }
}
