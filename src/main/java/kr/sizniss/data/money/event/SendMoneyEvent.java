package kr.sizniss.data.money.event;

import org.bukkit.OfflinePlayer;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class SendMoneyEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();

    private boolean cancelled;

    private OfflinePlayer sender;
    private OfflinePlayer receiver;
    private String money;
    private int amount;


    public SendMoneyEvent(OfflinePlayer sender, OfflinePlayer receiver, String money, int amount) {
        this.sender = sender;
        this.receiver = receiver;
        this.money = money;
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

    public String getMoney() {
        return money;
    }
    public void setMoney(String money) {
        this.money = money;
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

