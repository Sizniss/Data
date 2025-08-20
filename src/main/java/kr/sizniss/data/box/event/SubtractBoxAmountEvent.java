package kr.sizniss.data.box.event;

import org.bukkit.OfflinePlayer;

public class SubtractBoxAmountEvent extends ChangeBoxAmountEvent {

    private int amount;


    public SubtractBoxAmountEvent(OfflinePlayer player, String box, int currentAmount, int amount) {
        super(player, box, currentAmount, currentAmount - amount);
        this.amount = amount;
    }


    public int getAmount() {
        return amount;
    }
    public void setAmount(int amount) {
        this.amount = amount;
    }

}
