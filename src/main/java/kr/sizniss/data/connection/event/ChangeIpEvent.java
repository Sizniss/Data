package kr.sizniss.data.connection.event;

import org.bukkit.OfflinePlayer;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ChangeIpEvent extends Event {

    private static final HandlerList handlers = new HandlerList();

    private OfflinePlayer player;
    private String prevIp;
    private String newIp;


    public ChangeIpEvent(OfflinePlayer player, String prevIp, String newIp) {
        this.player = player;
        this.prevIp = prevIp;
        this.newIp = newIp;
    }


    public OfflinePlayer getPlayer() {
        return player;
    }

    public String getPrevIp() {
        return prevIp;
    }

    public String getNewIp() {
        return newIp;
    }

    public HandlerList getHandlers() {
        return handlers;
    }
    public static HandlerList getHandlerList() {
        return handlers;
    }

}