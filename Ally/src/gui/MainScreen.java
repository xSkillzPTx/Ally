package gui;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import core.Block;
import core.BlockChain;

import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;

public class MainScreen extends JFrame {

  private final BlockChain blockChain = BlockChain.getInstance();
  private static final Color ACCENT = new Color(13, 110, 253);

  private final JTextField key = new JTextField();
  private final JTextField pathField = new JTextField();
  private JButton mineBtn;
  private JPanel blocksList;

  public MainScreen() {
    setTitle("Ally");
    setSize(1100, 700);
    setMinimumSize(new Dimension(800, 500));
    setDefaultCloseOperation(EXIT_ON_CLOSE);
    setLocationRelativeTo(null);
    setLayout(new BorderLayout());

    add(createTitleRow(), BorderLayout.NORTH);
    add(createSplitContent(), BorderLayout.CENTER);
    refreshBlocks();
  }

  private JPanel createTitleRow() {
    JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
    row.setBackground(ACCENT);

    JLabel title = new JLabel("Registo de Propriedades");
    title.setFont(new Font("SansSerif", Font.BOLD, 22));
    title.setForeground(Color.WHITE);

    row.add(title);
    return row;
  }

  private JPanel createSplitContent() {
    JPanel container = new JPanel(new GridLayout(1, 2, 15, 0));
    container.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    container.add(createLeftPanel());
    container.add(createRightPanel());
    return container;
  }

  // ---------- ESQUERDA: formulário ----------
  private JPanel createLeftPanel() {
    JPanel p = new JPanel(new GridBagLayout());
    p.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createTitledBorder("Registar propriedade"),
        BorderFactory.createEmptyBorder(10, 10, 10, 10)));

    GridBagConstraints g = new GridBagConstraints();
    g.gridx = 0;
    g.weightx = 1;
    g.fill = GridBagConstraints.HORIZONTAL;
    g.insets = new Insets(4, 0, 4, 0);

    // Chave / dados da propriedade
    g.gridy = 0;
    p.add(new JLabel("Nº Matriz / Dados da propriedade"), g);
    g.gridy = 1;
    key.setPreferredSize(new Dimension(0, 32));
    p.add(key, g);

    // Ficheiro da chave privada + botão procurar
    g.gridy = 2;
    p.add(new JLabel("Chave privada (.priv)"), g);

    JPanel pathRow = new JPanel(new BorderLayout(8, 0));
    pathField.setEditable(false);
    pathField.setPreferredSize(new Dimension(0, 32));
    JButton browseBtn = new JButton("Procurar...");
    browseBtn.addActionListener(e -> browse());
    pathRow.add(pathField, BorderLayout.CENTER);
    pathRow.add(browseBtn, BorderLayout.EAST);
    g.gridy = 3;
    p.add(pathRow, g);

    // Botão registar
    mineBtn = new JButton("Registar propriedade");
    mineBtn.setBackground(ACCENT);
    mineBtn.setForeground(Color.WHITE);
    mineBtn.addActionListener(e -> register());
    g.gridy = 4;
    g.insets = new Insets(15, 0, 0, 0);
    p.add(mineBtn, g);

    // Empurra tudo para cima
    g.gridy = 5;
    g.weighty = 1;
    g.fill = GridBagConstraints.BOTH;
    p.add(Box.createVerticalGlue(), g);

    return p;
  }

  // ---------- DIREITA: lista de blocos ----------
  private JPanel createRightPanel() {
    JPanel p = new JPanel(new BorderLayout());
    p.setBorder(BorderFactory.createTitledBorder("Blocos"));

    blocksList = new JPanel();
    blocksList.setLayout(new BoxLayout(blocksList, BoxLayout.Y_AXIS));

    p.add(new JScrollPane(blocksList), BorderLayout.CENTER);
    return p;
  }

  private void refreshBlocks() {
    blocksList.removeAll();
    for (Block block : blockChain.getChain()) {
      JLabel l = new JLabel(block.getData().toString());
      l.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
      blocksList.add(l);
    }
    blocksList.revalidate();
    blocksList.repaint();
  }

  // ---------- ações ----------
  private void browse() {
    JFileChooser fc = new JFileChooser(System.getProperty("user.dir"));
    fc.setFileFilter(new FileNameExtensionFilter("Chave privada (*.priv)", "priv"));
    if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
      pathField.setText(fc.getSelectedFile().getAbsolutePath());
    }
  }

  private void register() {
    String data = key.getText().trim();
    String privPath = pathField.getText().trim();

    if (data.isEmpty() || privPath.isEmpty()) {
      JOptionPane.showMessageDialog(this, "Preenche os dados e escolhe a chave privada.");
      return;
    }

    mineBtn.setEnabled(false);
    new SwingWorker<Void, Void>() {
      @Override
      protected Void doInBackground() {
        try {
          System.out.println("Criado registo");
          byte[] fileBytes = Files.readAllBytes(Path.of(privPath));
          blockChain.addData(fileBytes, pathField.getText());
          // ex: blockChain.addBlock(data, privPath);
        } catch (Exception es) {

        }
        return null;
      }

      @Override
      protected void done() {
        mineBtn.setEnabled(true);
        refreshBlocks();
      }
    }.execute();
  }

  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> new MainScreen().setVisible(true));
  }
}
