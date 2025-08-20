package kr.sizniss.data.weapon.event;

import org.bukkit.OfflinePlayer;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class SendWeaponAmountEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();

    private boolean cancelled;

    private OfflinePlayer sender;
    private OfflinePlayer receiver;
    private String weapon;
    private int amount;


    public SendWeaponAmountEvent(OfflinePlayer sender, OfflinePlayer receiver, String weapon, int amount) {
        this.sender = sender;
        this.receiver = receiver;
        this.weapon = weapon;
        this.amount = amount;
    }


    public OfflinePlayer getSender() {
        return sender;
    }
    public void setSender(OfflinePlayer sender) {
        this.sender = sender;
    }

    public OfflinePlayer getReceiver() {
        return receiver;
    }
    public void setReceiver(OfflinePlayer receiver) {
        this.receiver = receiver;
    }

    public String getWeapon() {
        return weapon;
    }
    public void setWeapon(String weapon) {
        this.weapon = weapon;
    }

    public int getAmount() {
        return amount;
    }
    public void setAmount(int amount) {
        this.amount = amount;
    }

    public boolean isCancelled() {
        return cancelled;
    }
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    public HandlerList getHandlers() {
        return handlers;
    }
    public static HandlerList getHandlerList() {
        return handlers;
    }

}

