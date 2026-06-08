package com.barbearia.controller;

import com.barbearia.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class MainLayoutController implements Initializable {

    @FXML private StackPane contentArea;
    @FXML private Button btnHome, btnReservas, btnClientes,
                         btnFuncionarios, btnServicos, btnProdutos, btnConsulta;

    private Button ativo;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        ativo = btnHome;
        carregar("Home.fxml");
    }

    @FXML private void navHome()         { navegar("Home.fxml",         btnHome);         }
    @FXML private void navReservas()     { navegar("Reservas.fxml",     btnReservas);     }
    @FXML private void navClientes()     { navegar("Clientes.fxml",     btnClientes);     }
    @FXML private void navFuncionarios() { navegar("Funcionarios.fxml", btnFuncionarios); }
    @FXML private void navServicos()     { navegar("Servicos.fxml",     btnServicos);     }
    @FXML private void navProdutos()     { navegar("Produtos.fxml",     btnProdutos);     }
    @FXML private void navConsulta()     { navegar("Consulta.fxml",     btnConsulta);     }

    @FXML private void handleSair() { javafx.application.Platform.exit(); }

    private void navegar(String fxml, Button btn) {
        if (ativo != null) ativo.getStyleClass().remove("nav-active");
        btn.getStyleClass().add("nav-active");
        ativo = btn;
        carregar(fxml);
    }

    private void carregar(String fxml) {
        try {
            URL resource = getClass().getResource("/com/barbearia/fxml/" + fxml);
            if (resource == null) {
                AlertUtil.erro("Erro de Navegação",
                    "Arquivo de tela não encontrado: " + fxml);
                return;
            }
            FXMLLoader loader = new FXMLLoader(resource);
            Node tela = loader.load();
            contentArea.getChildren().setAll(tela);
        } catch (IOException e) {
            // Exibe o erro real ao invés de engolir silenciosamente
            AlertUtil.erro("Erro ao Carregar Tela",
                "Não foi possível abrir a tela '" + fxml + "'.\n" +
                "Causa: " + (e.getCause() != null ? e.getCause().getMessage() : e.getMessage()));
            e.printStackTrace();
        }
    }
}
