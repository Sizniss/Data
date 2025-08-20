package kr.sizniss.data.money.event;

import org.bukkit.OfflinePlayer;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class AddDonationEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();

    private boolean cancelled;

    private OfflinePlayer player;
    private int amount;


    public AddDonationEvent(OfflinePlayer player, int amount) {
        this.player = player;
        this.amount = amount;
    }


    public OfflinePlayer getPlayer() {
        return player;
    }
    public void setPlayer(OfflinePlayer player) {
        this.player = player;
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
