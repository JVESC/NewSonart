/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Telas_Player;
import com.formdev.flatlaf.FlatDarkLaf;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import javax.swing.JOptionPane;
import Telas_Painel.*;
import Dados.Conexao;
import Dados.SessaoUsuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
/**
 *
 * @author jvitor
 */
public class Dashboard extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Dashboard.class.getName());
    private Tela_Play player;
    private CardLayout layoutCentral;
    private Tela_Letra telaLetra;
    private String telaAtual = "inicio";
    private String telaAnteriorLetra = "inicio";
    private boolean letraExpandida = false;
    private Tela_Biblioteca telaBiblioteca;
    private Tela_EditarListaRepro telaEditarLista;
    private Tela_Lista telaLista;
    private Tela_MenuListas telaMenuListas;
    private String telaAnteriorMenuListas = "inicio";
    private String voltarDoCriar = "biblioteca";
    private Tela_Fila telaFila;
    private String telaAnteriorFila = "inicio";
    private Tela_Curtidas telaCurtidas;
    private String telaAnteriorCurtidas = "inicio";
    private Tela_Inicio telaInicio;
    private String telaAnteriorLista = "biblioteca";

    /**
     * Creates new form Dashboard
     */
    public Dashboard() {
        
    initComponents();
    
    jBADM.setVisible(SessaoUsuario.isAdmin());
    
    configurarPlayer();
    configurarTelas();
    configurarMenu();

    }
    private void abrirEdicaoPlaylist(int id) {
    telaEditarLista.carregarLista(id);
    abrirTela("EditarListaRepro");
}
    
    private void abrirLista(int id) {
        
    if (!telaAtual.equals("lista")) {
    telaAnteriorLista = telaAtual;
    }   
    
    telaLista.carregarLista(id);
    abrirTela("lista");
}
    
    private void excluirPlaylist(int id) {

    String nomePlaylist = "";

    String sqlBusca = "SELECT nome FROM playlist "
                    + "WHERE id_playlist = ? AND id_usuario = ?";

    try (Connection con = Conexao.abrir();
         PreparedStatement stmt = con.prepareStatement(sqlBusca)) {

        stmt.setInt(1, id);
        stmt.setInt(2, SessaoUsuario.getIdUsuario());

        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                nomePlaylist = rs.getString("nome");
            } else {
                JOptionPane.showMessageDialog(this,
                    "Lista de Reprodução não encontrada.");
                return;
            }
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
            "Erro ao buscar Lista de Reprodução: " + e.getMessage());
        return;
    }

    Tela_ExcluirListaRepro telaExcluir = new Tela_ExcluirListaRepro();

    boolean confirmou = telaExcluir.mostrarConfirmacao(
        this,
        nomePlaylist
    );

    telaExcluir.dispose();

    if (!confirmou) {
        return;
    }

    String sqlMusicas = "DELETE FROM playlist_musica "
                      + "WHERE id_playlist = ?";

    String sqlPlaylist = "DELETE FROM playlist "
                       + "WHERE id_playlist = ? AND id_usuario = ?";

    try (Connection con = Conexao.abrir()) {

        con.setAutoCommit(false);

        try (PreparedStatement stmtMusicas =
                 con.prepareStatement(sqlMusicas);
             PreparedStatement stmtPlaylist =
                 con.prepareStatement(sqlPlaylist)) {

            stmtMusicas.setInt(1, id);
            stmtMusicas.executeUpdate();

            stmtPlaylist.setInt(1, id);
            stmtPlaylist.setInt(2, SessaoUsuario.getIdUsuario());

            int linhas = stmtPlaylist.executeUpdate();

            if (linhas > 0) {
                con.commit();

                JOptionPane.showMessageDialog(this,
                    "Lista de Reprodução excluída com sucesso!");

                abrirTela("biblioteca");

            } else {
                con.rollback();

                JOptionPane.showMessageDialog(this,
                    "Não foi possível excluir a Lista de Reprodução.");
            }

        } catch (Exception e) {
            con.rollback();
            throw e;
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
            "Erro ao excluir Lista de Reprodução: " + e.getMessage());
    }
}
    
    private void configurarPlayer() {
    jPPlay.setLayout(new BorderLayout());

    player = new Tela_Play();

    player.setAcaoExpandirLetra(this::abrirLetra);
    player.setAcaoAdicionarALista(this::abrirMenuListas);
    player.setAcaoAbrirFila(() -> abrirFila());
    player.setAcaoFilaMudou(() -> {
    if (telaFila != null && "fila".equals(telaAtual)) {
        atualizarTelaFila();
    }
    });
    
    
    player.setAcaoAtualizarTempo(tempo -> {
    if (telaLetra != null && letraExpandida) {
        telaLetra.atualizarTempo(tempo);
    }
    });

    jPPlay.add(player, BorderLayout.CENTER);

    jPPlay.revalidate();
    jPPlay.repaint();
}
    
    
    private void configurarTelas() {

    layoutCentral = new CardLayout();
    jPCentral.setLayout(layoutCentral);

   telaInicio = new Tela_Inicio(player);
    telaInicio.setAcaoAbrirLista(id -> abrirLista(id));
    jPCentral.add(telaInicio, "inicio");

    Tela_Pesquisa telaPesquisa = new Tela_Pesquisa(player);
    jPCentral.add(telaPesquisa, "pesquisa");

    telaCurtidas = new Tela_Curtidas(player);
    telaCurtidas.setAcaoVoltar(() -> abrirTela(telaAnteriorCurtidas));
    jPCentral.add(telaCurtidas, "curtidas");
    jPCentral.add(new Tela_IconListaRepro(), "playlists");
    jPCentral.add(new Tela_Conta(), "conta");
    if (SessaoUsuario.isAdmin()) {
    jPCentral.add(new Tela_ADM(), "adm");
    }
    telaBiblioteca = new Tela_Biblioteca();
    telaBiblioteca.setAcoesPlaylist(
    id -> abrirEdicaoPlaylist(id),
    id -> excluirPlaylist(id)
);
    
    telaBiblioteca.setAcaoAbrirLista(id -> abrirLista(id));
    telaBiblioteca.setAcaoAbrirCurtidas(() -> abrirCurtidas());

telaLista = new Tela_Lista(player);
telaLista.setAcaoVoltar(() -> abrirTela(telaAnteriorLista));
jPCentral.add(telaLista, "lista");
    
    telaEditarLista = new Tela_EditarListaRepro();

    telaEditarLista.setAcaoVoltar(() -> abrirTela("biblioteca"));

    jPCentral.add(telaEditarLista, "EditarListaRepro");

    Tela_CriarListaRepro telaCriarLista = new Tela_CriarListaRepro();

    // Ação do botão Criar
    telaBiblioteca.setAcaoCriar(() -> {
    voltarDoCriar = "biblioteca";
    abrirTela("CriarListaRepro");
});

telaCriarLista.setAcaoVoltar(() ->
    abrirTela(voltarDoCriar)
);

    // Adicionando as telas ao JPCentral
    jPCentral.add(telaBiblioteca, "biblioteca");
    
    telaMenuListas = new Tela_MenuListas();
    telaMenuListas.setAcaoVoltar(() -> abrirTela(telaAnteriorMenuListas));
    telaMenuListas.setAcaoCriar(() -> {                    // <- nova
    voltarDoCriar = "menulistas";
    abrirTela("CriarListaRepro");
});
    jPCentral.add(telaMenuListas, "menulistas");
    
    
    telaFila = new Tela_Fila();
    telaFila.setAcoes(
        pos -> player.tocarDaFila(pos),
        pos -> player.removerDaFila(pos)
    );
    telaFila.setAcaoVoltar(() -> abrirTela(telaAnteriorFila));   // <- nova
    jPCentral.add(telaFila, "fila");

    jPCentral.add(telaCriarLista, "CriarListaRepro");
    telaLetra = new Tela_Letra();

    jPCentral.add(telaLetra, "letra");

    telaLetra.setAcaoRecolher(this::recolherLetra);

    jBPesq.addActionListener(e ->
        abrirTela("pesquisa")
    );

    jBInicio.addActionListener(e ->
        abrirTela("inicio")
    );

    jBBibli.addActionListener(e ->
        abrirTela("biblioteca")
    );

    abrirTela("inicio");
    }
    
    private void abrirTela(String tela) {
    letraExpandida = false;
    telaAtual = tela;
    
    if (tela.equals("biblioteca")) {
        telaBiblioteca.atualizarBiblioteca();
    }
    if (tela.equals("inicio") && telaInicio != null) {
    telaInicio.atualizar();
    }
    if (tela.equals("menulistas")) {
        telaMenuListas.carregarListas();
    }
    if (tela.equals("fila")) {
        atualizarTelaFila();
    }
    if (tela.equals("curtidas")) {
        telaCurtidas.carregarCurtidas();
    }

    layoutCentral.show(jPCentral, tela);

    jPCentral.revalidate();
    jPCentral.repaint();
    }
    
    private void configurarMenu() {

    jBConta.addActionListener(e ->
        abrirTela("conta")
    );
    }
    
    private void abrirLetra(Dados.Faixa faixa) {
    if (faixa == null) return;

    if (!letraExpandida) {
        telaAnteriorLetra = telaAtual;
    }

    telaLetra.mostrarFaixa(faixa);

    letraExpandida = true;

    layoutCentral.show(jPCentral, "letra");

    jPCentral.revalidate();
    jPCentral.repaint();
}
    
    private void abrirMenuListas(Dados.Faixa faixa) {
    if (faixa == null) return;

    // guarda de onde veio, para o Voltar retornar à tela certa
    if (!telaAtual.equals("menulistas")) {
        telaAnteriorMenuListas = telaAtual;
    }

    telaMenuListas.setFaixa(faixa);
    abrirTela("menulistas");
}
    
    private void atualizarTelaFila() {
    telaFila.atualizar(player.getFilaUsuario());
    }
    
    private void abrirFila() {
    // guarda de onde veio, para o Voltar retornar à tela certa
    if (!telaAtual.equals("fila")) {
        telaAnteriorFila = telaAtual;
    }
    abrirTela("fila");
}
    
private void abrirCurtidas() {
    if (!telaAtual.equals("curtidas")) {
        telaAnteriorCurtidas = telaAtual;
    }
    abrirTela("curtidas");
}

private void recolherLetra() {
    letraExpandida = false;

    layoutCentral.show(jPCentral, telaAnteriorLetra);

    telaAtual = telaAnteriorLetra;

    jPCentral.revalidate();
    jPCentral.repaint();
}

private void AbrirCriaLista(){
    letraExpandida = true;

    layoutCentral.show(jPCentral, "CriarLista");

    jPCentral.revalidate();
    jPCentral.repaint();

}
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jMenuItem1 = new javax.swing.JMenuItem();
        jPPlay = new javax.swing.JPanel();
        jPCentral = new javax.swing.JPanel();
        jBInicio = new javax.swing.JButton();
        jBBibli = new javax.swing.JButton();
        jBPesq = new javax.swing.JButton();
        jBConta = new javax.swing.JButton();
        jBADM = new javax.swing.JButton();

        jMenuItem1.setText("jMenuItem1");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Sonart");
        setResizable(false);

        jPPlay.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        jPPlay.setPreferredSize(new java.awt.Dimension(380, 633));

        javax.swing.GroupLayout jPPlayLayout = new javax.swing.GroupLayout(jPPlay);
        jPPlay.setLayout(jPPlayLayout);
        jPPlayLayout.setHorizontalGroup(
            jPPlayLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 436, Short.MAX_VALUE)
        );
        jPPlayLayout.setVerticalGroup(
            jPPlayLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jPCentral.setPreferredSize(new java.awt.Dimension(643, 680));

        javax.swing.GroupLayout jPCentralLayout = new javax.swing.GroupLayout(jPCentral);
        jPCentral.setLayout(jPCentralLayout);
        jPCentralLayout.setHorizontalGroup(
            jPCentralLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPCentralLayout.setVerticalGroup(
            jPCentralLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 655, Short.MAX_VALUE)
        );

        jBInicio.setText("Inicio");
        jBInicio.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        jBBibli.setText("biblioteca");
        jBBibli.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        jBPesq.setText("Pesquisa");
        jBPesq.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jBPesq.addActionListener(this::jBPesqActionPerformed);

        jBConta.setText("Conta");
        jBConta.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jBConta.addActionListener(this::jBContaActionPerformed);

        jBADM.setText("ADM");
        jBADM.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jBADM.addActionListener(this::jBADMActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jBInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jBBibli, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 16, Short.MAX_VALUE)
                        .addComponent(jBPesq, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jBConta, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jBADM, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jPCentral, javax.swing.GroupLayout.DEFAULT_SIZE, 828, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPPlay, javax.swing.GroupLayout.PREFERRED_SIZE, 440, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPPlay, javax.swing.GroupLayout.DEFAULT_SIZE, 700, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jBInicio, javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jBADM, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jBConta, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jBPesq)
                        .addComponent(jBBibli)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPCentral, javax.swing.GroupLayout.DEFAULT_SIZE, 655, Short.MAX_VALUE)
                .addContainerGap())
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jBPesqActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBPesqActionPerformed
            abrirTela("pesquisa");
    }//GEN-LAST:event_jBPesqActionPerformed

    private void jBADMActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBADMActionPerformed
        if (!SessaoUsuario.isAdmin()) return;
            abrirTela("adm");
    }//GEN-LAST:event_jBADMActionPerformed

    private void jBContaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBContaActionPerformed
            abrirTela("conta");
    }//GEN-LAST:event_jBContaActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
       try {
            FlatDarkLaf.setup();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erro ao iniciar tema!", "Erro", JOptionPane.ERROR_MESSAGE);
        }

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Dashboard().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jBADM;
    private javax.swing.JButton jBBibli;
    private javax.swing.JButton jBConta;
    private javax.swing.JButton jBInicio;
    private javax.swing.JButton jBPesq;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JPanel jPCentral;
    private javax.swing.JPanel jPPlay;
    // End of variables declaration//GEN-END:variables
}
