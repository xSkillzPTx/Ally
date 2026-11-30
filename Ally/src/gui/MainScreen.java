package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.File;
import java.nio.file.Files;
import java.security.PublicKey;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

import core.Block;
import core.BlockChain;
import core.PropertyRecord;
import core.PropertyServices;
import digitalID.core.DigitalID;
import digitalID.core.DigitalIDServices;
import utils.Conversion;
import utils.SecurityUtils;

public class MainScreen extends JFrame {

  private static final Color ACCENT = new Color(13, 110, 253);

  private final BlockChain blockChain = BlockChain.getInstance();
  private final Session session;

  // emitir credencial (só Finanças)
  private final JTextField issueMatriz = new JTextField();
  private final JTextField ownerPath = new JTextField();
  private final JTextField docPath = new JTextField();

  // verificar imóvel (todos)
  private final JTextField verifyMatriz = new JTextField();
  private final JTextField verifyDocPath = new JTextField();
  private final JTextArea verifyResult = new JTextArea(7, 30);

  // lista de blocos
  private final DefaultListModel<String> blocksModel = new DefaultListModel<>();

  public MainScreen(Session session) {
    this.session = session;
    setTitle("Ally");
    setSize(1100, 700);
    setMinimumSize(new Dimension(800, 500));
    setDefaultCloseOperation(EXIT_ON_CLOSE);
    setLocationRelativeTo(null);
    setLayout(new BorderLayout());

    add(createTitleRow(), BorderLayout.NORTH);
    add(createSplitContent(), BorderLayout.CENTER);

    refreshBlocks();
    // o listener corre na thread do mineiro: o Swing só pode ser
    // alterado na thread da interface, daí o invokeLater
    blockChain.onBlockAdded(b -> SwingUtilities.invokeLater(this::refreshBlocks));
  }

  private JPanel createTitleRow() {
    JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
    row.setBackground(ACCENT);
    JLabel title = new JLabel("Ally - Registo de Propriedades");
    title.setFont(new Font("SansSerif", Font.BOLD, 22));
    title.setForeground(Color.WHITE);
    row.add(title);

    String who = session.isIssuer() ? "Finanças (emissor)" : "Utilizador " + shortId(session.identity());
    JLabel user = new JLabel("Sessão: " + who);
    user.setForeground(Color.WHITE);
    row.add(user);
    return row;
  }

  private JPanel createSplitContent() {
    JPanel left = new JPanel(new GridLayout(2, 1, 0, 15));
    left.add(createIssuePanel());
    left.add(createVerifyPanel());

    JPanel container = new JPanel(new GridLayout(1, 2, 15, 0));
    container.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    container.add(left);
    container.add(createBlocksPanel());
    return container;
  }

  // ---------- emitir credencial ----------
  private JPanel createIssuePanel() {
    JPanel p = formPanel("Emitir credencial de propriedade (Finanças)");
    if (!session.isIssuer()) {
      p.add(new JLabel("Só as Finanças podem emitir credenciais."), row(0));
      return p;
    }
    p.add(new JLabel("Nº Matriz do imóvel"), row(0));
    p.add(issueMatriz, row(1));
    p.add(new JLabel("Chave pública do titular (.pub)"), row(2));
    p.add(fileRow(ownerPath, "Chave pública (*.pub)", "pub"), row(3));
    p.add(new JLabel("Documento das Finanças (caderneta predial)"), row(4));
    p.add(fileRow(docPath, "Documento (*.pdf)", "pdf"), row(5));

    JButton btn = accentButton("Emitir credencial");
    btn.addActionListener(e -> issue());
    GridBagConstraints g = row(6);
    g.insets = new Insets(12, 0, 0, 0);
    p.add(btn, g);
    return p;
  }

  private void issue() {
    String matriz = issueMatriz.getText().trim();
    if (matriz.isEmpty() || ownerPath.getText().isEmpty() || docPath.getText().isEmpty()) {
      error("Preenche o Nº Matriz e escolhe a chave do titular e o documento.");
      return;
    }
    try {
      // 1. o titular tem de ter identidade registada na blockchain
      PublicKey owner = SecurityUtils.loadPublicKey(ownerPath.getText());
      if (DigitalIDServices.getByPublicKey(owner, blockChain) == null) {
        error("Esse titular não tem identidade registada na blockchain.");
        return;
      }
      // 2. o documento só serve para calcular o hash (não vai para a blockchain)
      byte[] doc = Files.readAllBytes(new File(docPath.getText()).toPath());
      // 3. as Finanças assinam a credencial com a sua chave privada
      PropertyRecord record = new PropertyRecord(matriz, owner, doc, session.privateKey());
      // 4. vai para a fila; o Miner trata do resto
      if (!blockChain.addRecord(record)) {
        error("Credencial recusada: assinatura inválida.");
        return;
      }
      JOptionPane.showMessageDialog(this,
          "Credencial emitida. Vai aparecer na lista quando o bloco for minerado.");
      issueMatriz.setText("");
      ownerPath.setText("");
      docPath.setText("");
    } catch (Exception ex) {
      error("Erro ao emitir: " + ex.getMessage());
    }
  }

  // ---------- verificar imóvel ----------
  private JPanel createVerifyPanel() {
    JPanel p = formPanel("Verificar imóvel (turista)");
    p.add(new JLabel("Nº Matriz do imóvel"), row(0));
    p.add(verifyMatriz, row(1));
    p.add(new JLabel("Documento a confirmar (opcional)"), row(2));
    p.add(fileRow(verifyDocPath, "Documento (*.pdf)", "pdf"), row(3));

    JButton btn = accentButton("Verificar");
    btn.addActionListener(e -> verify());
    GridBagConstraints g = row(4);
    g.insets = new Insets(12, 0, 8, 0);
    p.add(btn, g);

    verifyResult.setEditable(false);
    verifyResult.setFont(new Font("Monospaced", Font.PLAIN, 13));
    GridBagConstraints gr = row(5);
    gr.weighty = 1;
    gr.fill = GridBagConstraints.BOTH;
    p.add(new JScrollPane(verifyResult), gr);
    return p;
  }

  private void verify() {
    String matriz = verifyMatriz.getText().trim();
    if (matriz.isEmpty()) {
      error("Escreve o Nº Matriz.");
      return;
    }
    PropertyRecord r = PropertyServices.getRecord(matriz, blockChain);
    if (r == null) {
      verifyResult.setText("✗ Não existe credencial para este imóvel.\n  Não pagues nada!");
      return;
    }
    StringBuilder txt = new StringBuilder();
    try {
      boolean signed = r.isValid(DigitalIDServices.getIssuerKey(blockChain));
      PublicKey ownerKey = Conversion.stringToObject(r.getOwnerPublicKey());
      DigitalID owner = DigitalIDServices.getByPublicKey(ownerKey, blockChain);

      txt.append(signed ? "✓ Assinada pelas Finanças\n" : "✗ Assinatura INVÁLIDA\n");
      txt.append("  Titular: ").append(owner == null ? "(desconhecido)" : shortId(owner)).append("\n");
      txt.append("  Emitida em: ").append(new Date(r.getTimestamp())).append("\n");

      if (!verifyDocPath.getText().isEmpty()) {
        byte[] doc = Files.readAllBytes(new File(verifyDocPath.getText()).toPath());
        txt.append(r.matchesDocument(doc)
            ? "✓ O documento é o que as Finanças verificaram\n"
            : "✗ O documento NÃO corresponde ao registado\n");
      }
    } catch (Exception ex) {
      txt.append("Erro na verificação: ").append(ex.getMessage());
    }
    verifyResult.setText(txt.toString());
  }

  // ---------- lista de blocos ----------
  private JComponent createBlocksPanel() {
    JList<String> list = new JList<>(blocksModel);
    list.setFont(new Font("Monospaced", Font.PLAIN, 12));
    JPanel p = new JPanel(new BorderLayout());
    p.setBorder(BorderFactory.createTitledBorder("Blockchain"));
    p.add(new JScrollPane(list), BorderLayout.CENTER);
    return p;
  }

  private void refreshBlocks() {
    blocksModel.clear();
    List<Block> chain = blockChain.getChain();
    for (int i = 0; i < chain.size(); i++) {
      Block b = chain.get(i);
      blocksModel.addElement(String.format("#%d  %s...  %s  %s", i,
          b.getCurrentHash().substring(0, 10), b.getData(), b.isValid() ? "OK" : "CORRUPTED"));
    }
  }

  // ---------- auxiliares ----------
  private static String shortId(DigitalID id) {
    String n = id.getName();
    return n.length() > 16 ? n.substring(0, 16) + "..." : n;
  }

  private JPanel formPanel(String title) {
    JPanel p = new JPanel(new GridBagLayout());
    p.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder(title),
        BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    return p;
  }

  private static GridBagConstraints row(int y) {
    GridBagConstraints g = new GridBagConstraints();
    g.gridx = 0;
    g.gridy = y;
    g.weightx = 1;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.anchor = GridBagConstraints.NORTH;
    g.insets = new Insets(3, 0, 3, 0);
    return g;
  }

  private JPanel fileRow(JTextField field, String description, String ext) {
    field.setEditable(false);
    JButton browse = new JButton("Procurar...");
    browse.addActionListener(e -> {
      JFileChooser fc = new JFileChooser(System.getProperty("user.dir"));
      fc.setFileFilter(new FileNameExtensionFilter(description, ext));
      if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
        field.setText(fc.getSelectedFile().getAbsolutePath());
      }
    });
    JPanel r = new JPanel(new BorderLayout(8, 0));
    r.add(field, BorderLayout.CENTER);
    r.add(browse, BorderLayout.EAST);
    return r;
  }

  private static JButton accentButton(String text) {
    JButton b = new JButton(text);
    b.setBackground(ACCENT);
    b.setForeground(Color.WHITE);
    return b;
  }

  private void error(String msg) {
    JOptionPane.showMessageDialog(this, msg, "Erro", JOptionPane.ERROR_MESSAGE);
  }
}
