package core;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import core.BlockData;

public class MinerPOW {

  private static class MinerThr extends Thread {
    private final String prev;
    private final List<BlockData> data;
    private final int dif;
    private final AtomicLong result;
    private final AtomicBoolean found;

    MinerThr(String prev, List<BlockData> data, int dif,
        AtomicLong result, AtomicBoolean found) {
      this.prev = prev;
      this.data = data;
      this.dif = dif;
      this.result = result;
      this.found = found;
    }

    @Override
    public void run() {
      String zeros = "0".repeat(dif);
      while (!found.get()) {
        long candidate = ThreadLocalRandom.current().nextLong();
        String hash = Block.computeHash(prev, data, dif, candidate);

        if (hash.startsWith(zeros) && found.compareAndSet(false, true)) {
          result.set(candidate); // só a primeira thread chega aqui
        }
      }
    }
  }

  public static long getNonceP(String prev, List<BlockData> data, int dif) {
    int cores = Runtime.getRuntime().availableProcessors();
    AtomicLong result = new AtomicLong();
    AtomicBoolean found = new AtomicBoolean(false);
    MinerThr[] thr = new MinerThr[cores];

    for (int i = 0; i < cores; i++) {
      thr[i] = new MinerThr(prev, data, dif, result, found);
      thr[i].start();
    }
    try {
      for (MinerThr t : thr)
        t.join();
    } catch (InterruptedException e) {
      found.set(true); // manda as threads parar
      Thread.currentThread().interrupt();
    }
    return result.get();
  }
}
