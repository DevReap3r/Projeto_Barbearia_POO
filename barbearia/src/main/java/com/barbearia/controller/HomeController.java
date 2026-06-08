package com.barbearia.controller;

import com.barbearia.dao.ReservaDAO;
import com.barbearia.model.Reserva;
import com.barbearia.util.AlertUtil;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;

import java.net.URL;
import java.time.*;
import java.time.format.TextStyle;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class HomeController implements Initializable {

    @FXML private Label labelDatetime;
    @FXML private ComboBox<String> comboMes, comboAno;
    @FXML private GridPane calendarGrid;
    @FXML private ListView<String> listReservas;

    private ScheduledExecutorService scheduler;

    private static final String[] MESES = {
        "Jan","Fev","Mar","Abr","Mai","Jun",
        "Jul","Ago","Set","Out","Nov","Dez"
    };

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        LocalDate hoje = LocalDate.now();
        comboMes.getItems().addAll(MESES);
        comboMes.getSelectionModel().select(hoje.getMonthValue() - 1);
        int ano = hoje.getYear();
        for (int y = ano - 2; y <= ano + 2; y++) comboAno.getItems().add(String.valueOf(y));
        comboAno.getSelectionModel().select(String.valueOf(ano));
        comboMes.setOnAction(e -> renderCalendario());
        comboAno.setOnAction(e -> renderCalendario());
        renderCalendario();
        carregarReservas();
        iniciarRelogio();
    }

    private void iniciarRelogio() {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "relogio");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(
            () -> Platform.runLater(this::atualizarDatetime), 0, 1, TimeUnit.SECONDS);
    }

    private void atualizarDatetime() {
        LocalDateTime now = LocalDateTime.now();
        String mes = now.getMonth().getDisplayName(TextStyle.FULL, new Locale("pt", "BR"));
        labelDatetime.setText(String.format("%02d de %s de %d  %02d:%02d:%02d",
            now.getDayOfMonth(), capitalizar(mes), now.getYear(),
            now.getHour(), now.getMinute(), now.getSecond()));
    }

    private void renderCalendario() {
        calendarGrid.getChildren().clear();
        int mes = comboMes.getSelectionModel().getSelectedIndex() + 1;
        int ano = Integer.parseInt(comboAno.getSelectionModel().getSelectedItem());
        LocalDate hoje = LocalDate.now();
        String[] dias = {"Dom","Seg","Ter","Qua","Qui","Sex","Sáb"};
        for (int i = 0; i < 7; i++) {
            Label h = new Label(dias[i]);
            h.getStyleClass().add("cal-header");
            h.setMaxWidth(Double.MAX_VALUE);
            h.setAlignment(Pos.CENTER);
            GridPane.setHalignment(h, HPos.CENTER);
            calendarGrid.add(h, i, 0);
        }
        LocalDate primeiro = LocalDate.of(ano, mes, 1);
        int inicioCol = primeiro.getDayOfWeek().getValue() % 7;
        int totalDias = primeiro.lengthOfMonth();
        int prevUltimo = primeiro.minusDays(1).getDayOfMonth();
        for (int i = inicioCol - 1; i >= 0; i--) {
            Label l = new Label(String.valueOf(prevUltimo - i));
            l.getStyleClass().addAll("cal-day", "cal-other-month");
            l.setMaxWidth(Double.MAX_VALUE); l.setAlignment(Pos.CENTER);
            calendarGrid.add(l, inicioCol - 1 - i, 1);
        }
        int col = inicioCol, row = 1;
        for (int d = 1; d <= totalDias; d++) {
            LocalDate data = LocalDate.of(ano, mes, d);
            if (data.equals(hoje)) {
                Label l = new Label(String.valueOf(d));
                l.getStyleClass().add("cal-today");
                l.setMaxWidth(Double.MAX_VALUE); l.setAlignment(Pos.CENTER);
                StackPane sp = new StackPane(l);
                sp.getStyleClass().add("cal-today-wrapper");
                calendarGrid.add(sp, col, row);
            } else {
                Label l = new Label(String.valueOf(d));
                l.getStyleClass().add("cal-day");
                l.setMaxWidth(Double.MAX_VALUE); l.setAlignment(Pos.CENTER);
                calendarGrid.add(l, col, row);
            }
            if (++col == 7) { col = 0; row++; }
        }
        int prox = 1;
        while (col < 7) {
            Label l = new Label(String.valueOf(prox++));
            l.getStyleClass().addAll("cal-day", "cal-other-month");
            l.setMaxWidth(Double.MAX_VALUE); l.setAlignment(Pos.CENTER);
            calendarGrid.add(l, col++, row);
        }
    }

    private void carregarReservas() {
        try {
            List<Reserva> todasReservas = new ReservaDAO().listarTodos();

            // Filtra apenas Agendado e Confirmado, ordenado por data e hora
            String hoje = LocalDate.now().toString(); // yyyy-MM-dd
            List<Reserva> proximas = todasReservas.stream()
                .filter(r -> "Agendado".equals(r.getStatus()) || "Confirmado".equals(r.getStatus()))
                .filter(r -> r.getDataReserva() != null && r.getDataReserva().compareTo(hoje) >= 0)
                .sorted(Comparator
                    .comparing(Reserva::getDataReserva)
                    .thenComparing(Reserva::getHoraReserva))
                .collect(Collectors.toList());

            listReservas.getItems().clear();

            if (proximas.isEmpty()) {
                listReservas.getItems().add("Nenhuma reserva próxima.");
            } else {
                for (Reserva r : proximas) {
                    String statusIcon = "Confirmado".equals(r.getStatus()) ? "✅" : "🕐";
                    listReservas.getItems().add(
                        String.format("%s %s  %s\n     %s – %s",
                            statusIcon,
                            r.getDataFormatada(),
                            r.getHoraReserva(),
                            r.getNomeCliente(),
                            r.getNomeServico()));
                }
            }
        } catch (Exception e) {
            AlertUtil.erro("Erro", "Não foi possível carregar reservas: " + e.getMessage());
        }
        listReservas.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setWrapText(true);
                if (!empty) getStyleClass().add("reserva-cell");
            }
        });
    }

    private String capitalizar(String s) {
        return (s == null || s.isEmpty()) ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
