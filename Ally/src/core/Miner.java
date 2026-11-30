package core;

import java.util.ArrayList;
import java.util.List;

public class Miner extends Thread {

  private final BlockChain blockChain = BlockChain.getInstance();

  public Miner() {
    super("miner");
    setDaemon(true);
  }

  @Override
  public void run() {
    try {
      while (!isInterrupted()) {
        List<BlockData> data = new ArrayList<>();
        data.add(blockChain.takePending()); // espera pelo primeiro
        blockChain.drainPending(data); // junta os que já estão na fila

        System.out.println("A minerar " + data.size() + " registo(s)...");

        String prev = blockChain.getLastBlock().getCurrentHash();
        int dif = BlockChain.DIFICUTLY;

        long nonce = MinerPOW.getNonceP(prev, data, dif);
        String current = Block.computeHash(prev, data, dif, nonce);

        if (blockChain.addBlock(new Block(prev, data, nonce, dif, current))) {
          System.out.println("Mineração concluída!");
        } else {
          // a cadeia mudou entretanto (ex.: chegou um bloco pela rede):
          // os registos voltam para a fila para não se perderem
          System.out.println("Bloco recusado, registos devolvidos à fila");
          blockChain.requeue(data);
        }
      }
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
