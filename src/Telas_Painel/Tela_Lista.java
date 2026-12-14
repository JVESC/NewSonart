/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Telas_Painel;
import Dados.Conexao;
import java.awt.Image;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import Dados.Faixa;
import Dados.FaixaDAO;
import Telas_Player.Tela_Play;
import java.awt.Component;
import java.awt.Dimension;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.SwingWorker;
/**
 *
 * @author jvitor
 */
public class Tela_Lista extends javax.swing.JPanel {
    private Runnable acaoVoltar;
    private Tela_Play player;
    private int idAtual;
    /**
     * Creates new form Tela_Lista
     */
    public Tela_Lista(Tela_Play player) {
    initComponents();

    this.player = player;

    jPanel1.setLayout(new BoxLayout(jPanel1, BoxLayout.Y_AXIS));
    jPanel1.setBackground(jScrollPane1.getBackground());

    jBVoltar.addActionListener(e -> {
        if (acaoVoltar != null) {
            acaoVoltar.run();
        }
    });
}
    
    public void setAcaoVoltar(Runnable acao) {
    this.acaoVoltar = acao;
}

public void carregarLista(int idPlaylist) {
    
    idAtual = idPlaylist;
    registrarAcesso(idPlaylist);
    String sql = "SELECT nome, icone FROM playlist "
               + "WHERE id_playlist = ? AND id_usuario = ?";

    try (Connection con = Conexao.abrir();
         PreparedStatement stmt = con.prepareStatement(sql)) {

        stmt.setInt(1, idPlaylist);
        stmt.setInt(2, Dados.SessaoUsuario.getIdUsuario());

        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                jLNomeLista.setText(rs.getString("nome"));

                String caminho = rs.getString("icone");

                if (caminho != null && !caminho.isBlank()
                        && new File(caminho).exists()) {

                    Image img = new ImageIcon(caminho).getImage()
                            .getScaledInstance(175, 175, Image.SCALE_SMOOTH);

                    jLImagem.setText("");
                    jLImagem.setIcon(new ImageIcon(img));
                } else {
                    jLImagem.setIcon(null);
                    jLImagem.setText("Sem imagem");
                }
            }
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
                "Erro ao carregar a Lista: " + e.getMessage());
    }
    carregarMusicas(idPlaylist);
}
private void registrarAcesso(int idPlaylist) {

    Integer idUsuarioObj = Dados.SessaoUsuario.getIdUsuario();
    if (idUsuarioObj == null) return;

    final int idUsuario = idUsuarioObj;

    new SwingWorker<Void, Void>() {

        @Override
        protected Void doInBackground() throws Exception {
            try (Connection c = Conexao.abrir()) {
                Dados.HistoricoDAO.registrarPlaylist(c, idUsuario, idPlaylist);
            }
            return null;
        }

        @Override
        protected void done() {
            try {
                get();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

    }.execute();
}

private void carregarMusicas(int idPlaylist) {

    jPanel1.removeAll();
    jPanel1.revalidate();
    jPanel1.repaint();

    new SwingWorker<List<Faixa>, Void>() {

        @Override
        protected List<Faixa> doInBackground() throws Exception {
            try (Connection c = Conexao.abrir()) {
                return FaixaDAO.listarPorPlaylist(c, idPlaylist);
            }
        }

        @Override
        protected void done() {
            // Se o usuário já abriu outra Lista, ignora este resultado
            if (idAtual != idPlaylist) {
                return;
            }

            try {
                List<Faixa> musicas = get();

                jPanel1.removeAll();

                if (musicas.isEmpty()) {
                    JLabel vazio = new JLabel("Esta Lista ainda não tem músicas.");
                    vazio.setAlignmentX(Component.LEFT_ALIGNMENT);
                    jPanel1.add(vazio);
                } else {
                    for (Faixa faixa : musicas) {

                       Tela_ResultadoPesqLista item =
                            new Tela_ResultadoPesqLista(
                                faixa, musicas, player,
                                () -> removerDaLista(idPlaylist, faixa));

                        item.setAlignmentX(Component.LEFT_ALIGNMENT);
                        item.setMaximumSize(
                            new Dimension(Integer.MAX_VALUE, 110));

                        jPanel1.add(item);
                        jPanel1.add(Box.createVerticalStrut(8));
                    }
                }

                jPanel1.revalidate();
                jPanel1.repaint();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(Tela_Lista.this,
                    "Erro ao carregar as músicas da Lista: " + ex.getMessage());
            }
        }

    }.execute();
}

private void removerDaLista(int idPlaylist, Faixa faixa) {

    Integer idUsuarioObj = Dados.SessaoUsuario.getIdUsuario();
    if (idUsuarioObj == null) return;

    final int idUsuario = idUsuarioObj;

    new SwingWorker<Void, Void>() {

        @Override
        protected Void doInBackground() throws Exception {
            try (Connection c = Conexao.abrir()) {
                FaixaDAO.removerDaPlaylist(c, idUsuario, idPlaylist, faixa.id);
            }
            return null;
        }

        @Override
        protected void done() {
            try {
                get();

                // só recarrega se a tela ainda mostra a mesma Lista
                if (idAtual == idPlaylist) {
                    carregarMusicas(idPlaylist);
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(Tela_Lista.this,
                    "Erro ao remover a música da Lista: " + ex.getMessage());
            }
        }

    }.execute();
}
    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLImagem = new javax.swing.JLabel();
        jLNomeLista = new javax.swing.JLabel();
        jBVoltar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel1 = new javax.swing.JPanel();
        jBClassificar = new javax.swing.JButton();

        jLImagem.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLImagem.setText("Imagem Lista");

        jLNomeLista.setFont(new java.awt.Font("Adwaita Sans", 1, 24)); // NOI18N
        jLNomeLista.setText("Nome da Lista");

        jBVoltar.setText("Voltar");
        jBVoltar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 777, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 417, Short.MAX_VALUE)
        );

        jScrollPane1.setViewportView(jPanel1);

        jBClassificar.setText("Classificar");
        jBClassificar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jBVoltar))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 783, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLImagem, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLNomeLista, javax.swing.GroupLayout.PREFERRED_SIZE, 596, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jBClassificar, javax.swing.GroupLayout.PREFERRED_SIZE, 154, javax.swing.GroupLayout.PREFERRED_SIZE))))))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addComponent(jBVoltar)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLImagem, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLNomeLista)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jBClassificar)
                        .addGap(39, 39, 39)))
                .addComponent(jScrollPane1))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jBClassificar;
    private javax.swing.JButton jBVoltar;
    private javax.swing.JLabel jLImagem;
    private javax.swing.JLabel jLNomeLista;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
