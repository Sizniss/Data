package kr.sizniss.data.money.event;

import org.bukkit.OfflinePlayer;

public class SubtractMoneyEvent extends ChangeMoneyEvent {

    private int amount;


    public SubtractMoneyEvent(OfflinePlayer player, String money, int currentAmount, int amount) {
        super(player, money, currentAmount, currentAmount - amount);
        this.amount = amount;
    }


    public int getAmount() {
        return amount;
    }
    public void setAmount(int amount) {
        this.amount = amount;
    }

}

