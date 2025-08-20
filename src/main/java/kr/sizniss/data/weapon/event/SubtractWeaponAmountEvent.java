package kr.sizniss.data.weapon.event;

import org.bukkit.OfflinePlayer;

public class SubtractWeaponAmountEvent extends ChangeWeaponAmountEvent {

    private int amount;


    public SubtractWeaponAmountEvent(OfflinePlayer player, String weapon, int currentAmount, int amount) {
        super(player, weapon, currentAmount, currentAmount - amount);
        this.amount = amount;
    }


    public int getAmount() {
        return amount;
    }
    public void setAmount(int amount) {
        this.amount = amount;
    }

}
