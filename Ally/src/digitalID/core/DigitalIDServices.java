package digitalID.core;

import core.Block;
import core.BlockChain;
import core.BlockData;
import java.security.PublicKey;
import utils.Conversion;

public class DigitalIDServices {

  /*
   * Percorre a blockChain a procura da PublicKey associada ao name
   */
  public static PublicKey getPublicKey(String name, BlockChain blockChain) {
    for (Block b : blockChain.getChain()) {
      for (BlockData d : b.getData()) {
        try {
          if (d instanceof DigitalID id && id.getName().equalsIgnoreCase(name))
            return (PublicKey) Conversion.stringToObject(id.getPublicKey());
        } catch (Exception e) {
        }
      }
    }
    return null;
  }

  /*
   * Percorre a BlockChain a procura do utilizador associado a respetiva PublicKey
   */
  public static DigitalID getByPublicKey(PublicKey pub, BlockChain blockChain) {
    for (Block b : blockChain.getChain()) {
      for (BlockData d : b.getData()) {
        try {
          if (d instanceof DigitalID id) {
            PublicKey k = Conversion.stringToObject(id.getPublicKey());
            if (k.equals(pub))
              return id;
          }
        } catch (Exception e) {
        }
      }
    }
    return null;
  }

  /* Devolve a PublicKey do bloco genesis */
  public static PublicKey getIssuerKey(BlockChain blockChain) throws Exception {
    for (BlockData d : blockChain.getChain().get(0).getData()) {
      if (d instanceof DigitalID id)
        return Conversion.stringToObject(id.getPublicKey());
    }
    throw new IllegalStateException("O génesis não tem o DigitalID das Finanças");
  }
}
