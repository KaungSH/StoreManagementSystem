package com.store.common;

import java.util.Base64;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

public class SecretGenerator {

    public static void main(String[] args) throws Exception {

      KeyGenerator keyGenerator = KeyGenerator.getInstance("HmacSHA256");
      keyGenerator.init(256);

      SecretKey secretKey = keyGenerator.generateKey();

      String secret = Base64.getEncoder().encodeToString(secretKey.getEncoded());

      System.out.println(secret);
      
      long epochSeconds = System.currentTimeMillis() / 1000;
      System.out.println("Epoch seconds: " + epochSeconds);
      
      long seconds = 1798686939L;
      java.time.Instant instant = java.time.Instant.ofEpochSecond(seconds);
      System.out.println(instant);
    }
}
