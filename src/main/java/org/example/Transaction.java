package org.example;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.security.*;
import java.util.ArrayList;
import java.util.HexFormat;

public class Transaction {
    private ArrayList<CoinID> spent_coins = new ArrayList<>();
    private ArrayList<TxOutput> output_coins  = new ArrayList<>();
    private byte[] signature;

    public Transaction(ArrayList<CoinID> spent_coins, ArrayList<TxOutput> output_coins) {
        this.spent_coins = spent_coins;
        this.output_coins = output_coins;
    }

    public byte[] getBytesToSign() throws NoSuchAlgorithmException, IOException {
        ByteArrayOutputStream bucket = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bucket);
        out.writeInt(spent_coins.size());
        for(CoinID coin : spent_coins) {
            out.writeUTF(coin.transaction_id());
            out.writeInt(coin.output_number());
        }

        out.writeInt(output_coins.size());
        for(TxOutput tx : output_coins) {
            byte[] keyBytes = tx.pubkey().getEncoded();
            out.writeInt(keyBytes.length);
            out.write(keyBytes);
            out.writeLong(tx.amount());
        }
        return bucket.toByteArray();
    }

    public void sign(PrivateKey privateKey) throws Exception {
        Signature sig = Signature.getInstance("Ed25519");
        sig.initSign(privateKey);
        sig.update(getBytesToSign());
        signature = sig.sign();
    }


    public boolean verify(PublicKey publicKey) throws Exception {
        Signature sig = Signature.getInstance("Ed25519");
        sig.initVerify(publicKey);
        sig.update(getBytesToSign());
        return sig.verify(signature);
    }

    public String getId() throws Exception{
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(getBytesToSign());
        return HexFormat.of().formatHex(hash);
    }
}
