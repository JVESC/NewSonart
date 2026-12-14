/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package Telas_Painel;

import Dados.Conexao;
import Dados.ImportadorDrive;
import java.awt.Font;
import java.sql.Connection;
import java.util.List;
import javax.swing.SwingWorker;

public class Tela_ADMAddMusica extends javax.swing.JDialog {

    private final String pastaId;
    private boolean concluida = false;

    // construtor original (usado pelo main gerado pelo NetBeans)
    public Tela_ADMAddMusica(java.awt.Frame parent, boolean modal) {
        this(parent, modal, null);
    }

    public Tela_ADMAddMusica(java.awt.Frame parent, boolean modal, String pastaId) {
        super(parent, modal);
        initComponents();

        this.pastaId = pastaId;

        setTitle("Adicionar músicas");
        jTextArea1.setEditable(false);
        jTextArea1.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        jBConfirmar.setEnabled(false);
        jBConfirmar.addActionListener(e -> confirmar());

        setLocationRelativeTo(parent);

        if (pastaId != null) {
            carregarPrevia();
        } else {
            adicionar("Nenhuma pasta do Drive informada.");
        }
    }

    private void adicionar(String linha) {
        jTextArea1.append(linha + "\n");
        jTextArea1.setCaretPosition(jTextArea1.getDocument().getLength());
    }

    // ---------------------- prévia (não grava nada) ----------------------

    private void carregarPrevia() {

        adicionar("Lendo a pasta do Drive...");

        new SwingWorker<ImportadorDrive.Previa, Void>() {

            @Override
            protected ImportadorDrive.Previa doInBackground() throws Exception {
                try (Connection c = Conexao.abrir()) {
                    return ImportadorDrive.prever(c, pastaId);
                }
            }

            @Override
            protected void done() {
                try {
                    mostrarPrevia(get());
                } catch (Exception ex) {
                    jTextArea1.setText("");
                    adicionar("Não consegui ler a pasta: " + ex.getMessage());
                }
            }

        }.execute();
    }

    private void mostrarPrevia(ImportadorDrive.Previa p) {

        jTextArea1.setText("");

        int n = p.novas.size();

        if (n == 0) {
            adicionar("Nenhuma música nova para adicionar.");
        } else {
            adicionar(n + " música(s) nova(s) para adicionar:");
            int i = 1;
            for (String s : p.novas) {
                adicionar("  " + i++ + ". " + s);
            }
        }

        if (p.jaExistiam > 0) {
            adicionar("");
            adicionar(p.jaExistiam + " já cadastrada(s) (serão ignoradas).");
        }

        if (!p.foraDoPadrao.isEmpty()) {
            adicionar("");
            adicionar(p.foraDoPadrao.size()
                    + " arquivo(s) com nome fora do padrão (ficarão pendentes):");
            p.foraDoPadrao.forEach(s -> adicionar("  - " + s));
        }

        if (!p.naoSuportados.isEmpty()) {
            adicionar("");
            adicionar(p.naoSuportados.size()
                    + " arquivo(s) em formato não suportado (converta para MP3 ou M4A):");
            p.naoSuportados.forEach(s -> adicionar("  - " + s));
        }

        jTextArea1.setCaretPosition(0);

        if (n > 0) {
            jBConfirmar.setText("Adicionar " + n + " música(s)");
            jBConfirmar.setEnabled(true);
        }
    }

    // ---------------------- importação de verdade ----------------------

    private void confirmar() {

        if (concluida) {          // depois de terminar, o botão vira "Fechar"
            dispose();
            return;
        }

        jBConfirmar.setEnabled(false);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);   // não fechar no meio da importação
        jTextArea1.setText("");

        new SwingWorker<ImportadorDrive.Resultado, String>() {

            @Override
            protected ImportadorDrive.Resultado doInBackground() throws Exception {
                try (Connection c = Conexao.abrir()) {
                    return ImportadorDrive.importar(c, pastaId, msg -> publish(msg));
                }
            }

            @Override
            protected void process(List<String> linhas) {
                for (String l : linhas) {
                    adicionar(l);
                }
            }

            @Override
            protected void done() {
                try {
                    ImportadorDrive.Resultado r = get();

                    if (!r.pendentes.isEmpty()) {
                        adicionar("");
                        adicionar("=== PENDENTES (cadastrar manualmente) ===");
                        r.pendentes.forEach(s -> adicionar(s));
                    }
                    if (!r.naoSuportados.isEmpty()) {
                        adicionar("");
                        adicionar("=== FORMATO NÃO SUPORTADO (converta para MP3 ou M4A) ===");
                        r.naoSuportados.forEach(s -> adicionar(s));
                    }
                    if (!r.erros.isEmpty()) {
                        adicionar("");
                        adicionar("=== ERROS ===");
                        r.erros.forEach(s -> adicionar(s));
                    }

                } catch (Exception ex) {
                    adicionar("");
                    adicionar("ERRO: " + ex.getMessage());
                } finally {
                    concluida = true;
                    jBConfirmar.setText("Fechar");
                    jBConfirmar.setEnabled(true);
                    setDefaultCloseOperation(DISPOSE_ON_CLOSE);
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

        jScrollPane1 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        jBConfirmar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        jScrollPane1.setViewportView(jTextArea1);

        jBConfirmar.setText("Confirmar");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 621, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(145, 145, 145)
                        .addComponent(jBConfirmar, javax.swing.GroupLayout.PREFERRED_SIZE, 335, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 369, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jBConfirmar)
                .addContainerGap(14, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Tela_ADMAddMusica.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Tela_ADMAddMusica.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Tela_ADMAddMusica.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Tela_ADMAddMusica.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                Tela_ADMAddMusica dialog = new Tela_ADMAddMusica(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jBConfirmar;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextArea jTextArea1;
    // End of variables declaration//GEN-END:variables
}
