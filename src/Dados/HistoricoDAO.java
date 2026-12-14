package Dados;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class HistoricoDAO {

    public static class ListaResumo {
        public int id;
        public String nome;
        public String icone;
    }

    public static void registrarMusica(Connection c, int idUsuario, int idMusica)
            throws SQLException {

        String sql = "INSERT INTO historico_musica (id_usuario, id_musica, ouvida_em) "
                   + "VALUES (?, ?, NOW()) "
                   + "ON CONFLICT (id_usuario, id_musica) "
                   + "DO UPDATE SET ouvida_em = NOW()";

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idMusica);
            ps.executeUpdate();
        }
    }

    public static void registrarPlaylist(Connection c, int idUsuario, int idPlaylist)
            throws SQLException {

        // só registra se a Lista pertencer ao usuário
        String sql = "INSERT INTO historico_playlist (id_usuario, id_playlist, acessada_em) "
                   + "SELECT ?, p.id_playlist, NOW() FROM playlist p "
                   + "WHERE p.id_playlist = ? AND p.id_usuario = ? "
                   + "ON CONFLICT (id_usuario, id_playlist) "
                   + "DO UPDATE SET acessada_em = NOW()";

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idPlaylist);
            ps.setInt(3, idUsuario);
            ps.executeUpdate();
        }
    }

    public static List<Faixa> listarUltimasMusicas(Connection c, int idUsuario, int limite)
            throws SQLException {

        String sql =
            "SELECT m.id_musica, m.nome, m.duracao_seg, " +
            "m.caminho_arquivo, m.letra_sincronizada, " +
            "al.nome AS album, al.capa, ar.nome AS artista " +
            "FROM historico_musica h " +
            "JOIN musica m ON m.id_musica = h.id_musica " +
            "JOIN album al ON al.id_album = m.id_album " +
            "JOIN artista ar ON ar.id_artista = al.id_artista " +
            "WHERE h.id_usuario = ? " +
            "ORDER BY h.ouvida_em DESC " +
            "LIMIT ?";

        List<Faixa> lista = new ArrayList<>();

        try (PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.setInt(2, limite);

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

    public static List<ListaResumo> listarUltimasListas(Connection c, int idUsuario, int limite)
            throws SQLException {

        String sql =
            "SELECT p.id_playlist, p.nome, p.icone " +
            "FROM historico_playlist h " +
            "JOIN playlist p ON p.id_playlist = h.id_playlist " +
            "WHERE h.id_usuario = ? " +
            "ORDER BY h.acessada_em DESC " +
            "LIMIT ?";

        List<ListaResumo> lista = new ArrayList<>();

        try (PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.setInt(2, limite);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ListaResumo l = new ListaResumo();

                    l.id = rs.getInt("id_playlist");
                    l.nome = rs.getString("nome");
                    l.icone = rs.getString("icone");

                    lista.add(l);
                }
            }
        }

        return lista;
    }
}