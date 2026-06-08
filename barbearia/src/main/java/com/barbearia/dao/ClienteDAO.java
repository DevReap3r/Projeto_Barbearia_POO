package com.barbearia.dao;

import com.barbearia.exception.DAOException;
import com.barbearia.exception.ValidacaoException;
import com.barbearia.model.Cliente;
import com.barbearia.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public void inserir(Cliente c) throws DAOException, ValidacaoException {
        validar(c);
        String sql = "INSERT INTO clientes (nome,telefone,email,cpf,data_nasc) VALUES (?,?,?,?,?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNome());
            ps.setString(2, c.getTelefone());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getCpf());
            ps.setString(5, c.getDataNasc());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) c.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao inserir cliente: " + e.getMessage(), e);
        }
    }

    public void alterar(Cliente c) throws DAOException, ValidacaoException {
        validar(c);
        String sql = "UPDATE clientes SET nome=?,telefone=?,email=?,cpf=?,data_nasc=? WHERE id=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNome());
            ps.setString(2, c.getTelefone());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getCpf());
            ps.setString(5, c.getDataNasc());
            ps.setInt   (6, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao alterar cliente: " + e.getMessage(), e);
        }
    }

    public void excluir(int id) throws DAOException {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM clientes WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir cliente: " + e.getMessage(), e);
        }
    }

    public List<Cliente> listarTodos() throws DAOException {
        List<Cliente> lista = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM clientes ORDER BY nome")) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar clientes: " + e.getMessage(), e);
        }
        return lista;
    }

    public List<Cliente> buscarPorNome(String nome) throws DAOException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM clientes WHERE nome LIKE ? ORDER BY nome";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + nome + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar cliente: " + e.getMessage(), e);
        }
        return lista;
    }

    public Cliente buscarPorId(int id) throws DAOException {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM clientes WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar cliente por id: " + e.getMessage(), e);
        }
        return null;
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(
            rs.getInt("id"), rs.getString("nome"), rs.getString("telefone"),
            rs.getString("email"), rs.getString("cpf"), rs.getString("data_nasc")
        );
    }

    private void validar(Cliente c) throws ValidacaoException {
        if (c.getNome() == null || c.getNome().isBlank())
            throw new ValidacaoException("Nome", "não pode ser vazio");
        if (c.getTelefone() == null || c.getTelefone().isBlank())
            throw new ValidacaoException("Telefone", "não pode ser vazio");
        if (c.getCpf() != null && !c.getCpf().isBlank() &&
            !c.getCpf().matches("\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}"))
            throw new ValidacaoException("CPF", "formato inválido (use 000.000.000-00)");
    }
}
