/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Telas_Painel;

import Dados.Conexao;
import Dados.SessaoUsuario;
import Dados.Usuario;
import Dados.UsuarioDAO;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.HierarchyEvent;
import java.sql.Connection;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/** Administração de usuários: pesquisar, editar e excluir. */
public class Tela_ADMUsuarios extends javax.swing.JPanel {

    public Tela_ADMUsuarios() {
        initComponents();

        // lista de resultados: um item embaixo do outro dentro do scroll
        jPanel1.setLayout(new BoxLayout(jPanel1, BoxLayout.Y_AXIS));
        jPanel1.setBackground(jScrollPane1.getBackground());
        jScrollPane1.getVerticalScrollBar().setUnitIncrement(16);

        jTPesquisa.setToolTipText("Nome ou e-mail (vazio lista todos)");

        jBPesquisa.addActionListener(e -> carregar());
        jTPesquisa.addActionListener(e -> carregar());

        // recarrega sempre que a seção aparece, para refletir o estado atual do banco
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                carregar();
            }
        });
    }

    private void carregar() {
        if (!SessaoUsuario.isAdmin()) return;

        final String termo = jTPesquisa.getText().trim();

        new SwingWorker<List<Usuario>, Void>() {

            @Override
            protected List<Usuario> doInBackground() throws Exception {
                try (Connection c = Conexao.abrir()) {
                    return UsuarioDAO.buscar(c, termo);
                }
            }

            @Override
            protected void done() {
                try {
                    mostrarLista(get());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(Tela_ADMUsuarios.this,
                            "Erro ao carregar usuários: " + ex.getMessage(),
                            "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void mostrarLista(List<Usuario> usuarios) {
        jPanel1.removeAll();

        if (usuarios.isEmpty()) {
            JLabel vazio = new JLabel("Nenhum usuário encontrado.");
            vazio.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            jPanel1.add(vazio);
        }

        for (Usuario u : usuarios) {
            Tela_ResultadoPesqADMUsuario linha = new Tela_ResultadoPesqADMUsuario(
                    u, this::editar, this::excluir);
            linha.setAlignmentX(Component.LEFT_ALIGNMENT);
            linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
            jPanel1.add(linha);
            jPanel1.add(Box.createVerticalStrut(8));
        }

        jPanel1.revalidate();
        jPanel1.repaint();
    }

    private void editar(Usuario u) {
        JDialog dialogo = new JDialog(SwingUtilities.getWindowAncestor(this),
                "Editar usuário", java.awt.Dialog.ModalityType.APPLICATION_MODAL);

        dialogo.setContentPane(new Tela_ADMEditarUsuario(u, () -> {
            dialogo.dispose();
            carregar();
        }));
        dialogo.pack();
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private void excluir(Usuario u) {
        Integer logado = SessaoUsuario.getIdUsuario();
        if (logado != null && logado == u.id) {
            JOptionPane.showMessageDialog(this, "Você não pode excluir a própria conta.");
            return;
        }

        int r = JOptionPane.showConfirmDialog(this,
                "Excluir o usuário \"" + u.nome + "\" (" + u.email + ")?\n"
              + "Suas playlists, curtidas e histórico também serão apagados.\n"
              + "Esta ação não pode ser desfeita.",
                "Excluir usuário", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() throws Exception {
                try (Connection c = Conexao.abrir()) {
                    UsuarioDAO.excluir(c, u.id);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    carregar();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(Tela_ADMUsuarios.this,
                            "Erro ao excluir usuário: " + ex.getMessage(),
                            "Erro", JOptionPane.ERROR_MESSAGE);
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

        jTPesquisa = new javax.swing.JTextField();
        jBPesquisa = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jPanel1 = new javax.swing.JPanel();

        jBPesquisa.setText("Pesquisa");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 697, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 591, Short.MAX_VALUE)
        );

        jScrollPane1.setViewportView(jPanel1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jTPesquisa, javax.swing.GroupLayout.PREFERRED_SIZE, 593, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jBPesquisa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTPesquisa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jBPesquisa))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jBPesquisa;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField jTPesquisa;
    // End of variables declaration//GEN-END:variables
}
