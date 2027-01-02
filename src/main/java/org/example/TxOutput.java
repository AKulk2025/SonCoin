package org.example;

import java.security.PublicKey;

public record TxOutput(PublicKey pubkey, long amount ) {
}
