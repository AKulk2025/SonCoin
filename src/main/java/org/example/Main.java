package org.example;

import java.lang.reflect.Array;
import java.util.ArrayList;

public class Main {
    public static void main() {
        ArrayList<Coin> coins = new ArrayList<>();
        coins.add(new Coin("Son", 2));
        coins.add(new Coin("Son", 5));
        coins.add(new Coin("Son", 4));
        coins.add(new Coin("Father", 0));
        System.out.println(balance("Son", coins));
        send("Son", "Father", 6, coins);
        System.out.println(balance("Father", coins));
        System.out.println(balance("Son", coins));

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
        if(amt <= 0) {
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
