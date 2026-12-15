/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Telas_Painel;

import Dados.Conexao;
import Dados.SenhaUtil;
import Dados.SessaoUsuario;
import Dados.Usuario;
import Dados.UsuarioDAO;
import java.awt.Image;
import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

/** Formulário em que o administrador edita nome, e-mail e senha de um usuário. */
public class Tela_ADMEditarUsuario extends javax.swing.JPanel {

    private final Usuario usuario;
    private final Runnable aoSalvar;

    /** @param aoSalvar chamado depois que a edição for gravada (ex.: fechar o diálogo) */
    public Tela_ADMEditarUsuario(Usuario usuario, Runnable aoSalvar) {
        initComponents();
        this.usuario = usuario;
        this.aoSalvar = aoSalvar;

        jTNomeUsuario.setText(usuario.nome);
        jLEmailAtual.setText(usuario.email);
        jTEmailNovo.setText("");
        jTEmailNovo.setToolTipText("Deixe em branco para manter o e-mail atual");
        jTNovaSenha.setToolTipText("Deixe em branco para manter a senha atual");

        jCheckADM.setSelected(usuario.admin);

        // o administrador não pode tirar o próprio acesso de ADM (evita ficar sem nenhum)
        Integer logado = SessaoUsuario.getIdUsuario();
        if (logado != null && logado == usuario.id) {
            jCheckADM.setEnabled(false);
            jCheckADM.setToolTipText("Você não pode alterar o seu próprio perfil de administrador.");
        }
        jBConfirmar.addActionListener(e -> salvar());
        carregarFoto();
    }

    private void carregarFoto() {
        jLImagem.setText(usuario.nome == null || usuario.nome.isEmpty()
                ? "?" : usuario.nome.substring(0, 1).toUpperCase());

        if (usuario.fotoPerfil == null || usuario.fotoPerfil.isBlank()
                || !new File(usuario.fotoPerfil).exists()) return;

        ImageIcon original = new ImageIcon(usuario.fotoPerfil);
        if (original.getIconWidth() <= 0) return;

        jLImagem.setIcon(new ImageIcon(
            original.getImage().getScaledInstance(96, 96, Image.SCALE_SMOOTH)));
        jLImagem.setText("");
    }

    private void salvar() {

        final String nome = jTNomeUsuario.getText().trim();
        final String novoEmail = jTEmailNovo.getText().trim();
        final String email = novoEmail.isEmpty() ? usuario.email : novoEmail;
                final char[] senha = jTNovaSenha.getText().toCharArray();
        final char[] confirmar = jTConfirmarNovaSenha.getText().toCharArray();
        final boolean admin = jCheckADM.isSelected();

        String erro = null;

        if (nome.isEmpty()) {
            erro = "O nome não pode ficar vazio.";
        } else if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            erro = "Informe um e-mail válido.";
        } else if (!Arrays.equals(senha, confirmar)) {
            erro = "A nova senha e a confirmação precisam ser iguais.";
        }

        if (erro != null) {
            Arrays.fill(senha, '\0');
            Arrays.fill(confirmar, '\0');
            JOptionPane.showMessageDialog(this, erro, "Dados inválidos",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        jBConfirmar.setEnabled(false);

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() throws Exception {
                // o hash da senha é lento de propósito: fora da thread da tela
                String hash = senha.length == 0 ? null : SenhaUtil.gerarHash(senha);

                try (Connection c = Conexao.abrir()) {
                    UsuarioDAO.atualizar(c, usuario.id, nome, email, hash, admin);
                }
                return null;
            }

            @Override
            protected void done() {
                Arrays.fill(senha, '\0');
                Arrays.fill(confirmar, '\0');
                jBConfirmar.setEnabled(true);

                try {
                    get();

                    // se o admin editou a própria conta, mantém a sessão em dia
                    Integer logado = SessaoUsuario.getIdUsuario();
                    if (logado != null && logado == usuario.id) {
                        SessaoUsuario.iniciarSessao(usuario.id, nome, email,
                                SessaoUsuario.isAdmin(), SessaoUsuario.getAno());
                    }

                    JOptionPane.showMessageDialog(Tela_ADMEditarUsuario.this,
                            "Usuário atualizado com sucesso!");
                    if (aoSalvar != null) aoSalvar.run();

                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    String msg = (causa instanceof SQLException
                            && "23505".equals(((SQLException) causa).getSQLState()))
                        ? "Este e-mail já está cadastrado para outro usuário."
                        : "Erro ao atualizar usuário: " + causa.getMessage();

                    JOptionPane.showMessageDialog(Tela_ADMEditarUsuario.this, msg,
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

        jLImagem = new javax.swing.JLabel();
        jTNomeUsuario = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLEmailAtual = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jTEmailNovo = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jTNovaSenha = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jTConfirmarNovaSenha = new javax.swing.JTextField();
        jBConfirmar = new javax.swing.JButton();
        jCheckADM = new javax.swing.JCheckBox();

        jLImagem.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLImagem.setText("Imagem");
        jLImagem.setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jTNomeUsuario.setText("Nome do Usuário");

        jLabel1.setFont(new java.awt.Font("Noto Sans", 1, 18)); // NOI18N
        jLabel1.setText("Email:");

        jLabel2.setFont(new java.awt.Font("Noto Sans", 0, 12)); // NOI18N
        jLabel2.setText("Email Atual:");

        jLEmailAtual.setText("Email");

        jLabel3.setFont(new java.awt.Font("Noto Sans", 0, 12)); // NOI18N
        jLabel3.setText("Novo Email:");

        jLabel4.setFont(new java.awt.Font("Noto Sans", 1, 18)); // NOI18N
        jLabel4.setText("Senha:");

        jLabel5.setFont(new java.awt.Font("Noto Sans", 0, 12)); // NOI18N
        jLabel5.setText("Nova Senha:");

        jLabel6.setFont(new java.awt.Font("Noto Sans", 0, 12)); // NOI18N
        jLabel6.setText("Confirmar Senha:");

        jBConfirmar.setText("Confirmar Edição");

        jCheckADM.setFont(new java.awt.Font("Adwaita Sans", 1, 18)); // NOI18N
        jCheckADM.setText("ADM");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(253, 253, 253)
                        .addComponent(jBConfirmar, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jTConfirmarNovaSenha))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTNovaSenha))
                            .addComponent(jLabel4)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLImagem, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jTNomeUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 341, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jCheckADM, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(jLabel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jLEmailAtual, javax.swing.GroupLayout.PREFERRED_SIZE, 355, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(jLabel3)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(jTEmailNovo, javax.swing.GroupLayout.PREFERRED_SIZE, 390, javax.swing.GroupLayout.PREFERRED_SIZE))))))
                .addContainerGap(210, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jTNomeUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jCheckADM))
                    .addComponent(jLImagem, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(35, 35, 35)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jLEmailAtual))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jTEmailNovo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(62, 62, 62)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(jTNovaSenha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jTConfirmarNovaSenha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 101, Short.MAX_VALUE)
                .addComponent(jBConfirmar, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jBConfirmar;
    private javax.swing.JCheckBox jCheckADM;
    private javax.swing.JLabel jLEmailAtual;
    private javax.swing.JLabel jLImagem;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JTextField jTConfirmarNovaSenha;
    private javax.swing.JTextField jTEmailNovo;
    private javax.swing.JTextField jTNomeUsuario;
    private javax.swing.JTextField jTNovaSenha;
    // End of variables declaration//GEN-END:variables
}
