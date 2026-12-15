package Dados;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Operações de administração sobre a tabela usuario. */
public class UsuarioDAO {

    /** Busca por nome ou e-mail. Termo vazio lista todos. */
    public static List<Usuario> buscar(Connection c, String termo) throws SQLException {

        String sql =
            "SELECT id_usuario, nome, email, is_admin, foto_perfil "
          + "FROM usuario "
          + "WHERE nome ILIKE ? OR email ILIKE ? "
          + "ORDER BY nome";

        String busca = "%" + (termo == null ? "" : termo.trim()) + "%";
        List<Usuario> lista = new ArrayList<>();

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, busca);
            ps.setString(2, busca);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Usuario u = new Usuario();
                    u.id = rs.getInt("id_usuario");
                    u.nome = rs.getString("nome");
                    u.email = rs.getString("email");
                    u.admin = rs.getBoolean("is_admin");
                    u.fotoPerfil = rs.getString("foto_perfil");
                    lista.add(u);
                }
            }
        }
        return lista;
    }

        /**
     * Atualiza nome, e-mail e perfil de administrador e, se senhaHash != null, a senha.
     * Lança SQLException com SQLState 23505 se o e-mail já existir.
     */
    public static void atualizar(Connection c, int idUsuario, String nome,
                                 String email, String senhaHash, boolean admin) throws SQLException {

        String sql = senhaHash == null
            ? "UPDATE usuario SET nome = ?, email = ?, is_admin = ? WHERE id_usuario = ?"
            : "UPDATE usuario SET nome = ?, email = ?, is_admin = ?, senha_hash = ? WHERE id_usuario = ?";

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, nome);
            ps.setString(i++, email);
            ps.setBoolean(i++, admin);
            if (senhaHash != null) ps.setString(i++, senhaHash);
            ps.setInt(i, idUsuario);
            ps.executeUpdate();
        }
    }

    /** Exclui o usuário e tudo que depende dele, numa única transação. */
    public static void excluir(Connection c, int idUsuario) throws SQLException {

        boolean autoAnterior = c.getAutoCommit();
        c.setAutoCommit(false);

        try {
            executar(c, "DELETE FROM playlist_musica WHERE id_playlist IN "
                      + "(SELECT id_playlist FROM playlist WHERE id_usuario = ?)", idUsuario);
            executar(c, "DELETE FROM historico_playlist WHERE id_usuario = ?", idUsuario);
            executar(c, "DELETE FROM historico_musica WHERE id_usuario = ?", idUsuario);
            executar(c, "DELETE FROM curtida WHERE id_usuario = ?", idUsuario);
            executar(c, "DELETE FROM playlist WHERE id_usuario = ?", idUsuario);
            executar(c, "DELETE FROM usuario WHERE id_usuario = ?", idUsuario);

            c.commit();

        } catch (SQLException e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(autoAnterior);
        }
    }

    static void executar(Connection c, String sql, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}