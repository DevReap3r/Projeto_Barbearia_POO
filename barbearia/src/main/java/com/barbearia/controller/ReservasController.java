package com.barbearia.controller;

import com.barbearia.dao.*;
import com.barbearia.exception.DAOException;
import com.barbearia.exception.ValidacaoException;
import com.barbearia.model.*;
import com.barbearia.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class ReservasController implements Initializable {

    @FXML private ComboBox<Cliente>     comboCliente;
    @FXML private ComboBox<Funcionario> comboFuncionario;
    @FXML private ComboBox<Servico>     comboServico;
    @FXML private ComboBox<String>      comboStatus;
    @FXML private ComboBox<String>      comboHora;
    @FXML private DatePicker            fieldData;
    @FXML private TextField             fieldObs, fieldPesquisa;

    @FXML private TableView<Reserva> tableReservas;
    @FXML private TableColumn<Reserva,Integer> colId;
    @FXML private TableColumn<Reserva,String>  colCliente, colFuncionario, colServico,
                                                colData, colHora, colStatus;

    private static final DateTimeFormatter FMT_DB   = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter FMT_EXIB = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ReservaDAO    reservaDAO = new ReservaDAO();
    private final ClienteDAO    clienteDAO = new ClienteDAO();
    private final FuncionarioDAO funcDAO   = new FuncionarioDAO();
    private final ServicoDAO    servicoDAO = new ServicoDAO();
    private Reserva selecionada = null;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarColunas();
        carregarCombos();
        popularHorarios();
        comboStatus.getItems().addAll("Agendado","Confirmado","Cancelado","Concluido");
        comboStatus.getSelectionModel().selectFirst();

        // Formato brasileiro no DatePicker
        fieldData.setConverter(new javafx.util.StringConverter<LocalDate>() {
            @Override public String toString(LocalDate d)   { return d != null ? d.format(FMT_EXIB) : ""; }
            @Override public LocalDate fromString(String s) {
                if (s == null || s.isBlank()) return null;
                try { return LocalDate.parse(s, FMT_EXIB); } catch (Exception e) { return null; }
            }
        });

        tableReservas.getSelectionModel().selectedItemProperty().addListener(
            (obs, old, novo) -> { if (novo != null) preencherFormulario(novo); });
        carregarTabela(null);
    }

    /** Preenche o ComboBox de horários: 09:00 até 18:30, de 30 em 30 minutos. */
    private void popularHorarios() {
        List<String> horarios = new ArrayList<>();
        for (int h = 9; h <= 18; h++) {
            horarios.add(String.format("%02d:00", h));
            if (h < 18) {
                horarios.add(String.format("%02d:30", h));
            } else {
                horarios.add("18:30");
            }
        }
        comboHora.setItems(FXCollections.observableArrayList(horarios));
    }

    private void configurarColunas() {
        colId         .setCellValueFactory(new PropertyValueFactory<>("id"));
        colCliente    .setCellValueFactory(new PropertyValueFactory<>("nomeCliente"));
        colFuncionario.setCellValueFactory(new PropertyValueFactory<>("nomeFuncionario"));
        colServico    .setCellValueFactory(new PropertyValueFactory<>("nomeServico"));
        colData       .setCellValueFactory(new PropertyValueFactory<>("dataFormatada"));
        colHora       .setCellValueFactory(new PropertyValueFactory<>("horaReserva"));
        colStatus     .setCellValueFactory(new PropertyValueFactory<>("status"));

        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); setText(null); return; }
                Label badge = new Label(item);
                badge.getStyleClass().add(
                    "Confirmado".equals(item) ? "badge-green" : "badge-blue");
                setGraphic(badge); setText(null);
            }
        });
    }

    private void carregarCombos() {
        try {
            comboCliente    .setItems(FXCollections.observableArrayList(clienteDAO.listarTodos()));
            comboFuncionario.setItems(FXCollections.observableArrayList(funcDAO.listarTodos()));
            comboServico    .setItems(FXCollections.observableArrayList(servicoDAO.listarTodos()));
        } catch (DAOException e) {
            AlertUtil.erro("Erro", "Erro ao carregar combos: " + e.getMessage());
        }
    }

    @FXML private void handleSalvar() {
        try {
            Reserva r = lerFormulario();

            // Verificar conflito de horário para o mesmo funcionário
            if (reservaDAO.existeConflito(
                    r.getFuncionario().getId(),
                    r.getDataReserva(),
                    r.getHoraReserva(),
                    selecionada != null ? selecionada.getId() : -1)) {
                AlertUtil.erro("Conflito de Horário",
                    "O funcionário " + r.getFuncionario().getNome() +
                    " já possui um agendamento em " +
                    r.getDataReserva() + " às " + r.getHoraReserva() + ".");
                return;
            }

            if (selecionada == null) {
                reservaDAO.inserir(r);
                AlertUtil.info("Sucesso", "Reserva inserida com sucesso!");
            } else {
                r.setId(selecionada.getId());
                reservaDAO.alterar(r);
                AlertUtil.info("Sucesso", "Reserva alterada com sucesso!");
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
        if (selecionada == null) { AlertUtil.erro("Atenção", "Selecione uma reserva."); return; }
        if (!AlertUtil.confirmar("Excluir", "Excluir reserva de " + selecionada.getNomeCliente() + "?")) return;
        try {
            reservaDAO.excluir(selecionada.getId());
            AlertUtil.info("Sucesso", "Reserva excluída.");
            handleLimpar(); carregarTabela(null);
        } catch (DAOException e) {
            AlertUtil.erro("Erro no banco", e.getMessage());
        }
    }

    @FXML private void handlePesquisar() { carregarTabela(fieldPesquisa.getText()); }
    @FXML private void handleTodos()     { fieldPesquisa.clear(); carregarTabela(null); }

    @FXML private void handleLimpar() {
        selecionada = null;
        comboCliente.getSelectionModel().clearSelection();
        comboFuncionario.getSelectionModel().clearSelection();
        comboServico.getSelectionModel().clearSelection();
        comboStatus.getSelectionModel().selectFirst();
        comboHora.getSelectionModel().clearSelection();
        fieldData.setValue(null);
        fieldObs.clear();
        tableReservas.getSelectionModel().clearSelection();
    }

    private void carregarTabela(String filtro) {
        try {
            List<Reserva> lista = (filtro == null || filtro.isBlank())
                ? reservaDAO.listarTodos()
                : reservaDAO.buscarComFiltros(filtro, null, null, null, null);
            tableReservas.setItems(FXCollections.observableArrayList(lista));
        } catch (DAOException e) {
            AlertUtil.erro("Erro", e.getMessage());
        }
    }

    private void preencherFormulario(Reserva r) {
        selecionada = r;
        comboCliente.getItems().stream()
            .filter(c -> c.getId() == r.getCliente().getId()).findFirst()
            .ifPresent(comboCliente.getSelectionModel()::select);
        comboFuncionario.getItems().stream()
            .filter(f -> f.getId() == r.getFuncionario().getId()).findFirst()
            .ifPresent(comboFuncionario.getSelectionModel()::select);
        comboServico.getItems().stream()
            .filter(s -> s.getId() == r.getServico().getId()).findFirst()
            .ifPresent(comboServico.getSelectionModel()::select);
        if (r.getDataReserva() != null && !r.getDataReserva().isBlank()) {
            try { fieldData.setValue(LocalDate.parse(r.getDataReserva(), FMT_DB)); }
            catch (Exception e) { fieldData.setValue(null); }
        }
        comboHora.getSelectionModel().select(r.getHoraReserva());
        fieldObs.setText(r.getObservacao() != null ? r.getObservacao() : "");
        comboStatus.getSelectionModel().select(r.getStatus());
    }

    private Reserva lerFormulario() throws ValidacaoException {
        Reserva r = new Reserva();
        r.setCliente(comboCliente.getSelectionModel().getSelectedItem());
        r.setFuncionario(comboFuncionario.getSelectionModel().getSelectedItem());
        r.setServico(comboServico.getSelectionModel().getSelectedItem());

        LocalDate data = fieldData.getValue();
        if (data == null) throw new ValidacaoException("Data", "deve ser selecionada");
        r.setDataReserva(data.format(FMT_DB));

        String hora = comboHora.getSelectionModel().getSelectedItem();
        if (hora == null || hora.isBlank()) throw new ValidacaoException("Hora", "deve ser selecionada");
        r.setHoraReserva(hora);

        r.setStatus(comboStatus.getSelectionModel().getSelectedItem());
        r.setObservacao(fieldObs.getText().trim());
        return r;
    }
}
