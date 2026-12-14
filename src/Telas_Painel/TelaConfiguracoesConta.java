/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Telas_Painel;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import Dados.Conexao;
import Dados.SessaoUsuario;
import Dados.SenhaUtil;
import Telas_Perfil.Tela_Login;
import java.awt.Window;
import javax.swing.SwingUtilities;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;

import javax.swing.JOptionPane;


/**
 *
 * @author CCE
 */
public class TelaConfiguracoesConta extends javax.swing.JPanel {

    /**
     * Creates new form TelaConfiguracoesConta
     */
    public TelaConfiguracoesConta() {
        initComponents();
        // Ícone de voltar
    FlatSVGIcon iconeVoltar = new FlatSVGIcon(
        getClass().getResource("/imagens/seta-esquerda2.svg")
    ).derive(20, 20);

    iconeVoltar.setColorFilter(
        new FlatSVGIcon.ColorFilter(
            color -> java.awt.Color.WHITE
        )
    );

    btVoltar.setIcon(iconeVoltar);

    // Ações dos botões
    btMudarSenha.addActionListener(e -> mudarSenha());
    btMudarNome.addActionListener(e -> mudarNome());
    btMudarEmail.addActionListener(e -> mudarEmail());
    
    }
    
    
private void mudarEmail() {

    String novoEmail = tfNovoEmail.getText().trim();
    String confirmarEmail = tfNovoEmail2.getText().trim();

    if (novoEmail.isEmpty() || confirmarEmail.isEmpty()) {
        JOptionPane.showMessageDialog(
            this,
            "Preencha todos os campos!",
            "Atenção",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    if (!novoEmail.equals(confirmarEmail)) {
        JOptionPane.showMessageDialog(
            this,
            "Os e-mails não coincidem!",
            "Erro",
            JOptionPane.ERROR_MESSAGE
        );
        return;
    }

    if (!novoEmail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
        JOptionPane.showMessageDialog(
            this,
            "Digite um endereço de e-mail válido!",
            "E-mail inválido",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    int resposta = JOptionPane.showConfirmDialog(
        this,
        "Deseja realmente alterar seu e-mail para:\n\n"
        + novoEmail + "?",
        "Confirmar alteração de e-mail",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.QUESTION_MESSAGE
    );

    if (resposta != JOptionPane.YES_OPTION) {
        return;
    }

    Integer idUsuario = SessaoUsuario.getIdUsuario();

    if (idUsuario == null) {
        JOptionPane.showMessageDialog(this, "Usuário não identificado!");
        return;
    }

    String sql = "UPDATE usuario SET email = ? WHERE id_usuario = ?";

    try (Connection conexao = Conexao.abrir();
         PreparedStatement comando = conexao.prepareStatement(sql)) {

        comando.setString(1, novoEmail);
        comando.setInt(2, idUsuario);

        int linhas = comando.executeUpdate();

        if (linhas > 0) {

            SessaoUsuario.atualizarEmail(novoEmail);

            JOptionPane.showMessageDialog(
        this,"E-mail alterado com sucesso!\n"+ "Faça login novamente com seu novo e-mail.","Sucesso",JOptionPane.INFORMATION_MESSAGE
              );
        
            tfNovoEmail.setText("");
            tfNovoEmail2.setText("");
            voltarParaLogin();

        } else {
            JOptionPane.showMessageDialog(
                this,
                "Não foi possível alterar o e-mail."
            );
        }

    } catch (SQLException e) {

        if ("23505".equals(e.getSQLState())) {

            JOptionPane.showMessageDialog(
                this,
                "Este e-mail já está cadastrado!",
                "E-mail existente",
                JOptionPane.WARNING_MESSAGE
            );

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Erro ao alterar e-mail: " + e.getMessage(),
                "Erro",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}

    
    
private void mudarNome() {

    String novoNome = tfNovoNome.getText().trim();
    String confirmarNome = tfNovoNome2.getText().trim();

    if (novoNome.isEmpty() || confirmarNome.isEmpty()) {
        JOptionPane.showMessageDialog(
            this,
            "Preencha todos os campos!",
            "Atenção",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    if (!novoNome.equals(confirmarNome)) {
        JOptionPane.showMessageDialog(
            this,
            "Os nomes não coincidem!",
            "Erro",
            JOptionPane.ERROR_MESSAGE
        );
        return;
    }

    int resposta = JOptionPane.showConfirmDialog(
        this,
        "Deseja realmente mudar seu nome para:\n\n"
        + novoNome + "?",
        "Confirmar alteração de nome",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.QUESTION_MESSAGE
    );

    if (resposta != JOptionPane.YES_OPTION) {
        return;
    }

    Integer idUsuario = SessaoUsuario.getIdUsuario();

    if (idUsuario == null) {
        JOptionPane.showMessageDialog(this, "Usuário não identificado!");
        return;
    }

    String sql = "UPDATE usuario SET nome = ? WHERE id_usuario = ?";

    try (Connection conexao = Conexao.abrir();
         PreparedStatement comando = conexao.prepareStatement(sql)) {

        comando.setString(1, novoNome);
        comando.setInt(2, idUsuario);

        int linhas = comando.executeUpdate();

        if (linhas > 0) {

            SessaoUsuario.atualizarNome(novoNome);

            JOptionPane.showMessageDialog(
                this,
                "Nome alterado com sucesso!",
                "Sucesso",
                JOptionPane.INFORMATION_MESSAGE
            );

            tfNovoNome.setText("");
            tfNovoNome2.setText("");

        } else {
            JOptionPane.showMessageDialog(
                this,
                "Não foi possível alterar o nome."
            );
        }

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Erro ao alterar nome: " + e.getMessage(),
            "Erro",
            JOptionPane.ERROR_MESSAGE
        );
    }
}

    
    
private void mudarSenha() {

    String novaSenha = tfNovaSenha.getText();
    String confirmarSenha = tfNovaSenha2.getText();

    if (novaSenha.isEmpty() || confirmarSenha.isEmpty()) {
        JOptionPane.showMessageDialog(
            this,
            "Preencha todos os campos!",
            "Atenção",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    if (!novaSenha.equals(confirmarSenha)) {
        JOptionPane.showMessageDialog(
            this,
            "As senhas não coincidem!",
            "Erro",
            JOptionPane.ERROR_MESSAGE
        );
        return;
    }

    if (novaSenha.length() < 8) {
        JOptionPane.showMessageDialog(
            this,
            "A senha deve possuir pelo menos 8 caracteres.",
            "Senha inválida",
            JOptionPane.WARNING_MESSAGE
        );
        return;
    }

    int resposta = JOptionPane.showConfirmDialog(
        this,
        "Deseja realmente alterar sua senha?",
        "Confirmar alteração",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.QUESTION_MESSAGE
    );

    if (resposta != JOptionPane.YES_OPTION) {
        return;
    }

    Integer idUsuario = SessaoUsuario.getIdUsuario();

    if (idUsuario == null) {
        JOptionPane.showMessageDialog(this, "Usuário não identificado!");
        return;
    }

    char[] senha = novaSenha.toCharArray();

    try {
        String hash = SenhaUtil.gerarHash(senha);

        String sql = "UPDATE usuario SET senha_hash = ? "
                   + "WHERE id_usuario = ?";

        try (Connection conexao = Conexao.abrir();
             PreparedStatement comando =
                 conexao.prepareStatement(sql)) {

            comando.setString(1, hash);
            comando.setInt(2, idUsuario);

            int linhas = comando.executeUpdate();

            if (linhas > 0) {

    JOptionPane.showMessageDialog(
        this,
        "Senha alterada com sucesso!\n"
        + "Faça login novamente com sua nova senha.",
        "Sucesso",
        JOptionPane.INFORMATION_MESSAGE
             );
                 
                tfNovaSenha.setText("");
                tfNovaSenha2.setText("");
                voltarParaLogin();

            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Não foi possível alterar a senha."
                );
            }
        }

    } catch (Exception e) {

        JOptionPane.showMessageDialog(
            this,
            "Erro ao alterar senha: " + e.getMessage(),
            "Erro",
            JOptionPane.ERROR_MESSAGE
        );

    } finally {
        Arrays.fill(senha, '\0');
    }
}


private void voltarParaLogin() {

    // Encerra a sessão atual
    SessaoUsuario.encerrarSessao();

    // Localiza a janela principal (Dashboard)
    Window janela = SwingUtilities.getWindowAncestor(this);

    // Fecha o Dashboard
    if (janela != null) {
        janela.dispose();
    }

    // Abre a tela de login
    Tela_Login login = new Tela_Login();
    login.setVisible(true);
}



    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lbMudarSenha = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        tfNovaSenha = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        tfNovaSenha2 = new javax.swing.JTextField();
        btVoltar = new javax.swing.JButton();
        btMudarSenha = new javax.swing.JButton();
        lbMudarNome = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        tfNovoNome = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        tfNovoNome2 = new javax.swing.JTextField();
        btMudarNome = new javax.swing.JButton();
        lbMudarEmail = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        tfNovoEmail = new javax.swing.JTextField();
        tfNovoEmail2 = new javax.swing.JTextField();
        btMudarEmail = new javax.swing.JButton();
        jSeparator1 = new javax.swing.JSeparator();
        jSeparator2 = new javax.swing.JSeparator();

        lbMudarSenha.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lbMudarSenha.setText("Mudar Senha");

        jLabel2.setForeground(new java.awt.Color(255, 51, 51));
        jLabel2.setText("Nova Senha");

        jLabel3.setBackground(new java.awt.Color(255, 255, 255));
        jLabel3.setForeground(new java.awt.Color(255, 51, 51));
        jLabel3.setText("Confirmar Nova Senha");

        btVoltar.setText("Voltar");
        btVoltar.addActionListener(this::btVoltarActionPerformed);

        btMudarSenha.setText("Mudar Senha");
        btMudarSenha.addActionListener(this::btMudarSenhaActionPerformed);

        lbMudarNome.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lbMudarNome.setText("Mudar Nome");

        jLabel5.setForeground(new java.awt.Color(255, 51, 51));
        jLabel5.setText("Novo Nome");

        jLabel6.setForeground(new java.awt.Color(255, 51, 51));
        jLabel6.setText("Confirmar Novo Nome");

        btMudarNome.setText("Mudar Nome");

        lbMudarEmail.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lbMudarEmail.setText("Mudar Email");

        jLabel7.setForeground(new java.awt.Color(255, 51, 51));
        jLabel7.setText("Novo Email");

        jLabel8.setForeground(new java.awt.Color(255, 51, 51));
        jLabel8.setText("Confirmar Novo Email");

        btMudarEmail.setText("Mudar Email");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(tfNovoEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbMudarEmail)
                            .addComponent(jLabel8)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(11, 11, 11)
                                .addComponent(btMudarEmail))))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(lbMudarNome)
                        .addGap(39, 39, 39))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(3, 3, 3)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btVoltar)
                                .addGap(204, 204, 204)
                                .addComponent(lbMudarSenha)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2)
                                    .addComponent(jLabel3))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(tfNovaSenha, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(tfNovaSenha2, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(70, 70, 70))))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5))
                        .addGap(26, 26, 26)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(tfNovoNome2, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(tfNovoNome, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(tfNovoEmail2, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(15, 15, 15))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(btMudarSenha)
                        .addGap(48, 48, 48))))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btMudarNome, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(52, 52, 52))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jSeparator2, javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 647, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btVoltar)
                    .addComponent(lbMudarSenha))
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(tfNovaSenha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(4, 4, 4)
                .addComponent(btMudarSenha)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(tfNovaSenha2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lbMudarNome)
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(tfNovoNome, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addGap(9, 9, 9)
                .addComponent(btMudarNome)
                .addGap(4, 4, 4)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(tfNovoNome2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 39, Short.MAX_VALUE)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lbMudarEmail)
                .addGap(37, 37, 37)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(tfNovoEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8)
                    .addComponent(tfNovoEmail2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(36, 36, 36)
                .addComponent(btMudarEmail)
                .addGap(33, 33, 33))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btVoltarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btVoltarActionPerformed
        Tela_FotoPerfil perfil = new Tela_FotoPerfil();

    Tela_Conta telaConta = (Tela_Conta)
        javax.swing.SwingUtilities.getAncestorOfClass(
            Tela_Conta.class, this
        );

    if (telaConta != null) {
        telaConta.mostrarPainel(perfil);
    }
    
    }//GEN-LAST:event_btVoltarActionPerformed

    private void btMudarSenhaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btMudarSenhaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btMudarSenhaActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btMudarEmail;
    private javax.swing.JButton btMudarNome;
    private javax.swing.JButton btMudarSenha;
    private javax.swing.JButton btVoltar;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JLabel lbMudarEmail;
    private javax.swing.JLabel lbMudarNome;
    private javax.swing.JLabel lbMudarSenha;
    private javax.swing.JTextField tfNovaSenha;
    private javax.swing.JTextField tfNovaSenha2;
    private javax.swing.JTextField tfNovoEmail;
    private javax.swing.JTextField tfNovoEmail2;
    private javax.swing.JTextField tfNovoNome;
    private javax.swing.JTextField tfNovoNome2;
    // End of variables declaration//GEN-END:variables
}
