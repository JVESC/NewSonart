/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Dados;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author jvitor
 */
public class FaixaDAO {
        /** Todas as músicas cadastradas, na ordem de cadastro. */
    public static List<Faixa> listarTodas(Connection c) throws SQLException {
        String sql =
                "SELECT m.id_musica, m.nome, m.duracao_seg, m.caminho_arquivo, m.letra_sincronizada, "
              + "       al.nome AS album, al.capa, ar.nome AS artista "
              + "FROM musica m "
              + "JOIN album al ON al.id_album = m.id_album "
              + "JOIN artista ar ON ar.id_artista = al.id_artista "
              + "ORDER BY m.id_musica";
 
        List<Faixa> lista = new ArrayList<>();
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Faixa f = new Faixa();
                f.id = rs.getInt("id_musica");
                f.titulo = rs.getString("nome");
                f.duracaoSeg = rs.getInt("duracao_seg");
                f.idDrive = rs.getString("caminho_arquivo");
                f.letraSincronizada = rs.getString("letra_sincronizada");
                f.album = rs.getString("album");
                f.capaUrl = rs.getString("capa");
                f.artista = rs.getString("artista");
                lista.add(f);
            }
        }
        return lista;
    }
    
    public static List<Faixa> buscar(Connection c, String termo)
        throws SQLException {

    String sql =
        "SELECT m.id_musica, m.nome, m.duracao_seg, " +
        "m.caminho_arquivo, m.letra_sincronizada, " +
        "al.nome AS album, al.capa, ar.nome AS artista " +
        "FROM musica m " +
        "JOIN album al ON al.id_album = m.id_album " +
        "JOIN artista ar ON ar.id_artista = al.id_artista " +
        "WHERE m.nome ILIKE ? " +
        "OR ar.nome ILIKE ? " +
        "OR al.nome ILIKE ? " +
        "ORDER BY m.nome";

    List<Faixa> resultados = new ArrayList<>();

    try (PreparedStatement ps = c.prepareStatement(sql)) {

        String busca = "%" + termo.trim() + "%";

        ps.setString(1, busca);
        ps.setString(2, busca);
        ps.setString(3, busca);

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Faixa f = new Faixa();

                f.id = rs.getInt("id_musica");
                f.titulo = rs.getString("nome");
                f.artista = rs.getString("artista");
                f.album = rs.getString("album");
                f.capaUrl = rs.getString("capa");
                f.idDrive = rs.getString("caminho_arquivo");
                f.letraSincronizada =
                    rs.getString("letra_sincronizada");
                f.duracaoSeg = rs.getInt("duracao_seg");

                resultados.add(f);
            }
        }
    }

    return resultados;
}
    
        /** Exclui a música do catálogo e de tudo que a referencia (transação única). */
    public static void excluir(Connection c, int idMusica) throws SQLException {

        boolean autoAnterior = c.getAutoCommit();
        c.setAutoCommit(false);

        try {
            UsuarioDAO.executar(c, "DELETE FROM playlist_musica WHERE id_musica = ?", idMusica);
            UsuarioDAO.executar(c, "DELETE FROM curtida WHERE id_musica = ?", idMusica);
            UsuarioDAO.executar(c, "DELETE FROM historico_musica WHERE id_musica = ?", idMusica);
            UsuarioDAO.executar(c, "DELETE FROM artista_musica WHERE id_musica = ?", idMusica);
            UsuarioDAO.executar(c, "DELETE FROM musica WHERE id_musica = ?", idMusica);

            c.commit();

        } catch (SQLException e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(autoAnterior);
        }
    }
    
    public static List<Faixa> listarPorPlaylist(Connection c, int idPlaylist)
        throws SQLException {

    String sql =
        "SELECT m.id_musica, m.nome, m.duracao_seg, " +
        "m.caminho_arquivo, m.letra_sincronizada, " +
        "al.nome AS album, al.capa, ar.nome AS artista " +
        "FROM playlist_musica pm " +
        "JOIN musica m ON m.id_musica = pm.id_musica " +
        "JOIN album al ON al.id_album = m.id_album " +
        "JOIN artista ar ON ar.id_artista = al.id_artista " +
        "WHERE pm.id_playlist = ? " +
        "ORDER BY m.nome";

    List<Faixa> lista = new ArrayList<>();

    try (PreparedStatement ps = c.prepareStatement(sql)) {

        ps.setInt(1, idPlaylist);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Faixa f = new Faixa();

                f.id = rs.getInt("id_musica");
                f.titulo = rs.getString("nome");
                f.artista = rs.getString("artista");
                f.album = rs.getString("album");
                f.capaUrl = rs.getString("capa");
                f.idDrive = rs.getString("caminho_arquivo");
                f.letraSincronizada = rs.getString("letra_sincronizada");
                f.duracaoSeg = rs.getInt("duracao_seg");

                lista.add(f);
            }
        }
    }

    return lista;
}
public static List<Faixa> listarCurtidas(Connection c, int idUsuario)
        throws SQLException {

    String sql =
        "SELECT m.id_musica, m.nome, m.duracao_seg, " +
        "m.caminho_arquivo, m.letra_sincronizada, " +
        "al.nome AS album, al.capa, ar.nome AS artista " +
        "FROM curtida cu " +
        "JOIN musica m ON m.id_musica = cu.id_musica " +
        "JOIN album al ON al.id_album = m.id_album " +
        "JOIN artista ar ON ar.id_artista = al.id_artista " +
        "WHERE cu.id_usuario = ? " +
        "ORDER BY cu.curtida_em DESC";

    List<Faixa> lista = new ArrayList<>();

    try (PreparedStatement ps = c.prepareStatement(sql)) {

        ps.setInt(1, idUsuario);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Faixa f = new Faixa();

                f.id = rs.getInt("id_musica");
                f.titulo = rs.getString("nome");
                f.artista = rs.getString("artista");
                f.album = rs.getString("album");
                f.capaUrl = rs.getString("capa");
                f.idDrive = rs.getString("caminho_arquivo");
                f.letraSincronizada = rs.getString("letra_sincronizada");
                f.duracaoSeg = rs.getInt("duracao_seg");

                lista.add(f);
            }
        }
    }

    return lista;
}

public static boolean estaCurtida(Connection c, int idUsuario, int idMusica)
        throws SQLException {

    String sql = "SELECT 1 FROM curtida WHERE id_usuario = ? AND id_musica = ?";

    try (PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setInt(1, idUsuario);
        ps.setInt(2, idMusica);

        try (ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }
}

public static void curtir(Connection c, int idUsuario, int idMusica)
        throws SQLException {

    String sql = "INSERT INTO curtida (id_usuario, id_musica) VALUES (?, ?) "
               + "ON CONFLICT DO NOTHING";

    try (PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setInt(1, idUsuario);
        ps.setInt(2, idMusica);
        ps.executeUpdate();
    }
}

public static void descurtir(Connection c, int idUsuario, int idMusica)
        throws SQLException {

    String sql = "DELETE FROM curtida WHERE id_usuario = ? AND id_musica = ?";

    try (PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setInt(1, idUsuario);
        ps.setInt(2, idMusica);
        ps.executeUpdate();
    }
}    

public static void removerDaPlaylist(Connection c, int idUsuario,
                                     int idPlaylist, int idMusica)
        throws SQLException {

    // só remove se a Lista pertencer ao usuário conectado
    String sql = "DELETE FROM playlist_musica "
               + "WHERE id_playlist = ? AND id_musica = ? "
               + "AND id_playlist IN "
               + "(SELECT id_playlist FROM playlist WHERE id_usuario = ?)";

    try (PreparedStatement ps = c.prepareStatement(sql)) {
        ps.setInt(1, idPlaylist);
        ps.setInt(2, idMusica);
        ps.setInt(3, idUsuario);
        ps.executeUpdate();
    }
}
    

}
