/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package core;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import core.BlockData;
import core.PropertyRecord;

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

  public Block(
      String previousHash, List<BlockData> data,
      long nonce,
      int dif, String currentHash) {
    this.previousHash = previousHash;
    this.data = data;
    this.nonce = nonce;
    this.dificulty = dif;
    this.currentHash = currentHash;
  }

  public Block(String previousHash, long nonce, int dif, String currentHash) {
    this.previousHash = previousHash;
    this.data = new ArrayList<>();
    this.nonce = nonce;
    this.dificulty = dif;
    this.currentHash = currentHash;
  }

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

  public static String computeHash(String prev, List<BlockData> data, int dif, long nonce) {
    return utils.SecurityUtils.getHash(prev + data.toString() + dif + nonce);
  }

  private static final long serialVersionUID = 202611131108L;
}
