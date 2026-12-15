/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package Telas_Painel;

import Dados.SessaoUsuario;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.SwingWorker;
import Dados.Conexao;
import Dados.Faixa;
import Dados.FaixaDAO;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.HierarchyEvent;
import java.sql.Connection;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import Dados.ImportadorDrive;

public class Tela_ADMMusicas extends javax.swing.JPanel {

        public Tela_ADMMusicas() {
        initComponents();

        // lista de resultados: um item embaixo do outro dentro do scroll
        jPanel1.setLayout(new BoxLayout(jPanel1, BoxLayout.Y_AXIS));
        jPanel1.setBackground(jScrollPane1.getBackground());
        jScrollPane1.getVerticalScrollBar().setUnitIncrement(16);

        jTPesquisa.setToolTipText("Título, artista ou álbum (vazio lista todas)");

        jBAdicionar.addActionListener(e -> adicionarMusicas());
        jBPesquisa.addActionListener(e -> carregar());
        jTPesquisa.addActionListener(e -> carregar());

        // recarrega sempre que a seção aparece (ex.: depois de importar músicas)
        addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
                carregar();
            }
        });
    }

    private void carregar() {
        if (!SessaoUsuario.isAdmin()) return;

        final String termo = jTPesquisa.getText().trim();

        new SwingWorker<List<Faixa>, Void>() {

            @Override
            protected List<Faixa> doInBackground() throws Exception {
                try (Connection c = Conexao.abrir()) {
                    return FaixaDAO.buscar(c, termo);
                }
            }

            @Override
            protected void done() {
                try {
                    mostrarLista(get());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(Tela_ADMMusicas.this,
                            "Erro ao carregar músicas: " + ex.getMessage(),
                            "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void mostrarLista(List<Faixa> faixas) {
        jPanel1.removeAll();

        if (faixas.isEmpty()) {
            JLabel vazio = new JLabel("Nenhuma música encontrada.");
            vazio.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            jPanel1.add(vazio);
        }

        for (Faixa f : faixas) {
            Tela_ResultadoPesqADMMusica linha =
                    new Tela_ResultadoPesqADMMusica(f, this::excluir);
            linha.setAlignmentX(Component.LEFT_ALIGNMENT);
            linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
            jPanel1.add(linha);
            jPanel1.add(Box.createVerticalStrut(8));
        }

        jPanel1.revalidate();
        jPanel1.repaint();
    }

    private void excluir(Faixa f) {
        if (!SessaoUsuario.isAdmin()) return;

        int r = JOptionPane.showConfirmDialog(this,
                "Excluir \"" + f.titulo + "\" de " + f.artista + "?\n"
              + "Ela sairá de todas as playlists e curtidas.\n"
              + "O arquivo no Google Drive não será apagado.",
                "Excluir música", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() throws Exception {
                try (Connection c = Conexao.abrir()) {
                    FaixaDAO.excluir(c, f.id);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    carregar();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(Tela_ADMMusicas.this,
                            "Erro ao excluir música: " + ex.getMessage(),
                            "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    
    private void adicionarMusicas() {

        if (!SessaoUsuario.isAdmin()) return;

        // 1) escolhe os MP3 no computador
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Selecione as músicas MP3");
        seletor.setMultiSelectionEnabled(true);
        seletor.setAcceptAllFileFilterUsed(false);
        seletor.setFileFilter(new FileNameExtensionFilter("Arquivos MP3 (*.mp3)", "mp3"));

        if (seletor.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File[] escolhidos = seletor.getSelectedFiles();
        if (escolhidos.length == 0 && seletor.getSelectedFile() != null) {
            escolhidos = new File[] { seletor.getSelectedFile() };
        }
        if (escolhidos.length == 0) return;

        // 2) separa os que seguem o padrão "Título - Artista.mp3" (os outros não seriam cadastrados)
        List<File> validos = new ArrayList<>();
        List<String> foraDoPadrao = new ArrayList<>();

        for (File f : escolhidos) {
            if (ImportadorDrive.nomeNoPadrao(f.getName())) validos.add(f);
            else foraDoPadrao.add(f.getName());
        }

        if (!foraDoPadrao.isEmpty()) {
            String msg = "Estes arquivos não seguem o padrão \"Título - Artista.mp3\" "
                       + "e não poderiam ser cadastrados:\n\n- "
                       + String.join("\n- ", foraDoPadrao)
                       + (validos.isEmpty()
                            ? "\n\nNenhum arquivo válido foi escolhido. Renomeie-os e tente de novo."
                            : "\n\nEnviar apenas os " + validos.size() + " restante(s)?");

            if (validos.isEmpty()) {
                JOptionPane.showMessageDialog(this, msg, "Nome fora do padrão",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (JOptionPane.showConfirmDialog(this, msg, "Nome fora do padrão",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE)
                    != JOptionPane.OK_OPTION) return;
        }

        // 3) envia para a pasta fixa do Drive e cadastra no banco (a janela mostra o andamento)
        java.awt.Window janela = SwingUtilities.getWindowAncestor(this);
        java.awt.Frame dono = (janela instanceof java.awt.Frame) ? (java.awt.Frame) janela : null;

        new Tela_ADMAddMusica(dono, true, validos).setVisible(true);   // modal: volta quando fechar

        carregar();   // atualiza a lista com as músicas novas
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
        jBAtualizar = new javax.swing.JButton();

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

        jBAtualizar.setText("Atualizar");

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
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jBAtualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jBAdicionar)
                    .addComponent(jBAtualizar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 563, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jBAdicionar;
    private javax.swing.JButton jBAtualizar;
    private javax.swing.JButton jBPesquisa;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTextField jTPesquisa;
    // End of variables declaration//GEN-END:variables
}
