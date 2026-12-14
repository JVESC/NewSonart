package Telas_Painel;

import java.awt.Image;
import java.io.File;
import java.util.function.IntConsumer;
import javax.swing.ImageIcon;

public class Tela_ResultadoPesqAddLista extends javax.swing.JPanel {

    private final int idPlaylist;
    private final String nome;
    private final String icone;
    private final IntConsumer acaoSalvar;

    public Tela_ResultadoPesqAddLista(int idPlaylist, String nome,
                                   String icone, IntConsumer acaoSalvar) {
        initComponents();

        this.idPlaylist = idPlaylist;
        this.nome = nome;
        this.icone = icone;
        this.acaoSalvar = acaoSalvar;

        jLTitulo.setText(nome);
        carregarCapa();

        jBSalvar.addActionListener(e -> {
            if (this.acaoSalvar != null) {
                this.acaoSalvar.accept(this.idPlaylist);
            }
        });
    }

    private void carregarCapa() {
        if (icone != null && !icone.isBlank() && new File(icone).exists()) {
            Image img = new ImageIcon(icone).getImage()
                    .getScaledInstance(70, 70, Image.SCALE_SMOOTH);
            jLCapa.setText("");
            jLCapa.setIcon(new ImageIcon(img));
        } else {
            jLCapa.setIcon(null);
            jLCapa.setText("♪");
        }
    }
    
    public void setSalvarVisivel(boolean visivel) {
    jBSalvar.setVisible(visivel);
    revalidate();
    repaint();
}
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLCapa = new javax.swing.JLabel();
        jLTitulo = new javax.swing.JLabel();
        jBSalvar = new javax.swing.JButton();

        setBorder(javax.swing.BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLCapa.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLCapa.setText("Capa");

        jLTitulo.setFont(new java.awt.Font("Arial", 1, 18)); // NOI18N
        jLTitulo.setText("Titulo");

        jBSalvar.setText("Salvar");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(9, 9, 9)
                .addComponent(jLCapa, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLTitulo, javax.swing.GroupLayout.DEFAULT_SIZE, 285, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jBSalvar)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLCapa, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 70, Short.MAX_VALUE)
                    .addComponent(jLTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jBSalvar, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(9, 9, 9))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jBSalvar;
    private javax.swing.JLabel jLCapa;
    private javax.swing.JLabel jLTitulo;
    // End of variables declaration//GEN-END:variables
}
