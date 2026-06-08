package com.barbearia.dao;

import com.barbearia.exception.DAOException;
import com.barbearia.exception.ValidacaoException;
import com.barbearia.model.*;
import com.barbearia.util.ConnectionFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAO {

    public void inserir(Reserva r) throws DAOException, ValidacaoException {
        validar(r);
        String sql = "INSERT INTO reservas (cliente_id,funcionario_id,servico_id,data_reserva,hora_reserva,status,observacao) VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt   (1, r.getCliente().getId());
            ps.setInt   (2, r.getFuncionario().getId());
            ps.setInt   (3, r.getServico().getId());
            ps.setString(4, r.getDataReserva());
            ps.setString(5, r.getHoraReserva());
            ps.setString(6, r.getStatus());
            ps.setString(7, r.getObservacao());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) r.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE")) {
                throw new DAOException("Conflito: este funcionário já tem agendamento neste horário.", e);
            }
            throw new DAOException("Erro ao inserir reserva: " + e.getMessage(), e);
        }
    }

    public void alterar(Reserva r) throws DAOException, ValidacaoException {
        validar(r);
        String sql = "UPDATE reservas SET cliente_id=?,funcionario_id=?,servico_id=?,data_reserva=?,hora_reserva=?,status=?,observacao=? WHERE id=?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt   (1, r.getCliente().getId());
            ps.setInt   (2, r.getFuncionario().getId());
            ps.setInt   (3, r.getServico().getId());
            ps.setString(4, r.getDataReserva());
            ps.setString(5, r.getHoraReserva());
            ps.setString(6, r.getStatus());
            ps.setString(7, r.getObservacao());
            ps.setInt   (8, r.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("UNIQUE")) {
                throw new DAOException("Conflito: este funcionário já tem agendamento neste horário.", e);
            }
            throw new DAOException("Erro ao alterar reserva: " + e.getMessage(), e);
        }
    }

    public void excluir(int id) throws DAOException {
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM reservas WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DAOException("Erro ao excluir reserva: " + e.getMessage(), e);
        }
    }

    /**
     * Verifica se um funcionário já tem reserva no mesmo dia e horário.
     * O parâmetro excludeId permite ignorar a própria reserva ao editar (-1 para inserção nova).
     */
    public boolean existeConflito(int funcionarioId, String data, String hora, int excludeId) throws DAOException {
        String sql = "SELECT COUNT(*) FROM reservas " +
                     "WHERE funcionario_id=? AND data_reserva=? AND hora_reserva=? " +
                     "AND status NOT IN ('Cancelado') " +
                     "AND id != ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt   (1, funcionarioId);
            ps.setString(2, data);
            ps.setString(3, hora);
            ps.setInt   (4, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao verificar conflito: " + e.getMessage(), e);
        }
    }

    public List<Reserva> listarTodos() throws DAOException {
        return buscarComFiltros(null, null, null, null, null);
    }

    public List<Reserva> buscarComFiltros(String nomeCliente, String nomeFuncionario,
                                          String nomeServico, String dataInicio,
                                          String status) throws DAOException {
        StringBuilder sql = new StringBuilder(
            "SELECT r.*, " +
            "  c.nome AS c_nome, c.telefone AS c_tel, " +
            "  f.codigo AS f_cod, f.nome AS f_nome, f.cargo AS f_cargo, " +
            "  s.codigo AS s_cod, s.nome AS s_nome, s.valor AS s_valor, s.duracao AS s_dur " +
            "FROM reservas r " +
            "JOIN clientes    c ON r.cliente_id     = c.id " +
            "JOIN funcionarios f ON r.funcionario_id = f.id " +
            "JOIN servicos     s ON r.servico_id     = s.id " +
            "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();

        if (nomeCliente != null && !nomeCliente.isBlank()) {
            sql.append("AND c.nome LIKE ? ");
            params.add("%" + nomeCliente + "%");
        }
        if (nomeFuncionario != null && !nomeFuncionario.isBlank()) {
            sql.append("AND f.nome LIKE ? ");
            params.add("%" + nomeFuncionario + "%");
        }
        if (nomeServico != null && !nomeServico.isBlank()) {
            sql.append("AND s.nome LIKE ? ");
            params.add("%" + nomeServico + "%");
        }
        if (dataInicio != null && !dataInicio.isBlank()) {
            sql.append("AND r.data_reserva >= ? ");
            params.add(dataInicio);
        }
        if (status != null && !status.isBlank() && !status.equals("Todos")) {
            sql.append("AND r.status = ? ");
            params.add(status);
        }
        sql.append("ORDER BY r.data_reserva, r.hora_reserva");

        List<Reserva> lista = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++)
                ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar reservas: " + e.getMessage(), e);
        }
        return lista;
    }

    private Reserva mapear(ResultSet rs) throws SQLException {
        Reserva r = new Reserva();
        r.setId(rs.getInt("id"));
        r.setDataReserva(rs.getString("data_reserva"));
        r.setHoraReserva(rs.getString("hora_reserva"));
        r.setStatus(rs.getString("status"));
        r.setObservacao(rs.getString("observacao"));

        Cliente c = new Cliente();
        c.setId(rs.getInt("cliente_id"));
        c.setNome(rs.getString("c_nome"));
        c.setTelefone(rs.getString("c_tel"));
        r.setCliente(c);

        Funcionario f = new Funcionario();
        f.setId(rs.getInt("funcionario_id"));
        f.setCodigo(rs.getString("f_cod"));
        f.setNome(rs.getString("f_nome"));
        f.setCargo(rs.getString("f_cargo"));
        r.setFuncionario(f);

        Servico s = new Servico();
        s.setId(rs.getInt("servico_id"));
        s.setCodigo(rs.getString("s_cod"));
        s.setNome(rs.getString("s_nome"));
        s.setValor(rs.getDouble("s_valor"));
        s.setDuracao(rs.getInt("s_dur"));
        r.setServico(s);

        return r;
    }

    private void validar(Reserva r) throws ValidacaoException {
        if (r.getCliente() == null)
            throw new ValidacaoException("Cliente", "deve ser selecionado");
        if (r.getFuncionario() == null)
            throw new ValidacaoException("Funcionário", "deve ser selecionado");
        if (r.getServico() == null)
            throw new ValidacaoException("Serviço", "deve ser selecionado");
        if (r.getDataReserva() == null || r.getDataReserva().isBlank())
            throw new ValidacaoException("Data", "deve ser selecionada");
        if (r.getHoraReserva() == null || r.getHoraReserva().isBlank())
            throw new ValidacaoException("Hora", "deve ser selecionada");
        if (!r.getHoraReserva().matches("\\d{2}:\\d{2}"))
            throw new ValidacaoException("Hora", "formato inválido (use HH:MM)");
    }
}
