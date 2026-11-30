package gui;

import javax.swing.SwingUtilities;

import core.BlockChain;
import core.Miner;

public class App {

  public static void main(String[] args) {
    BlockChain.getInstance(); // carrega (ou cria) a blockchain antes de abrir janelas
    // thread que minera sempre que existe um registo na fila
    new Miner().start();

    SwingUtilities.invokeLater(() -> {
      LoginDialog login = new LoginDialog(null);
      login.setVisible(true); // modal: espera aqui até a janela fechar

      if (login.getPrivateKey() == null) { // cancelou / fechou a janela
        System.exit(0);
      }

      Session session = new Session(login.getIdentity(), login.getPublicKey(),
          login.getPrivateKey(), login.getRole());
      System.out.println("Entrou " + session.identity().getName() + " como " + session.role());

      new MainScreen(session).setVisible(true);
    });
  }
}
