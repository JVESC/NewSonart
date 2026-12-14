/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Telas_Painel;
import Dados.Conexao;
import Dados.SessaoUsuario;

import java.awt.Dimension;
import java.awt.Image;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.ComponentOrientation;
import java.awt.Point;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import javax.swing.Box;
import java.util.function.IntConsumer;
/**
 *
 * @author jvitor
 */
public class Tela_Biblioteca extends javax.swing.JPanel {

    /**
     * Creates new form Tela_Biblioteca
     */
    private Runnable acaoCriar;
    private IntConsumer acaoEditar;
    private IntConsumer acaoExcluir;
    private IntConsumer acaoAbrir;
    private Runnable acaoAbrirCurtidas;
    
    public void setAcaoAbrirLista(IntConsumer abrir) {
    this.acaoAbrir = abrir;
    }
    
    
    public void setAcoesPlaylist(IntConsumer editar, IntConsumer excluir) {
    this.acaoEditar = editar;
    this.acaoExcluir = excluir;
}
    
    public Tela_Biblioteca() {
    initComponents();

    jPanel1.setLayout(new GridBagLayout());

    jScrollPane1.setHorizontalScrollBarPolicy(
        javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
    );
    jBCurtidas.addActionListener(e -> {
    if (acaoAbrirCurtidas != null) {
        acaoAbrirCurtidas.run();
    }
});
}
    
    public void setAcaoCriar(Runnable acao) {
    this.acaoCriar = acao;
    }
    public void setAcaoAbrirCurtidas(Runnable acao) {
    this.acaoAbrirCurtidas = acao;
}
    public void atualizarBiblioteca() {

        jPanel1.removeAll();
        jPanel1.setLayout(new GridBagLayout());

        if (!SessaoUsuario.estaLogado()
                || SessaoUsuario.getIdUsuario() == null) {

            jPanel1.setPreferredSize(new Dimension(774, 464));
            jPanel1.revalidate();
            jPanel1.repaint();
            return;
        }

        String sql = "SELECT id_playlist, nome, icone "
                + "FROM playlist "
                + "WHERE id_usuario = ? "
                + "ORDER BY criada_em DESC";

        int quantidade = 0;

        try (Connection con = Conexao.abrir();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, SessaoUsuario.getIdUsuario());

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {

                    int id = rs.getInt("id_playlist");
                    String nome = rs.getString("nome");
                    String caminho = rs.getString("icone");

                    Tela_IconListaRepro Lista = new Tela_IconListaRepro();
                    Lista.configurarPlaylist(id, nome, caminho);
                    
                    Lista.setAcaoAbrirLista(() -> {
                        if (acaoAbrir != null) {
                            acaoAbrir.accept(id);
                        }
                    });
                    
                    Lista.setAcoesMenu(
                        () -> {
                            if (acaoEditar != null) {
                                acaoEditar.accept(id);
                            }
                        },
                        () -> {
                            if (acaoExcluir != null) {
                                acaoExcluir.accept(id);
                            }
                        }
                    );

                    GridBagConstraints gbc = new GridBagConstraints();

                    gbc.gridx = quantidade % 3;
                    gbc.gridy = quantidade / 3;

                    gbc.insets = new Insets(8, 8, 8, 8);
                    gbc.anchor = GridBagConstraints.NORTHWEST;
                    gbc.fill = GridBagConstraints.NONE;
                    gbc.weightx = 0;
                    gbc.weighty = 0;

                    jPanel1.add(Lista, gbc);

                    quantidade++;
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Erro ao carregar as Listas de Reprodução: " + e.getMessage());
        }

        int linhas = (quantidade + 2) / 3;

        // Espaço flexível abaixo das playlists
        GridBagConstraints espaco = new GridBagConstraints();

        espaco.gridx = 0;
        espaco.gridy = linhas;
        espaco.gridwidth = 3;
        espaco.weightx = 1;
        espaco.weighty = 1;
        espaco.fill = GridBagConstraints.BOTH;

        jPanel1.add(Box.createGlue(), espaco);

        int altura = Math.max(464, linhas * 251 + 16);

        jPanel1.setPreferredSize(new Dimension(774, altura));

        jPanel1.revalidate();
        jPanel1.repaint();

        jScrollPane1.getViewport().setViewPosition(new Point(0, 0));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jBCurtidas = new javax.swing.JButton();
        jBCriar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel1 = new javax.swing.JPanel();

        jBCurtidas.setText("Curtidas");
        jBCurtidas.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));

        jBCriar.setText("Criar");
        jBCriar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        jBCriar.addActionListener(this::jBCriarActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 774, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 464, Short.MAX_VALUE)
        );

        jScrollPane1.setViewportView(jPanel1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jBCurtidas, javax.swing.GroupLayout.PREFERRED_SIZE, 780, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jBCriar)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(44, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jBCurtidas, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jBCriar, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents
    
    private void jBCriarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBCriarActionPerformed
        
    if (acaoCriar != null) {
        acaoCriar.run();
    }

    }//GEN-LAST:event_jBCriarActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jBCriar;
    private javax.swing.JButton jBCurtidas;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    // End of variables declaration//GEN-END:variables
}
