/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package digitalID.core;

import core.BlockData;

/**
 *
 * @author skillz
 */
public class DigitalID implements BlockData {

  private final String name;
  private final String publicKey;
  private final String signature;

  public DigitalID(
      String name, String publicKey,
      String signature) {
    this.name = name;
    this.publicKey = publicKey;
    this.signature = signature;
  }

  @Override
  public String toString() {
    // texto curto para o ecrã; pode mudar à vontade, porque o hash do bloco
    // já não depende do toString()
    String shortName = name.length() > 16 ? name.substring(0, 16) + "..." : name;
    return "DigitalID{" + shortName + "}";
  }

  public String getName() {
    return name;
  }

  public String getPublicKey() {
    return publicKey;
  }

  public String getSignature() {
    return this.signature;
  }

  private static final long serialVersionUID = 202611131108L;
}
