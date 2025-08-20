package kr.sizniss.data.box.event;

import org.bukkit.OfflinePlayer;

public class SubtractBoxOpenCountEvent extends ChangeBoxOpenCountEvent {

    private int openCount;


    public SubtractBoxOpenCountEvent(OfflinePlayer player, String box, int currentOpenCount, int openCount) {
        super(player, box, currentOpenCount, currentOpenCount - openCount);
        this.openCount = openCount;
    }


    public int getOpenCount() {
        return openCount;
    }
    public void setOpenCount(int openCount) {
        this.openCount = openCount;
    }

}
