package testes;

import java.security.KeyPair;
import java.security.PrivateKey;

import core.BlockChain;
import core.Miner;
import core.PropertyRecord;
import core.PropertyServices;
import digitalID.core.DigitalID;
import digitalID.core.DigitalIDServices;
import utils.Conversion;
import utils.SecurityUtils;

/**
 * Teste do fluxo completo, sem interface:
 * identidade do titular -> credencial emitida pelas Finanças -> verificação.
 * Precisa do Financas.priv (password 123qwe) na pasta do projeto.
 */
public class TestesBlockchain {

  public static void main(String[] args) throws Exception {
    BlockChain bc = BlockChain.getInstance();
    new Miner().start();

    // 1. um titular cria a sua identidade (fica só em memória neste teste)
    KeyPair titular = SecurityUtils.generateKeyPair(2048);
    String pubTxt = Conversion.objectToString(titular.getPublic());
    bc.addDigitalID(new DigitalID(SecurityUtils.getHash(pubTxt), pubTxt, null));

    // 2. as Finanças emitem a credencial do imóvel
    PrivateKey financas = SecurityUtils.loadPrivateKey("Financas", "123qwe");
    byte[] caderneta = "caderneta predial de teste".getBytes();
    String matriz = "U-1234-" + System.currentTimeMillis();
    System.out.println("Credencial aceite: "
        + bc.addRecord(new PropertyRecord(matriz, titular.getPublic(), caderneta, financas)));

    // 3. uma credencial assinada por outra chave tem de ser recusada
    PrivateKey burlao = SecurityUtils.generateKeyPair(2048).getPrivate();
    System.out.println("Credencial falsa aceite: "
        + bc.addRecord(new PropertyRecord("U-9999", titular.getPublic(), caderneta, burlao)));

    // 4. esperar que o Miner meta tudo num bloco
    PropertyRecord r = null;
    for (int i = 0; i < 120 && (r == null || bc.pendingCount() > 0); i++) {
      Thread.sleep(500);
      r = PropertyServices.getRecord(matriz, bc);
    }

    // 5. verificação, como o turista faria
    System.out.println(bc);
    System.out.println("Credencial encontrada: " + (r != null));
    System.out.println("Assinada pelas Finanças: " + r.isValid(DigitalIDServices.getIssuerKey(bc)));
    System.out.println("Documento certo: " + r.matchesDocument(caderneta));
    System.out.println("Documento falso: " + r.matchesDocument("outro".getBytes()));
  }
}
