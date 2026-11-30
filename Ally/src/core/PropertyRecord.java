package core;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Base64;

import utils.Conversion;
import utils.SecurityUtils;

/**
 * Credencial de propriedade: "a identidade X é titular do imóvel Y",
 * assinada pelo emissor (Finanças).
 *
 * Na blockchain só ficam hashes e chaves públicas (RGPD): nem o Nº Matriz
 * nem o documento ficam guardados em claro.
 */
public class PropertyRecord implements BlockData {

  /** hash do Nº Matriz (identificador do imóvel) */
  private final String propertyHash;
  /** chave pública do titular, em texto (Base64) */
  private final String ownerPublicKey;
  /** hash do documento das Finanças (caderneta predial) */
  private final String docHash;
  private final long timestamp;
  /** assinatura do emissor sobre todos os campos acima */
  private final String issuerSignature;

  /**
   * O emissor cria e assina a credencial.
   *
   * @param matriz Nº Matriz do imóvel (só o hash vai para a blockchain)
   * @param owner chave pública do titular
   * @param document bytes do documento das Finanças
   * @param issuerKey chave privada do emissor (Finanças)
   */
  public PropertyRecord(String matriz, PublicKey owner, byte[] document, PrivateKey issuerKey) throws Exception {
    this.propertyHash = hashMatriz(matriz);
    this.ownerPublicKey = Conversion.objectToString(owner);
    this.docHash = SecurityUtils.getHash(document);
    this.timestamp = System.currentTimeMillis();
    byte[] sign = SecurityUtils.sign(signedData().getBytes(), issuerKey);
    this.issuerSignature = Base64.getEncoder().encodeToString(sign);
  }

  /** O mesmo Nº Matriz tem de dar sempre o mesmo hash (emitir e verificar). */
  public static String hashMatriz(String matriz) {
    return SecurityUtils.getHash(matriz.trim().toUpperCase());
  }

  /** os dados que o emissor assina */
  private String signedData() {
    return propertyHash + ownerPublicKey + docHash + timestamp;
  }

  /**
   * A credencial é válida se a assinatura corresponder à chave do emissor
   * (a chave das Finanças que está no bloco génesis).
   */
  public boolean isValid(PublicKey issuerKey) {
    try {
      byte[] sign = Base64.getDecoder().decode(issuerSignature);
      return SecurityUtils.verifySign(signedData().getBytes(), sign, issuerKey);
    } catch (Exception e) {
      return false;
    }
  }

  /** O documento apresentado é o mesmo que o emissor viu? */
  public boolean matchesDocument(byte[] document) {
    return docHash.equals(SecurityUtils.getHash(document));
  }

  public String getPropertyHash() {
    return propertyHash;
  }

  public String getOwnerPublicKey() {
    return ownerPublicKey;
  }

  public String getDocHash() {
    return docHash;
  }

  public long getTimestamp() {
    return timestamp;
  }

  public String getIssuerSignature() {
    return issuerSignature;
  }

  @Override
  public String toString() {
    return "Credencial{imóvel=" + propertyHash.substring(0, 12) + "...}";
  }

  private static final long serialVersionUID = 202611301100L;
}
