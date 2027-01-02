package org.example;

import java.lang.reflect.Array;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.ArrayList;
import java.util.Base64;

public class Main {
    public static void main() throws Exception {
        ArrayList<Coin> coins = new ArrayList<>();
        coins.add(new Coin("Son", 2));
        coins.add(new Coin("Son", 5));
        coins.add(new Coin("Son", 4));
        coins.add(new Coin("Father", 0));
        System.out.println(balance("Son", coins));
        send("Son", "Father", 6, coins);
        System.out.println(balance("Father", coins));
        System.out.println(balance("Son", coins));

        // 1. Get an instance of KeyPairGenerator for your desired algorithm (e.g., "RSA" or "EC")
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance("Ed25519");


        // 3. Generate the KeyPair
        KeyPair sonKeyPair = keyGen.generateKeyPair();

        // 4. Extract the individual keys
        PublicKey sonPublicKey = sonKeyPair.getPublic();
        PrivateKey sonPrivateKey = sonKeyPair.getPrivate();

        KeyPair fatherKeyPair = keyGen.generateKeyPair();
        PublicKey fatherPublicKey = fatherKeyPair.getPublic();
        PrivateKey fatherPrivateKey = fatherKeyPair.getPrivate();

        ArrayList<CoinID> coinIDs = new ArrayList<>();
        coinIDs.add(new CoinID("a".repeat(64), 0));
        ArrayList<TxOutput> outputs = new ArrayList<>();
        outputs.add(new TxOutput(sonPublicKey, 3));
        outputs.add(new TxOutput(fatherPublicKey, 7));
        Transaction firstTransaction = new Transaction(coinIDs, outputs);
        firstTransaction.sign(sonPrivateKey);
        System.out.println("Verify transaction approved by son: " + firstTransaction.verify(sonPublicKey));
        System.out.println("Verify transaction not approved by father: " + firstTransaction.verify(fatherPublicKey));
        System.out.println("Transaction ID" + firstTransaction.getId());
        System.out.println("Transaction ID len" + firstTransaction.getId().length());

        outputs.set(0, new TxOutput(sonPublicKey, 1));
        System.out.println("Verify changed transaction data for already approved transaction will not work: " + firstTransaction.verify(sonPublicKey));


    }

    public static long balance(String owner, ArrayList<Coin> coins) {
        long curr_balance = 0;
        for (int i = 0; i < coins.size(); i++) {
            if (owner.equals(coins.get(i).getOwner()))
                curr_balance += coins.get(i).getWorth();
        }
        return curr_balance;
    }

    public static boolean send(String sender, String reciever, long amt, ArrayList<Coin> coins) {
        if (amt <= 0) {
            return false;
        }
        long running_total = 0;
        long curr_balance = balance(sender, coins);
        if (curr_balance < amt) {
            return false;
        }
        ArrayList<Coin> deleted_coins = new ArrayList<>();
        for (int i = 0; i < coins.size(); i++) {
            if (coins.get(i).getOwner().equals(sender)) {
                running_total += coins.get(i).getWorth();
                deleted_coins.add(coins.get(i));
                if (running_total >= amt) {
                    break;
                }
            }
        }

        for (int i = 0; i < deleted_coins.size(); i++) {
            coins.remove(deleted_coins.get(i));
        }
        coins.add(new Coin(reciever, amt));
        coins.add(new Coin(sender, running_total - amt));
        return true;
    }

}
