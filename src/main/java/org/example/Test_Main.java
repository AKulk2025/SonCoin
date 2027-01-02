package org.example;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Base64;

public class Test_Main {
    public static void main(String[] args) {
        try {
            // 1. Get an instance of KeyPairGenerator for your desired algorithm (e.g., "RSA" or "EC")
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("Ed25519");


            // 3. Generate the KeyPair
            KeyPair keyPair = keyGen.generateKeyPair();

            // 4. Extract the individual keys
            PublicKey publicKey = keyPair.getPublic();
            PrivateKey privateKey = keyPair.getPrivate();


            byte[] message = "pay bob 5".getBytes(StandardCharsets.UTF_8);
            byte[] sig = sign(message, keyPair.getPrivate());

            System.out.println("Sig (Base64): " + Base64.getEncoder().encodeToString(sig));
            System.out.println("Valid original: " + verify(message, sig, keyPair.getPublic()));

            byte[] tampered = "pay bob 500".getBytes(StandardCharsets.UTF_8);
            System.out.println("Valid tampered: " + verify(tampered, sig, keyPair.getPublic()));


        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static byte[] sign(byte[] data, PrivateKey privateKey) throws Exception {
        Signature sig = Signature.getInstance("Ed25519");
        sig.initSign(privateKey);
        sig.update(data);
        return sig.sign();
    }

    public static boolean verify(byte[] data, byte[] signatureBytes, PublicKey publicKey) throws Exception {
        Signature sig = Signature.getInstance("Ed25519");
        sig.initVerify(publicKey);
        sig.update(data);
        return sig.verify(signatureBytes);
    }
}
