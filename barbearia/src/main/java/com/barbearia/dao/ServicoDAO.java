package com.barbearia.dao;

import com.barbearia.exception.DAOException;
import com.barbearia.exception.ValidacaoException;
import com.barbearia.model.Servico;
import com.barbearia.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServicoDAO {

    public void inserir(Servico s) throws DAOException, ValidacaoException {
        validar(s);
        String sql = "INSERT INTO servicos (codigo,nome,descricao,valor,duracao) VALUES (?,?,?,?,?)";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getCodigo());
            ps.setString(2, s.getNome());
            ps.setString(3, s.getDescricao());
            ps.setDouble(4, s.getValor());
            ps.setInt   (5, s.getDuracao());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) s.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao inserir serviço: " + e.getMessage(), e);
        }
    }

    public void alterar(Servico s) throws DAOException, ValidacaoException {
        validar(s);
        String sql = "UPDATE servicos SET codigo=?,nome=?,descricao=?,valor=?,duracao=? WHERE id=?";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getCodigo());
            ps.setString(2, s.getNome());
            ps.setString(3, s.getDescricao());
            ps.setDouble(4, s.getValor());
            ps.setInt   (5, s.getDuracao());
            ps.setInt   (6, s.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao alterar serviço: " + e.getMessage(), e);
        }
    }

    public void excluir(int id) throws DAOException {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM servicos WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir serviço: " + e.getMessage(), e);
        }
    }

    public List<Servico> listarTodos() throws DAOException {
        List<Servico> lista = new ArrayList<>();
        try (Connection c = ConnectionFactory.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM servicos ORDER BY codigo")) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new DAOException("Erro ao listar serviços: " + e.getMessage(), e);
        }
        return lista;
    }

    public List<Servico> buscarPorNome(String nome) throws DAOException {
        List<Servico> lista = new ArrayList<>();
        String sql = "SELECT * FROM servicos WHERE nome LIKE ? ORDER BY nome";
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + nome + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar serviço: " + e.getMessage(), e);
        }
        return lista;
    }

    public Servico buscarPorId(int id) throws DAOException {
        try (Connection c = ConnectionFactory.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM servicos WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar serviço por id: " + e.getMessage(), e);
        }
        return null;
    }

    private Servico mapear(ResultSet rs) throws SQLException {
        return new Servico(
            rs.getInt("id"), rs.getString("codigo"), rs.getString("nome"),
            rs.getString("descricao"), rs.getDouble("valor"), rs.getInt("duracao")
        );
    }

    private void validar(Servico s) throws ValidacaoException {
        if (s.getCodigo() == null || s.getCodigo().isBlank())
            throw new ValidacaoException("Código", "não pode ser vazio");
        if (s.getNome() == null || s.getNome().isBlank())
            throw new ValidacaoException("Nome", "não pode ser vazio");
        if (s.getValor() < 0)
            throw new ValidacaoException("Valor", "deve ser maior ou igual a zero");
        if (s.getDuracao() <= 0)
            throw new ValidacaoException("Duração", "deve ser maior que zero");
    }
}
