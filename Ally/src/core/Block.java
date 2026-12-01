package core;

import java.io.IOException;
import java.io.Serializable;
import java.io.UncheckedIOException;
import java.util.List;

import utils.Conversion;
import utils.SecurityUtils;

/**
 *
 * @author skillz
 */
public class Block implements Serializable {

  private final String previousHash;
  private final List<BlockData> data;
  private final int dificulty;
  private final long nonce;
  private final String currentHash;

  public Block(String previousHash, List<BlockData> data, long nonce, int dif, String currentHash) {
    this.previousHash = previousHash;
    this.data = data;
    this.nonce = nonce;
    this.dificulty = dif;
    this.currentHash = currentHash;
  }

  // Verifies the block
  public boolean isValid() {
    return currentHash.startsWith("0".repeat(dificulty))
        && computeHash(previousHash, data, dificulty, nonce).equals(currentHash);
  }

  @Override
  public String toString() {
    return currentHash + " [ " + data + " ] " + previousHash + (isValid() ? " OK" : " CORRUPTED");
  }

  public String getCurrentHash() {
    return currentHash;
  }

  public String getPreviousHash() {
    return previousHash;
  }

  public List<BlockData> getData() {
    return data;
  }

  public int getDificulty() {
    return dificulty;
  }

  public long getNonce() {
    return nonce;
  }

  /**
   * Hash de um registo, calculado a partir do objeto serializado e NÃO do
   * toString(). Assim, mudar o texto que aparece no ecrã não estraga os
   * blocos já minerados.
   */
  public static String hashOf(BlockData item) {
    try {
      return SecurityUtils.getHash(Conversion.objectToString(item));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /**
   * Hash do bloco: junta os hashes de cada registo (primeiro passo para a
   * árvore de Merkle, que depois substitui esta concatenação pela raiz).
   */
  public static String computeHash(String prev, List<BlockData> data, int dif, long nonce) {
    StringBuilder hashes = new StringBuilder();
    for (BlockData item : data) {
      hashes.append(hashOf(item));
    }
    return SecurityUtils.getHash(prev + hashes + dif + nonce);
  }

  private static final long serialVersionUID = 202611131108L;
}
