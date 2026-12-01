package core;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Consumer;

import digitalID.core.DigitalID;
import digitalID.core.DigitalIDServices;
import utils.Conversion;
import utils.SecurityUtils;

public class BlockChain {

  public static final int DIFICUTLY = 3;
  private static final int MAX_PER_BLOCK = 50;
  private static final String FILENAME = "blockchain.bc";

  private ArrayList<Block> chain = new ArrayList<>();
  private final BlockingQueue<BlockData> queue = new LinkedBlockingQueue<>();
  private final List<Consumer<Block>> listeners = new CopyOnWriteArrayList<>();

  private static final BlockChain instance = new BlockChain();

  public static BlockChain getInstance() {
    return instance;
  }

  /** private: a única instância é a do getInstance() */
  @SuppressWarnings("unchecked")
  private BlockChain() {
    try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILENAME))) {
      chain = (ArrayList<Block>) in.readObject();
    } catch (FileNotFoundException e) {
      reset(); // primeira execução: cria o génesis
    } catch (Exception e) {
      // ficheiro existe mas está estragado: NÃO o apagar em silêncio
      throw new IllegalStateException("blockchain.bc inválido: " + e, e);
    }
  }

  // Queue, instead of waiting for the miners, it adds to a queue
  public BlockData takePending() throws InterruptedException {
    return queue.take();
  }

  public void drainPending(List<BlockData> destination) {
    queue.drainTo(destination, MAX_PER_BLOCK - destination.size());
  }

  public int pendingCount() {
    return queue.size();
  }

  /** devolve à fila registos de um bloco que não chegou a entrar na cadeia */
  public void requeue(List<BlockData> data) {
    queue.addAll(data);
  }

  // Reset blockchain e recriação do bloco genesis
  public void reset() {
    try {
      String prev = "000000";
      if (!Files.exists(Path.of("Financas"))) {
        KeyPair keys = SecurityUtils.generateKeyPair(2048);
        SecurityUtils.savePublicKey(keys.getPublic(), "Financas");
        SecurityUtils.savePrivateKey(keys.getPrivate(), "Financas", "123qwe");
        System.out.println("Chaves do genesis criadas com password 123qwe");

      }
      PublicKey pub = SecurityUtils.loadPublicKey("Financas");
      String pubTxt = Conversion.objectToString(pub);

      // o DigitalID vai dentro da lista como objeto
      DigitalID genesis = new DigitalID("Financas", pubTxt, null);
      List<BlockData> data = new ArrayList<>();
      data.add(genesis);
      long nonce = MinerPOW.getNonceP(prev, data, DIFICUTLY);
      String current = Block.computeHash(prev, data, DIFICUTLY, nonce);
      chain.add(new Block(prev, data, nonce, DIFICUTLY, current));
      save();
    } catch (Exception ex) {
      throw new IllegalStateException("Não foi possível criar o génesis: " + ex.getMessage(), ex);
    }
  }

  // ---------- registar ----------

  /**
   * Valida a credencial e põe-na na fila. Não minera.
   * Só aceita credenciais assinadas pela chave das Finanças.
   */
  public boolean addRecord(PropertyRecord record) {
    try {
      if (!record.isValid(DigitalIDServices.getIssuerKey(this)))
        return false;
    } catch (Exception e) {
      return false;
    }
    queue.add(record);
    return true;
  }

  // Põe uma identidade na fila para ser minada
  public boolean addDigitalID(DigitalID id) {
    queue.add(id);
    return true;
  }

  // ---------- cadeia ----------
  public synchronized boolean addBlock(Block b) {
    if (!canAdd(b))
      return false;
    chain.add(b);
    save();
    listeners.forEach(l -> l.accept(b));
    return true;
  }

  // Verifica se o bloco é valido, se começa pelo 0 da dif e se a previousHash é
  // igual a hash do ultimo bloco
  public synchronized boolean canAdd(Block block) {
    return block.isValid() && block.getPreviousHash().equals(getLastBlock().getCurrentHash());
  }

  public synchronized Block getLastBlock() {
    return chain.getLast();
  }

  public synchronized ArrayList<Block> getChain() {
    return new ArrayList<>(chain);
  }

  /** O listener é chamado na thread do mineiro, não na do Swing. */
  public void onBlockAdded(Consumer<Block> l) {
    listeners.add(l);
  }

  // guarda a blockchain no ficheiro
  public synchronized void save() {
    try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(FILENAME))) {
      out.writeObject(chain);
    } catch (Exception e) {
      System.out.println("Erro ao gravar a blockchain: " + e);
    }
  }

  @Override
  public synchronized String toString() {
    StringBuilder txt = new StringBuilder();
    for (Block block : chain) {
      txt.append("\n").append(block.toString());
    }
    return txt.toString();
  }
}
