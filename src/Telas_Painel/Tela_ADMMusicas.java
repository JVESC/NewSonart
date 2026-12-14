/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Telas_Painel;

import Dados.SessaoUsuario;
import java.util.prefs.Preferences;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import Drives.DriveBiblioteca;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.SwingWorker;

public class Tela_ADMMusicas extends javax.swing.JPanel {

    public Tela_ADMMusicas() {
        initComponents();

        jBAdicionar.addActionListener(e -> adicionarMusicas());
    }

    
private void adicionarMusicas() {

    if (!SessaoUsuario.isAdmin()) return;

    Preferences prefs =
        Preferences.userNodeForPackage(Tela_ADMMusicas.class);

    String ultima = prefs.get("pastaDrive", "");

    // Primeiro, identifica a pasta de destino no Google Drive
    Object resposta = JOptionPane.showInputDialog(
        this,
        "Cole o link ou ID da pasta de destino no Google Drive:",
        "Adicionar músicas",
        JOptionPane.PLAIN_MESSAGE,
        null,
        null,
        ultima
    );

    if (resposta == null) return;

    String pastaId = extrairIdPasta(resposta.toString());

    if (pastaId == null) {
        JOptionPane.showMessageDialog(
            this,
            "Não consegui identificar a pasta do Google Drive."
        );
        return;
    }

    // Abre o gerenciador de arquivos do computador
    JFileChooser seletor = new JFileChooser();

    seletor.setDialogTitle("Selecione as músicas MP3");

    seletor.setMultiSelectionEnabled(true);

    seletor.setAcceptAllFileFilterUsed(false);

    seletor.setFileFilter(
        new FileNameExtensionFilter(
            "Arquivos MP3 (*.mp3)", "mp3"
        )
    );

    int escolha = seletor.showOpenDialog(this);

    if (escolha != JFileChooser.APPROVE_OPTION) {
        return;
    }

    File[] selecionados = seletor.getSelectedFiles();

if (selecionados.length == 0
        && seletor.getSelectedFile() != null) {

    selecionados = new File[] {
        seletor.getSelectedFile()
    };
}

final File[] arquivos = selecionados;

    if (arquivos.length == 0) return;

    prefs.put("pastaDrive", pastaId);

    // Evita iniciar dois envios simultaneamente
    jBAdicionar.setEnabled(false);

    new SwingWorker<List<String>, Void>() {

        @Override
        protected List<String> doInBackground() throws Exception {

            List<String> falhas = new ArrayList<>();

            for (File arquivo : arquivos) {

                try {

                    String id = DriveBiblioteca.enviarMp3(
                        arquivo.toPath(),
                        pastaId
                    );

                    System.out.println(
                        "Enviado: " + arquivo.getName()
                        + " | ID: " + id
                    );

                } catch (Exception ex) {

                    falhas.add(
                        arquivo.getName()
                        + " -> "
                        + ex.getMessage()
                    );
                }
            }

            return falhas;
        }

        @Override
        protected void done() {

            jBAdicionar.setEnabled(true);

            try {

                List<String> falhas = get();

                int enviados = arquivos.length - falhas.size();

                StringBuilder mensagem = new StringBuilder();

                mensagem.append(enviados)
                    .append(" arquivo(s) enviado(s) ao Google Drive.");

                if (!falhas.isEmpty()) {

                    mensagem.append("\n\nFalhas:");

                    for (String falha : falhas) {
                        mensagem.append("\n- ").append(falha);
                    }
                }

                JOptionPane.showMessageDialog(
                    Tela_ADMMusicas.this,
                    mensagem.toString(),
                    "Resultado do envio",
                    falhas.isEmpty()
                        ? JOptionPane.INFORMATION_MESSAGE
                        : JOptionPane.WARNING_MESSAGE
                );

                // Abre a prévia e o processo de cadastro
                if (enviados > 0) {

                    java.awt.Window janela =
                        SwingUtilities.getWindowAncestor(
                            Tela_ADMMusicas.this
                        );

                    java.awt.Frame dono =
                        (janela instanceof java.awt.Frame)
                            ? (java.awt.Frame) janela
                            : null;

                    Tela_ADMAddMusica dialogo =
                        new Tela_ADMAddMusica(
                            dono,
                            true,
                            pastaId
                        );

                    dialogo.setVisible(true);
                }

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                    Tela_ADMMusicas.this,
                    "Erro no envio: " + ex.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }

    }.execute();
}


    /** Aceita o link da pasta (".../folders/ID") ou só o ID. */
    private static String extrairIdPasta(String texto) {

        String t = texto.trim();

        Matcher m = Pattern.compile("/folders/([A-Za-z0-9_-]+)").matcher(t);
        if (m.find()) return m.group(1);

        m = Pattern.compile("[?&]id=([A-Za-z0-9_-]+)").matcher(t);
        if (m.find()) return m.group(1);

        if (t.matches("[A-Za-z0-9_-]{10,}")) return t;

        return null;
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
        jBAdicionar = new javax.swing.JButton();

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

        jBAdicionar.setText("Adicionar");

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
                        .addComponent(jBPesquisa, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jBAdicionar, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTPesquisa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jBPesquisa))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 7, Short.MAX_VALUE)
                .addComponent(jBAdicionar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 563, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jBAdicionar;
    private javax.swing.JButton jBPesquisa;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField jTPesquisa;
    // End of variables declaration//GEN-END:variables
}
