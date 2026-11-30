package gui;

import java.security.PrivateKey;
import java.security.PublicKey;

import digitalID.core.DigitalID;

/**
 * Quem tem a sessão aberta nesta aplicação: identidade, chaves e papel.
 * (Antes isto estava num campo static dentro do DigitalID, que é uma
 * classe de dados que vai para a blockchain.)
 */
public record Session(DigitalID identity, PublicKey publicKey, PrivateKey privateKey,
    LoginDialog.Role role) {

  public boolean isIssuer() {
    return role == LoginDialog.Role.EMISSOR;
  }
}
