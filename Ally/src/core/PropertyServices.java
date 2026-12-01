package core;

/**
 * Consultas às credenciais de propriedade registadas na blockchain.
 */
public class PropertyServices {

  /**
   * Devolve a credencial mais recente do imóvel, ou null se não existir
   * Devolve a mais recente visto o Imovel poder mudar de dono
   */
  public static PropertyRecord getRecord(String matriz, BlockChain blockChain) {
    String hash = PropertyRecord.hashMatriz(matriz);
    PropertyRecord found = null;
    for (Block b : blockChain.getChain()) {
      for (BlockData d : b.getData()) {
        if (d instanceof PropertyRecord r && r.getPropertyHash().equals(hash)) {
          found = r;
        }
      }
    }
    return found;
  }
}
