package com.barbearia.dao;

import com.barbearia.exception.DAOException;
import com.barbearia.exception.ValidacaoException;
import com.barbearia.model.Funcionario;
import com.barbearia.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FuncionarioDAO {

    public void inserir(Funcionario f) throws DAOException, ValidacaoException {
        validar(f);
        String sql = "INSERT INTO funcionarios (codigo,nome,telefone,email,cargo) VALUES (?,?,?,?,?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, f.getCodigo());
            ps.setString(2, f.getNome());
            ps.setString(3, f.getTelefone());
            ps.setString(4, f.getEmail());
            ps.setString(5, f.getCargo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) f.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao inserir funcionário: " + e.getMessage(), e);
        }
    }

    public void alterar(Funcionario f) throws DAOException, ValidacaoException {
        validar(f);
        String sql = "UPDATE funcionarios SET codigo=?,nome=?,telefone=?,email=?,cargo=? WHERE id=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getCodigo());
            ps.setString(2, f.getNome());
            ps.setString(3, f.getTelefone());
            ps.setString(4, f.getEmail());
            ps.setString(5, f.getCargo());
            ps.setInt   (6, f.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao alterar funcionário: " + e.getMessage(), e);
        }
    }

    public void excluir(int id) throws DAOException {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM funcionarios WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir funcionário: " + e.getMessage(), e);
        }
    }

    public List<Funcionario> listarTodos() throws DAOException {
        List<Funcionario> lista = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM funcionarios ORDER BY codigo")) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar funcionários: " + e.getMessage(), e);
        }
        return lista;
    }

    public List<Funcionario> buscarPorNome(String nome) throws DAOException {
        List<Funcionario> lista = new ArrayList<>();
        String sql = "SELECT * FROM funcionarios WHERE nome LIKE ? ORDER BY nome";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + nome + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar funcionário: " + e.getMessage(), e);
        }
        return lista;
    }

    public Funcionario buscarPorId(int id) throws DAOException {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM funcionarios WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar funcionário por id: " + e.getMessage(), e);
        }
        return null;
    }

    private Funcionario mapear(ResultSet rs) throws SQLException {
        return new Funcionario(
            rs.getInt("id"), rs.getString("codigo"), rs.getString("nome"),
            rs.getString("telefone"), rs.getString("email"), rs.getString("cargo")
        );
    }

    private void validar(Funcionario f) throws ValidacaoException {
        if (f.getCodigo() == null || f.getCodigo().isBlank())
            throw new ValidacaoException("Código", "não pode ser vazio");
        if (f.getNome() == null || f.getNome().isBlank())
            throw new ValidacaoException("Nome", "não pode ser vazio");
        if (f.getCargo() == null || f.getCargo().isBlank())
            throw new ValidacaoException("Cargo", "não pode ser vazio");
    }
}
