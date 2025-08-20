package kr.sizniss.data.connection;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import kr.sizniss.data.connection.event.ChangeIpEvent;
import kr.sizniss.data.connection.event.ChangeNameEvent;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import static kr.sizniss.data.Data.*;

public class Connection implements Listener {

    private final String serverTitle = config.getServerTitle();


    // conn 명령어 입력
    public boolean ConnCommand(CommandSender sender, Command command, String label, String[] args) {

        // 'data.connection.op' 권한이 없을 경우
        if (!sender.hasPermission("data.connection.op")) {
            SendCommandMessage(sender, false, null, null);
            return false;
        }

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
                    sender.sendMessage(" §fUUID: §7" + target.getUniqueId());
                    sender.sendMessage(" §fName: §6" + getName(target));
                    sender.sendMessage(" §fNameList: §7" + getNameList(target));
                    sender.sendMessage(" §fIp: §7" + getIp(target));
                    sender.sendMessage(" §fIpList: §7" + getIpList(target));
                    sender.sendMessage(" §fLastDate: §7" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(getLastDate(target)));
                    sender.sendMessage(" §fCount: §7" + getCount(target));

                }

                else {

                    sender.sendMessage("");
                    sender.sendMessage(" " + serverTitle);
                    SendCommandMessage(sender, true, "info", null);

                }

            }

            else if (args[0].equalsIgnoreCase("same")) {

                if (args.length > 1) {

                    if (args[1].equalsIgnoreCase("name")) {

                        if (args.length > 2) {

                            OfflinePlayer target = Bukkit.getOfflinePlayer(args[2]);

                            // 대상이 서버에 접속한 이력이 없는 경우
                            if (!target.hasPlayedBefore() && !target.isOnline()) {
                                sender.sendMessage(serverTitle + " §f§l'§6" + args[2] + "§f§l' 플레이어를 찾을 수 없습니다!");
                                return false;
                            }

                            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {

                                sender.sendMessage("");
                                sender.sendMessage(" " + serverTitle);
                                sender.sendMessage(" §6" + target.getName() + "§f님과 아이피가 같은 플레이어: {");

                                ArrayList<OfflinePlayer> samePlayers = getPlayersWithSameIp(target);
                                int index = 0;
                                int lastIndex = samePlayers.size();
                                for (OfflinePlayer samePlayer : samePlayers) {
                                    index++;
                                    boolean isLast = index == lastIndex;
                                    sender.sendMessage("  §7" + samePlayer.getName() + " §f(§7" + getSameIpList(target, samePlayer).getFirst() + "§f) [§7" + samePlayer.getUniqueId() + "§f]" + (!isLast ? "," : ""));
                                }

                                sender.sendMessage(" §f}");

                            });

                        }

                        else {

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            SendCommandMessage(sender, true, "same", "name");

                        }

                    }

                    else if (args[1].equalsIgnoreCase("ip")) {

                        if (args.length > 2) {

                            String ip = args[2];

                            Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {

                                sender.sendMessage("");
                                sender.sendMessage(" " + serverTitle);
                                sender.sendMessage(" §6" + ip + " §f아이피를 가진 플레이어: {");

                                ArrayList<OfflinePlayer> samePlayers = getPlayersWithSameIp(ip);
                                int index = 0;
                                int lastIndex = samePlayers.size();
                                for (OfflinePlayer samePlayer : samePlayers) {
                                    index++;
                                    boolean isLast = index == lastIndex;
                                    sender.sendMessage("  §7" + samePlayer.getName() + " §f[§7" + samePlayer.getUniqueId() + "§f]" + (!isLast ? "," : ""));
                                }

                                sender.sendMessage(" §f}");

                            });

                        }

                        else {

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            SendCommandMessage(sender, true, "same", "ip");

                        }

                    }

                    else {

                        sender.sendMessage("");
                        sender.sendMessage(" " + serverTitle);
                        SendCommandMessage(sender, true, "same", null);

                    }

                }

                else {

                    sender.sendMessage("");
                    sender.sendMessage(" " + serverTitle);
                    SendCommandMessage(sender, true, "same", null);

                }

            }

            else {

                sender.sendMessage("");
                sender.sendMessage(" " + serverTitle);
                SendCommandMessage(sender, true, null, null);

            }

        }

        else {

            sender.sendMessage("");
            sender.sendMessage(" " + serverTitle);
            SendCommandMessage(sender, true, null, null);

        }

        return false;

    }

    // conn 명령어 탭 완성
    public List<String> ConnTabComplete(CommandSender sender, Command command, String label, String[] args) {

        List<String> tabList = null;

        // 'data.connection.op' 권한이 없을 경우
        if (!sender.hasPermission("data.connection.op")) {
            return null;
        }

        if (args.length == 1) {

            tabList = new ArrayList<String>();

            tabList.add("info");
            tabList.add("same");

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

        else if (args[0].equalsIgnoreCase("same")) {

            if (args.length == 2) {

                tabList = new ArrayList<String>();

                tabList.add("name");
                tabList.add("ip");

                return tabList;

            }


            if (args[1].equalsIgnoreCase("name")) {

                if (args.length == 3) {

                    tabList = new ArrayList<String>();

                    for (Player player : Bukkit.getOnlinePlayers()) {
                        tabList.add(player.getName());
                    }

                    return tabList;

                }

            }

        }

        return null;

    }


    // 플레이어 입장
    @EventHandler
    private void PlayerJoinEvent(PlayerJoinEvent event) {

        Player player = event.getPlayer();
        String playerName = player.getName();
        String playerIp = player.getAddress().getAddress().getHostAddress();

        setName(player, playerName);
        addNameList(player, playerName);
        setIp(player, playerIp);
        addIpList(player, playerIp);
        setLastDate(player, new Date());
        addCount(player, 1);

    }


    private void SendCommandMessage(CommandSender sender, boolean isOp, String part1, String part2) {

        part1 = part1 == null ? "" : part1;
        part2 = part2 == null ? "" : part2;

        if (isOp) {

            switch (part1) {

                case "info":
                    sender.sendMessage(" §f§l/Conn Info §e§l<Player>§7§l: §f플레이어의 접속 정보를 확인합니다.");
                    break;

                case "same":

                    switch (part2) {

                        case "name":
                            sender.sendMessage(" §f§l/Conn Same Name §e§l<Player>§7§l: §f플레이어와 아이피가 같은 계정들을 확인합니다.");
                            break;

                        case "ip":
                            sender.sendMessage(" §f§l/Conn Same Ip §e§l<Ip>§7§l: §f해당 아이피의 계정들을 확인합니다.");
                            break;

                        default:
                            sender.sendMessage(" §f§l/Conn Same Name §e§l<Player>§7§l: §f플레이어와 아이피가 같은 계정들을 확인합니다.");
                            sender.sendMessage(" §f§l/Conn Same Ip §e§l<Ip>§7§l: §f해당 아이피의 계정들을 확인합니다.");

                    }

                    break;

                default:
                    sender.sendMessage(" §f§l/Conn Info §e§l<Player>§7§l: §f플레이어의 접속 정보를 확인합니다.");
                    sender.sendMessage(" §f§l/Conn Same Name §e§l<Player>§7§l: §f플레이어와 아이피가 같은 계정들을 확인합니다.");
                    sender.sendMessage(" §f§l/Conn Same Ip §e§l<Ip>§7§l: §f해당 아이피의 계정들을 확인합니다.");

            }

        }

        else {

            sender.sendMessage(serverTitle + " §f§l해당 명령어를 사용할 권한이 없습니다!");

        }

    }


    public JsonObject getConnection(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (plugin.getPlayer(player).get("Connection") == null) {
            plugin.getPlayer(player).add("Connection", new JsonObject()); // 데이터 생성
            plugin.SaveData(player); // 데이터 저장
        }

        return plugin.getPlayer(player).get("Connection").getAsJsonObject();

    }
    public void setConnection(OfflinePlayer player, JsonObject jsonObject) {
        plugin.getPlayer(player).add("Connection", jsonObject); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void removeConnection(OfflinePlayer player) {
        plugin.getPlayer(player).add("Connection", null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }

    public String getName(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (getConnection(player).get("Name") == null) {
            getConnection(player).addProperty("Name", player.getName()); // 데이터 생성
            plugin.SaveData(player); // 데이터 저장
        }

        return getConnection(player).get("Name").getAsString();

    }
    public void setName(OfflinePlayer player, String name) {

        // 데이터가 같지 않을 경우
        if (!getName(player).equals(name)) {
            ChangeNameEvent changeNameEvent = new ChangeNameEvent(player, getName(player), name);
            Bukkit.getPluginManager().callEvent(changeNameEvent);
        }

        getConnection(player).addProperty("Name", name); // 데이터 변경

        plugin.SaveData(player); // 데이터 저장

    }
    public void removeName(OfflinePlayer player) {
        getConnection(player).add("Name", null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }

    public ArrayList<String> getNameList(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (getConnection(player).get("NameList") == null) {

            // 데이터 생성
            JsonArray jsonArray = new JsonArray();
            jsonArray.add(player.getName());
            getConnection(player).add("NameList", jsonArray);

            plugin.SaveData(player); // 데이터 저장

        }

        return utility.toArrayList(getConnection(player).get("NameList").getAsJsonArray());

    }
    public void setNameList(OfflinePlayer player, ArrayList<String> list) {
        getConnection(player).add("NameList", utility.toJsonArray(list)); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void addNameList(OfflinePlayer player, String name) {

        // 데이터 변경
        ArrayList<String> list = new ArrayList<String>(getNameList(player));
        if (!list.contains(name)) { // 목록에 이름이 포함되어 있지 않을 경우
            list.add(name); // 목록에 이름 추가
        }
        getConnection(player).add("NameList", utility.toJsonArray(list));

        plugin.SaveData(player); // 데이터 저장

    }
    public void removeNameList(OfflinePlayer player) {
        getConnection(player).add("NameList", null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }
    public void removeNameList(OfflinePlayer player, String name) {

        // 데이터 변경
        ArrayList<String> list = new ArrayList<String>(getNameList(player));
        list.remove(name);
        getConnection(player).add("NameList", utility.toJsonArray(list));

        plugin.SaveData(player); // 데이터 저장

    }

    public String getIp(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (getConnection(player).get("Ip") == null) {
            getConnection(player).addProperty("Ip", player.getPlayer().getAddress().getAddress().getHostAddress()); // 데이터 생성
            plugin.SaveData(player); // 데이터 저장
        }

        return getConnection(player).get("Ip").getAsString();

    }
    public void setIp(OfflinePlayer player, String ip) {

        // 데이터가 같지 않을 경우
        if (!getIp(player).equals(ip)) {
            ChangeIpEvent changeIpEvent = new ChangeIpEvent(player, getIp(player), ip);
            Bukkit.getPluginManager().callEvent(changeIpEvent);
        }

        getConnection(player).addProperty("Ip", ip); // 데이터 변경

        plugin.SaveData(player); // 데이터 저장

    }
    public void removeIp(OfflinePlayer player) {
        getConnection(player).add("Ip", null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }

    public ArrayList<String> getIpList(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (getConnection(player).get("IpList") == null) {

            // 데이터 생성
            JsonArray jsonArray = new JsonArray();
            jsonArray.add(player.getPlayer().getAddress().getAddress().getHostAddress());
            getConnection(player).add("IpList", jsonArray);

            plugin.SaveData(player); // 데이터 저장

        }

        return utility.toArrayList(getConnection(player).get("IpList").getAsJsonArray());

    }
    public void setIpList(OfflinePlayer player, ArrayList<String> list) {
        getConnection(player).add("IpList", utility.toJsonArray(list)); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void addIpList(OfflinePlayer player, String ip) {

        // 데이터 변경
        ArrayList<String> list = new ArrayList<String>(getIpList(player));
        if (!list.contains(ip)) { // 목록에 아이피가 포함되어 있지 않을 경우
            list.add(ip); // 목록에 아이피 추가
        }
        getConnection(player).add("IpList", utility.toJsonArray(list));

        plugin.SaveData(player); // 데이터 저장

    }
    public void removeIpList(OfflinePlayer player) {
        getConnection(player).add("IpList", null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }
    public void removeIpList(OfflinePlayer player, String ip) {

        // 데이터 변경
        ArrayList<String> list = new ArrayList<String>(getIpList(player));
        list.remove(ip);
        getConnection(player).add("IpList", utility.toJsonArray(list));

        plugin.SaveData(player); // 데이터 저장

    }

    public Date getLastDate(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (getConnection(player).get("LastDate") == null) {
            getConnection(player).addProperty("LastDate", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())); // 데이터 생성
            plugin.SaveData(player); // 데이터 저장
        }

        Date date;
        try {
            String str = getConnection(player).get("LastDate").getAsString();
            date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(str);
        }
        catch(ParseException e) {
            date = null;
        }

        return date;

    }
    public void setLastDate(OfflinePlayer player, Date date) {

        // 데이터 변경
        String dateStr = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
        getConnection(player).addProperty("LastDate", dateStr);

        plugin.SaveData(player); // 데이터 저장

    }
    public void removeLastDate(OfflinePlayer player) {
        getConnection(player).add("LastDate", null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }

    public int getCount(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (getConnection(player).get("Count") == null) {
            getConnection(player).addProperty("Count", 0); // 데이터 생성
            plugin.SaveData(player); // 데이터 저장
        }

        return getConnection(player).get("Count").getAsInt();

    }
    public void setCount(OfflinePlayer player, int count) {
        getConnection(player).addProperty("Count", count); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void addCount(OfflinePlayer player, int count) {
        getConnection(player).addProperty("Count", getCount(player) + count); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void subtractCount(OfflinePlayer player, int count) {
        getConnection(player).addProperty("Count", getCount(player) - count); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void removeCount(OfflinePlayer player) {
        getConnection(player).add("Count", null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }


    public ArrayList<OfflinePlayer> getPlayersWithSameIp(OfflinePlayer player) {

        ArrayList<OfflinePlayer> playerList = new ArrayList<OfflinePlayer>();

        File[] fileList = new File(plugin.getDataFolder() + File.separator + "userData").listFiles();

        for (File file : fileList.clone()) {

            UUID uuid = UUID.fromString(file.getName().substring(0, file.getName().lastIndexOf(".")));
            OfflinePlayer filePlayer = Bukkit.getOfflinePlayer(uuid);

            if (getCount(filePlayer) == 0) {
                continue;
            }

            if (player.equals(filePlayer)) {
                continue;
            }


            for (String ip : getIpList(player)) {
                if (getIpList(filePlayer).contains(ip)) {
                    playerList.add(filePlayer);
                }
            }

        }

        return playerList;

    }
    public ArrayList<OfflinePlayer> getPlayersWithSameIp(String ip) {

        ArrayList<OfflinePlayer> playerList = new ArrayList<OfflinePlayer>();

        File[] fileList = new File(plugin.getDataFolder() + File.separator + "userData").listFiles();

        for (File file : fileList.clone()) {

            UUID uuid = UUID.fromString(file.getName().substring(0, file.getName().lastIndexOf(".")));
            OfflinePlayer filePlayer = Bukkit.getOfflinePlayer(uuid);

            if (getCount(filePlayer) == 0) {
                continue;
            }


            if (getIpList(filePlayer).contains(ip)) {
                playerList.add(filePlayer);
            }

        }

        return playerList;

    }
    public ArrayList<String> getSameIpList(OfflinePlayer player1, OfflinePlayer player2) {

        ArrayList<String> ipList = new ArrayList<String>();

        for (String ip1 : getIpList(player1)) {
            for (String ip2 : getIpList(player2)) {
                if (ip1.equals(ip2)) {
                    ipList.add(ip1);
                }
            }
        }

        return ipList;

    }

}
