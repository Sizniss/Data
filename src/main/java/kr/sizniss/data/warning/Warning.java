package kr.sizniss.data.warning;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import kr.sizniss.data.warning.event.PlayerWarnCumulativeEvent;
import kr.sizniss.data.warning.event.WarnAddEvent;
import kr.sizniss.data.warning.event.WarnRemoveEvent;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import static kr.sizniss.data.Data.*;

public class Warning implements Listener {

    private final String serverTitle = config.getServerTitle();


    // warn 명령어 입력
    public boolean WarnCommand(CommandSender sender, Command command, String label, String[] args) {

        // 'data.warning.op' 권한이 있을 경우
        if (sender.hasPermission("data.warning.op")) {

            if (args.length > 0) {

                if (args[0].equalsIgnoreCase("info")) {

                    if (args.length > 1) {

                        OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);

                        // 대상이 서버에 접속한 이력이 없는 경우
                        if (!target.hasPlayedBefore() && !target.isOnline()) {
                            sender.sendMessage(serverTitle + " §f§l'§6" + args[1] + "§f§l' 플레이어를 찾을 수 없습니다!");
                            return false;
                        }

                        sender.sendMessage("");
                        sender.sendMessage(" " + serverTitle);
                        sender.sendMessage(" §6" + target.getName() + "§f님의 경고 정보: {");

                        JsonArray warning = getWarning(target);
                        if (warning != null && !warning.isEmpty()) {
                            int warningSize = warning.size();
                            for (int i = 0; i < warningSize; i++) {
                                String dateStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(getWarnDate(target, i));
                                String executorStr = getWarnExecutor(target, i).getName(); // 속도 저하의 주범
                                String reasonStr = getWarnReason(target, i);
                                if (isInvaliedWarn(target, i)) { // 경고가 유효 기간이 지난 경우
                                    sender.sendMessage("  §f" + i + " §7: §mDate: " + dateStr);
                                    sender.sendMessage("    §0. §7§mExecutor: " + executorStr);
                                    sender.sendMessage("    §0. §7§mReason: " + reasonStr + (i + 1 == warningSize ? "" : "§f,"));
                                }
                                else { // 경고가 유효 기간이 지나지 않은 경우
                                    sender.sendMessage("  §f" + i + " §7: Date: " + dateStr);
                                    sender.sendMessage("    §0. §7Executor: " + executorStr);
                                    sender.sendMessage("    §0. §7Reason: " + reasonStr + (i + 1 == warningSize ? "" : "§f,"));
                                }
                            }
                        }

                        sender.sendMessage(" §f}");

                    }

                    else {

                        sender.sendMessage("");
                        sender.sendMessage(" " + serverTitle);
                        SendCommandMessage(sender, false, "info");

                    }

                }

                else if (args[0].equalsIgnoreCase("add")) {

                    if (args.length > 1) {

                        OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);

                        // 대상이 서버에 접속한 이력이 없는 경우
                        if (!target.hasPlayedBefore() && !target.isOnline()) {
                            sender.sendMessage(serverTitle + " §f§l'§6" + args[1] + "§f§l' 플레이어를 찾을 수 없습니다!");
                            return false;
                        }

                        if (args.length > 2) {

                            Date date = new Date();
                            OfflinePlayer executor = sender.getName().equals("CONSOLE") ? target : (OfflinePlayer) sender;
                            String reason = "";
                            for (int i = 2; i < args.length; i++) {
                                reason = reason + args[i];
                                if (i + 1 < args.length) {
                                    reason = reason + " ";
                                }
                            }

                            sender.sendMessage(serverTitle + " §f§l해당 플레이어(§6§l" + target.getName() + "§f§l)에게 경고를 추가하였습니다.");

                            addWarn(sender, target, date, executor, reason); // 경고 추가

                        }

                        else {

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            SendCommandMessage(sender, false, "add");

                        }

                    }

                    else {

                        sender.sendMessage("");
                        sender.sendMessage(" " + serverTitle);
                        SendCommandMessage(sender, false, "add");

                    }

                }

                else if (args[0].equalsIgnoreCase("remove")) {

                    if (args.length > 1) {

                        OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);

                        // 대상이 서버에 접속한 이력이 없는 경우
                        if (!target.hasPlayedBefore() && !target.isOnline()) {
                            sender.sendMessage(serverTitle + " §f§l'§6" + args[1] + "§f§l' 플레이어를 찾을 수 없습니다!");
                            return false;
                        }

                        if (args.length > 2) {

                            // 번호 값이 정수형이 아닐 경우
                            if (!args[2].chars().allMatch(Character::isDigit)) {
                                sender.sendMessage(serverTitle + " §f§l올바르지 않은 값(§e" + args[2] + "§f§l)을 입력하셨습니다!");
                                return false;
                            }

                            int number = Integer.parseInt(args[2]);

                            // 입력 값이 범위 내일 경우
                            if (number < getTotalWarnCount(target)) {
                                sender.sendMessage(serverTitle + " §f§l해당 플레이어(§6§l" + target.getName() + "§f§l)에게서 경고를 차감하였습니다.");
                                removeWarn(sender, target, number); // 경고 제거
                            }

                            // 입력 값이 범위를 초과할 경우
                            else {
                                sender.sendMessage(serverTitle + " §f§l번호가 올바르지 않은 범위의 값입니다!");
                            }

                        }

                        else {

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            SendCommandMessage(sender, false, "remove");

                        }

                    }

                    else {

                        sender.sendMessage("");
                        sender.sendMessage(" " + serverTitle);
                        SendCommandMessage(sender, false, "remove");

                    }

                }

                else {

                    sender.sendMessage("");
                    sender.sendMessage(" " + serverTitle);
                    SendCommandMessage(sender, false, null);

                }

            }

            else {

                sender.sendMessage("");
                sender.sendMessage(" " + serverTitle);
                SendCommandMessage(sender, false, null);

            }

        }

        // 'data.warning.user' 권한이 있을 경우
        else if (sender.hasPermission("data.warning.user")) {

            OfflinePlayer player = (OfflinePlayer) sender;

            sender.sendMessage("");
            sender.sendMessage(" " + serverTitle);
            sender.sendMessage(" §6" + player.getName() + "§f님의 경고 정보: {");

            JsonArray warning = getWarning(player);
            if (warning != null && !warning.isEmpty()) {
                int warningSize = warning.size();
                for (int i = 0; i < warningSize; i++) {
                    String dateStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(getWarnDate(player, i));
                    String executorStr = getWarnExecutor(player, i).getName(); // 속도 저하의 주범
                    String reasonStr = getWarnReason(player, i);
                    if (isInvaliedWarn(player, i)) { // 경고가 유효 기간이 지난 경우
                        sender.sendMessage("  §f" + i + " §7: §mDate: " + dateStr);
                        sender.sendMessage("    §0. §7§mExecutor: " + executorStr);
                        sender.sendMessage("    §0. §7§mReason: " + reasonStr + (i + 1 == warningSize ? "" : "§f,"));
                    }
                    else { // 경고가 유효 기간이 지나지 않은 경우
                        sender.sendMessage("  §f" + i + " §7: Date: " + dateStr);
                        sender.sendMessage("    §0. §7Executor: " + executorStr);
                        sender.sendMessage("    §0. §7Reason: " + reasonStr + (i + 1 == warningSize ? "" : "§f,"));
                    }
                }
            }

            sender.sendMessage(" §f}");

        }

        // 권한이 없을 경우
        else {

            SendCommandMessage(sender, true, null);

        }

        return false;

    }

    // warn 명령어 탭 완성
    public List<String> WarnTabComplete(CommandSender sender, Command command, String label, String[] args) {

        List<String> tabList = null;

        // 'data.warning.op' 권한이 없을 경우
        if (!sender.hasPermission("data.warning.op")) {
            return null;
        }

        if (args.length == 1) {

            tabList = new ArrayList<String>();

            tabList.add("info");
            tabList.add("add");
            tabList.add("remove");

            return tabList;

        }


        if (args[0].equalsIgnoreCase("info")) {

            if (args.length == 2) {

                tabList = new ArrayList<String>();

                for (Player player : Bukkit.getOnlinePlayers()) {
                    tabList.add(player.getName());
                }

                return tabList;

            }

        }

        else if (args[0].equalsIgnoreCase("add")) {

            if (args.length == 2) {

                tabList = new ArrayList<String>();

                for (Player player : Bukkit.getOnlinePlayers()) {
                    tabList.add(player.getName());
                }

                return tabList;

            }

        }

        else if (args[0].equalsIgnoreCase("remove")) {

            if (args.length == 2) {

                tabList = new ArrayList<String>();

                for (Player player : Bukkit.getOnlinePlayers()) {
                    tabList.add(player.getName());
                }

                return tabList;

            }

        }

        return null;

    }


    // 플레이어 로그인
    @EventHandler
    private void PlayerLoginEvent(PlayerLoginEvent event) {

        OfflinePlayer player = (OfflinePlayer) event.getPlayer();

        // 경고 데이터가 비어 있지 않을 경우
        if (getWarning(player) != null) {

            int warnCount = getWarnCount(player);
            int maxWarnCount = config.getWarnCount();
            int totalWarnCount = getTotalWarnCount(player);

            // 경고 횟수가 최대치에 도달했을 경우
            if (warnCount >= maxWarnCount) {

                int warnNumber = 0;
                for (int i = 0; i < totalWarnCount; i++) {
                    if (!isInvaliedWarn(player, i)) {
                        warnNumber = i;
                        break;
                    }
                }

                Calendar cal = Calendar.getInstance();
                int expirePeriod = config.getExpirePeriod();
                cal.setTime(getWarnDate(player, totalWarnCount - maxWarnCount)); // 현재 시간 설정
                cal.add(Calendar.DATE, expirePeriod); // 경고 만기 기간 추가

                Date startDate = getWarnDate(player, totalWarnCount - 1);
                Date endDate = cal.getTime();

                String[] reason = new String[warnCount];
                for(int i = 0; i < reason.length; i++) {
                    reason[i] = getWarnReason(player, warnNumber + i);
                }

                String startDateStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(startDate);
                String endDateStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(endDate);
                String reasonStr = reason[0];

                for(int i = 1; i < reason.length; i++) {
                    reasonStr = reasonStr + "\n" + reason[i];
                }

                event.disallow(PlayerLoginEvent.Result.KICK_BANNED, "§4§l경고 " + maxWarnCount + "회 누적으로 인한 정지 \n§f( " + startDateStr + " ~ " + endDateStr + " ) \n\n§f§l정지 사유 \n§f" + reasonStr); // 접속 차단

                BlockAccessLog(null, player); // 로그 기록

            }

        }

    }


    private void SendCommandMessage(CommandSender sender, boolean isUser, String part) {

        part = part == null ? "" : part;

        if (isUser) {
            sender.sendMessage(serverTitle + " §f§l해당 명령어를 사용할 권한이 없습니다!");
            return;
        }

        switch (part) {

            case "info":
                sender.sendMessage(" §f§l/Warn Info §e§l<Player>§7§l: §f플레이어의 경고 정보를 확인합니다.");
                break;

            case "add":
                sender.sendMessage(" §f§l/Warn Add §e§l<Player> <Reason>§7§l: §f플레이어에게 경고를 추가합니다.");
                break;

            case "remove":
                sender.sendMessage(" §f§l/Warn Remove §e§l<Player> <Number>§7§l: §f플레이어에게서 경고를 차감합니다.");
                break;

            default:
                sender.sendMessage(" §f§l/Warn Info §e§l<Player>§7§l: §f플레이어의 경고 정보를 확인합니다.");
                sender.sendMessage(" §f§l/Warn Add §e§l<Player> <Reason>§7§l: §f플레이어에게 경고를 추가합니다.");
                sender.sendMessage(" §f§l/Warn Remove §e§l<Player> <Number>§7§l: §f플레이어에게서 경고를 차감합니다.");

        }

    }


    public JsonArray getWarning(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (plugin.getPlayer(player).get("Warning") == null) {
            plugin.getPlayer(player).add("Warning", new JsonArray()); // 데이터 생성
            plugin.SaveData(player); // 데이터 저장
        }

        return plugin.getPlayer(player).get("Warning").getAsJsonArray();

    }
    public void setWarning(OfflinePlayer player, JsonArray jsonArray) {
        plugin.getPlayer(player).add("Warning", jsonArray); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }

    public JsonObject getWarn(OfflinePlayer player, int number) {
        return getWarning(player).get(number).getAsJsonObject();
    }
    public void setWarn(OfflinePlayer player, int number, JsonObject jsonObject) {
        getWarning(player).set(number, jsonObject); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void addWarn(OfflinePlayer player, Date date, OfflinePlayer executor, String reason) {
        addWarn(null, player, date, executor, reason);
    }
    public void addWarn(CommandSender sender, OfflinePlayer player, Date date, OfflinePlayer executor, String reason) {

        WarnAddEvent warnAddEvent = new WarnAddEvent(player, date, executor, reason);
        Bukkit.getPluginManager().callEvent(warnAddEvent);

        if (!warnAddEvent.isCancelled()) {

            OfflinePlayer eventPlayer = warnAddEvent.getPlayer();
            Date eventDate = warnAddEvent.getDate();
            OfflinePlayer eventExecutor = warnAddEvent.getExecutor();
            String eventReason = warnAddEvent.getReason();

            // 데이터 변경
            JsonObject jsonObject = new JsonObject();
            String dateStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(eventDate);
            String executorStr = eventExecutor.getUniqueId().toString();
            String reasonStr = eventReason;
            jsonObject.addProperty("Date", dateStr);
            jsonObject.addProperty("Executor", executorStr);
            jsonObject.addProperty("Reason", reasonStr);
            JsonArray warning = getWarning(eventPlayer);
            if (warning != null) {
                getWarning(eventPlayer).add(jsonObject);
            }
            else {
                JsonArray jsonArray = new JsonArray();
                jsonArray.add(jsonObject);
                setWarning(eventPlayer, jsonArray);
            }
            
            plugin.SaveData(eventPlayer); // 데이터 저장
            AddWarnLog(sender, eventPlayer, eventDate, eventExecutor, eventReason); // 로그 기록
            
            String playerName = eventPlayer.getName();
            String executorName = eventExecutor.getName();
            
            // 경고 공지
            if (config.isWarnBroadcast()) {
                Bukkit.broadcastMessage(" ");
                Bukkit.broadcastMessage(" " + config.getServerTitle());
                Bukkit.broadcastMessage(" §6§l" + playerName + "§f§l님은 경고를 받았습니다!");
                Bukkit.broadcastMessage(" §f- §7날짜: " + dateStr);
                Bukkit.broadcastMessage(" §f- §7경고자: " + executorName);
                Bukkit.broadcastMessage(" §f- §7사유: " + reasonStr);
            }


            // 경고 수가 최대치에 도달했을 경우
            if (getWarnCount(eventPlayer) == config.getWarnCount()) {

                PlayerWarnCumulativeEvent playerWarnCumulativeEvent = new PlayerWarnCumulativeEvent(eventPlayer);
                Bukkit.getServer().getPluginManager().callEvent(playerWarnCumulativeEvent);

                if (!playerWarnCumulativeEvent.isCancelled()) {

                    OfflinePlayer cumEventPlayer = playerWarnCumulativeEvent.getPlayer();

                    // 플레이어 추방
                    if (cumEventPlayer.isOnline()) {
                        cumEventPlayer.getPlayer().kickPlayer("§4§l경고 3회 누적으로 인한 정지");
                    }
                    
                    CumulativeWarnLog(sender, cumEventPlayer); // 로그 기록

                }

            }

        }
    }
    public void removeWarn(OfflinePlayer player, int number) {
        removeWarn(null, player, number);
    }
    public void removeWarn(CommandSender sender, OfflinePlayer player, int number) {

        WarnRemoveEvent warnRemoveEvent = new WarnRemoveEvent(player, number);
        Bukkit.getPluginManager().callEvent(warnRemoveEvent);

        if (!warnRemoveEvent.isCancelled()) {

            OfflinePlayer eventPlayer = warnRemoveEvent.getPlayer();
            int eventNumber = warnRemoveEvent.getNumber();

            getWarning(eventPlayer).remove(eventNumber); // 데이터 변경
            plugin.SaveData(eventPlayer); // 데이터 저장
            RemoveWarnLog(sender, eventPlayer, eventNumber); // 로그 기록

        }

    }

    public Date getWarnDate(OfflinePlayer player, int number) {

        Date date;

        try {
            String str = getWarn(player, number).get("Date").getAsString();
            date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(str);
        }
        catch(ParseException e) {
            date = null;
        }

        return date;

    }
    public void setWarnDate(OfflinePlayer player, int number, Date date) {

        // 데이터 변경
        String dateStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
        getWarn(player, number).addProperty("Date", dateStr);
        
        plugin.SaveData(player); // 데이터 저장

    }

    public OfflinePlayer getWarnExecutor(OfflinePlayer player, int number) {

        for(OfflinePlayer offlinePlayer : Bukkit.getOfflinePlayers()) {
            if (offlinePlayer.getUniqueId().equals(UUID.fromString(getWarn(player, number).get("Executor").getAsString()))) {
                return offlinePlayer;
            }
        }

        // 주의! 속도 저하를 일으킬 수 있음
        return Bukkit.getOfflinePlayer(getWarn(player, number).get("Executor").getAsString());

    }
    public void setWarnExecutor(OfflinePlayer player, int number, OfflinePlayer executor) {
        getWarn(player, number).addProperty("Executor", executor.getUniqueId().toString()); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }

    public String getWarnReason(OfflinePlayer player, int number) {
        return getWarn(player, number).get("Reason").getAsString();
    }
    public void setWarnReason(OfflinePlayer player, int number, String reason) {
        getWarn(player, number).addProperty("Reason", reason); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }

    public int getWarnCount(OfflinePlayer player) {

        // 플레이어 경고 데이터가 있을 경우
        if (getWarning(player) != null) {

            int totalWarnCount = getTotalWarnCount(player);
            int pastWarnCount = 0;

            for (int i = 0; i < getWarning(player).size(); i++) {
                if (isInvaliedWarn(player, i)) { // 경고가 유효 기간이 지난 경우
                    pastWarnCount++;
                }
            }

            return totalWarnCount - pastWarnCount;

        }

        // 플레이어 경고 데이터가 없을 경우
        else {
            return 0;
        }

    }
    public int getTotalWarnCount(OfflinePlayer player) {
        return getWarning(player) != null ? getWarning(player).size() : 0;
    }

    public boolean isInvaliedWarn(OfflinePlayer player, int number) {

        Calendar cal = Calendar.getInstance();
        Date warnDate = getWarnDate(player, number);
        Date currentDate = new Date();
        int expirePeriod = config.getExpirePeriod();

        cal.setTime(warnDate);
        cal.add(Calendar.DATE, expirePeriod);
        Date expireDate = cal.getTime();

        if (currentDate.after(expireDate)) {
            return true;
        }
        else {
            return false;
        }

    }


    public void AddWarnLog(CommandSender sender, OfflinePlayer player, Date date, OfflinePlayer executor, String reason) {
        String senderName = sender != null ? sender.getName() : "CONSOLE";
        String playerName = player.getName();
        String dateStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
        String executorName = executor.getName();
        String reasonStr = reason;
        logger.Log(senderName + ": " + playerName + " is warned by " + executorName + ". [Date: " + dateStr + ", Reason: " + reasonStr + "]");
    }
    public void RemoveWarnLog(CommandSender sender, OfflinePlayer player, int number) {
        String senderName = sender != null ? sender.getName() : "CONSOLE";
        String playerName = player.getName();
        logger.Log(senderName + ": " + "Remove " + playerName + "'s warning number " + number);
    }

    public void CumulativeWarnLog(CommandSender sender, OfflinePlayer player) {
        String senderName = sender != null ? sender.getName() : "CONSOLE";
        String playerName = player.getName();
        logger.Log(senderName + ": " + "Cumulative " + playerName + "'s warn ");
    }

    public void BlockAccessLog(CommandSender sender, OfflinePlayer player) {
        String senderName = sender != null ? sender.getName() : "CONSOLE";
        String playerName = player.getName();
        logger.Log(senderName + ": " + "Block " + playerName + "'s access ");
    }

}
