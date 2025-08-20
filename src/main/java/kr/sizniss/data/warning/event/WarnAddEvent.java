package kr.sizniss.data.warning.event;

import org.bukkit.OfflinePlayer;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.Date;

public class WarnAddEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();

    private boolean cancelled;

    private OfflinePlayer player;
    private Date date;
    private OfflinePlayer executor;
    private String reason;


    public WarnAddEvent(OfflinePlayer player, Date date, OfflinePlayer executor, String reason) {
        this.player = player;
        this.date = date;
        this.executor = executor;
        this.reason = reason;
    }


    public OfflinePlayer getPlayer() {
        return player;
    }
    public void setPlayer(OfflinePlayer player) {
        this.player = player;
    }

    public Date getDate() {
        return date;
    }
    public void setDate(Date date) {
        this.date = date;
    }

    public OfflinePlayer getExecutor() {
        return executor;
    }
    public void setExecutor(OfflinePlayer executor) {
        this.executor = executor;
    }

    public String getReason() {
        return reason;
    }
    public void setReason(String reason) {
        this.reason = reason;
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
