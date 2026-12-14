package Telas_Painel;

import Dados.Conexao;
import Dados.Faixa;
import Dados.SessaoUsuario;
import java.awt.Component;
import java.awt.Dimension;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import java.util.HashMap;
import java.util.Map;

public class Tela_MenuListas extends javax.swing.JPanel {
    private final Map<Integer, Tela_ResultadoPesqAddLista> cartoes = new HashMap<>();
    
    private Runnable acaoVoltar;
    private Runnable acaoCriar;
    private Faixa faixa;
    private int versao = 0;

    public Tela_MenuListas() {
        initComponents();

        // o initComponents fixa o jPanel1 em 480x410; sem isso a rolagem não funciona
        jPanel1.setPreferredSize(null);
        jPanel1.setLayout(new BoxLayout(jPanel1, BoxLayout.Y_AXIS));
        jPanel1.setBackground(jScrollPane1.getBackground());

        jBVoltar.addActionListener(e -> {
            if (acaoVoltar != null) acaoVoltar.run();
        });

        jBCriarLista.addActionListener(e -> {
            if (acaoCriar != null) acaoCriar.run();
        });

        jBPesq.addActionListener(e -> carregarListas());
        jTextPesquisa.addActionListener(e -> carregarListas());
    }

    public void setAcaoVoltar(Runnable acao) {
        this.acaoVoltar = acao;
    }

    public void setAcaoCriar(Runnable acao) {
        this.acaoCriar = acao;
    }

    /** Define qual música será salva na Lista escolhida. */
    public void setFaixa(Faixa faixa) {
        this.faixa = faixa;
        jTextPesquisa.setText("");
    }

    public void carregarListas() {

        Integer idUsuarioObj = SessaoUsuario.getIdUsuario();
        if (idUsuarioObj == null) return;

        final int idUsuario = idUsuarioObj;
        final String termo = jTextPesquisa.getText().trim();
        final int versaoAtual = ++versao;
        final int idMusica = (faixa != null) ? faixa.id : -1;

        new SwingWorker<List<Object[]>, Void>() {

            @Override
            protected List<Object[]> doInBackground() throws Exception {
                List<Object[]> resultado = new ArrayList<>();

                String sql = "SELECT p.id_playlist, p.nome, p.icone, "
                            + "EXISTS (SELECT 1 FROM playlist_musica pm "
                            + "        WHERE pm.id_playlist = p.id_playlist "
                            + "        AND pm.id_musica = ?) AS ja_tem "
                            + "FROM playlist p "
                            + "WHERE p.id_usuario = ? AND p.nome ILIKE ? "
                            + "ORDER BY p.criada_em DESC";

                try (Connection c = Conexao.abrir();
                     PreparedStatement ps = c.prepareStatement(sql)) {

                    ps.setInt(1, idMusica);
                    ps.setInt(2, idUsuario);
                    ps.setString(3, "%" + termo + "%");

                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            resultado.add(new Object[]{
                                rs.getInt("id_playlist"),
                                rs.getString("nome"),
                                rs.getString("icone"),
                                rs.getBoolean("ja_tem")
                            });
                        }
                    }
                }
                return resultado;
            }

            @Override
            protected void done() {
                // se uma busca mais nova já foi disparada, ignora esta
                if (versaoAtual != versao) return;

                try {
                    List<Object[]> listas = get();

                    jPanel1.removeAll();
                    cartoes.clear();

                    if (listas.isEmpty()) {
                        JLabel vazio = new JLabel(
                            "Nenhuma Lista encontrada. Use \"Criar Lista\".");
                        vazio.setAlignmentX(Component.LEFT_ALIGNMENT);
                        jPanel1.add(vazio);
                    } else {
                        for (Object[] l : listas) {

                            Tela_ResultadoPesqAddLista item =
                                new Tela_ResultadoPesqAddLista(
                                    (Integer) l[0],
                                    (String) l[1],
                                    (String) l[2],
                                    idLista -> salvarNaLista(idLista)
                                );

                            item.setAlignmentX(Component.LEFT_ALIGNMENT);
                            item.setSalvarVisivel(!(Boolean) l[3]);
                            cartoes.put((Integer) l[0], item);
                            item.setMaximumSize(
                                new Dimension(Integer.MAX_VALUE, 100));

                            jPanel1.add(item);
                            jPanel1.add(Box.createVerticalStrut(8));
                        }
                    }

                    jPanel1.revalidate();
                    jPanel1.repaint();

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(Tela_MenuListas.this,
                        "Erro ao carregar as Listas: " + ex.getMessage());
                }
            }

        }.execute();
    }

    private void salvarNaLista(int idPlaylist) {

        if (faixa == null) return;

        final int idMusica = faixa.id;

        new SwingWorker<Boolean, Void>() {

            @Override
            protected Boolean doInBackground() throws Exception {

                try (Connection c = Conexao.abrir()) {

                    String existe = "SELECT 1 FROM playlist_musica "
                                  + "WHERE id_playlist = ? AND id_musica = ?";

                    try (PreparedStatement ps = c.prepareStatement(existe)) {
                        ps.setInt(1, idPlaylist);
                        ps.setInt(2, idMusica);

                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                return false;   // já está na Lista
                            }
                        }
                    }

                    String insere = "INSERT INTO playlist_musica "
                                  + "(id_playlist, id_musica) VALUES (?, ?)";

                    try (PreparedStatement ps = c.prepareStatement(insere)) {
                        ps.setInt(1, idPlaylist);
                        ps.setInt(2, idMusica);
                        ps.executeUpdate();
                    }

                    return true;
                }
            }

            @Override
            protected void done() {
                try {
                    boolean adicionada = get();
                    Tela_ResultadoPesqAddLista cartao = cartoes.get(idPlaylist);
                    if (cartao != null) {
                        cartao.setSalvarVisivel(false);
                    }

                    JOptionPane.showMessageDialog(Tela_MenuListas.this,
                        adicionada
                            ? "Música adicionada à Lista."
                            : "Essa música já está nesta Lista.");

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(Tela_MenuListas.this,
                        "Erro ao salvar na Lista: " + ex.getMessage());
                }
            }

        }.execute();
    }
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTextPesquisa = new javax.swing.JTextField();
        jBPesq = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jBVoltar = new javax.swing.JButton();
        jBCriarLista = new javax.swing.JButton();

        jTextPesquisa.setFont(new java.awt.Font("Arial Black", 0, 12)); // NOI18N

        jBPesq.setText("Pesquisar");
        jBPesq.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        jPanel1.setPreferredSize(new java.awt.Dimension(480, 410));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 810, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 509, Short.MAX_VALUE)
        );

        jScrollPane1.setViewportView(jPanel1);

        jLabel1.setFont(new java.awt.Font("Adwaita Sans", 1, 18)); // NOI18N
        jLabel1.setText("Salvar em:");

        jBVoltar.setText("Voltar");

        jBCriarLista.setText("Criar Lista");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jBVoltar)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jTextPesquisa, javax.swing.GroupLayout.PREFERRED_SIZE, 317, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jBPesq, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jBCriarLista)))
                        .addGap(0, 233, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jBVoltar)
                .addGap(18, 18, 18)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextPesquisa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jBPesq)
                    .addComponent(jBCriarLista))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 515, Short.MAX_VALUE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jBCriarLista;
    private javax.swing.JButton jBPesq;
    private javax.swing.JButton jBVoltar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField jTextPesquisa;
    // End of variables declaration//GEN-END:variables
}
