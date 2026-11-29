package gui;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import core.Block;
import core.BlockChain;
import core.Miner;
import core.MinerPOW;
import digitalID.core.DigitalID;

public class App {

  public static void main(String[] args) {
    BlockChain block = BlockChain.getInstance();
    new Miner().start();

    SwingUtilities.invokeLater(() -> {
      LoginDialog login = new LoginDialog(null);
      login.setVisible(true); // modal: espera aqui até a janela fechar

      if (login.getPrivateKey() == null) { // cancelou / fechou a janela
        System.exit(0);
      }

      System.out.println("Entrou " + login.getIdentity().getName() + " como " + login.getRole());
      DigitalID.setCurrentID(login.getIdentity());

      // Classe mineira que minera sempre que existe uma transação na queue

      MainScreen screen = new MainScreen();
      screen.setVisible(true);
    });
  }
}
