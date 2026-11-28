package core;

import java.security.MessageDigest;
import java.util.HexFormat;

public class PropertyRecord implements BlockData {

  private final String previousOwner;
  private final String docHash;
  private final String ownerPublicKey;
  private final String validationKey;
  private final long timestamp;
  private final String signature;

  // Construtor principal: o hash já vem calculado (usado pela BlockChain.addData)
  public PropertyRecord(String previousOwner, String docHash, String ownerPublicKey,
      String signature, String validationKey) {
    this.previousOwner = previousOwner;
    this.docHash = docHash;
    this.ownerPublicKey = ownerPublicKey;
    this.signature = signature;
    this.validationKey = validationKey;
    this.timestamp = System.currentTimeMillis();
  }

  // Primeiro registo de um imóvel (sem dono anterior)
  public PropertyRecord(String docHash, String ownerPublicKey, String signature,
      String validationKey) {
    this(null, docHash, ownerPublicKey, signature, validationKey);
  }

  // Calcula o hash a partir dos bytes do documento
  public PropertyRecord(String previousOwner, byte[] doc, String ownerPublicKey,
      String signature, String validationKey) {
    this(previousOwner, sha256(doc), ownerPublicKey, signature, validationKey);
  }

  private static String sha256(byte[] doc) {
    try {
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(doc));
    } catch (Exception e) {
      throw new IllegalStateException(e); // o SHA-256 existe sempre no Java
    }
  }

  public boolean isValid() {
    return true; // TODO: verificar a assinatura
  }

  public String getPreviousOwner() {
    return previousOwner;
  }

  public String getDocHash() {
    return docHash;
  }

  public String getOwnerPublicKey() {
    return ownerPublicKey;
  }

  public String getValidationKey() {
    return validationKey;
  }

  public long getTimestamp() {
    return timestamp;
  }

  public String getSignature() {
    return signature;
  }

  @Override
  public String toString() {
    return ownerPublicKey + " [" + docHash + "] validated by " + validationKey
        + " at " + timestamp + " by " + signature + ":" + previousOwner;
  }
}
