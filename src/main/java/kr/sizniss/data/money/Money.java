package kr.sizniss.data.money;

import com.google.gson.JsonObject;
import kr.sizniss.data.money.event.*;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static kr.sizniss.data.Data.*;

public class Money {

    private ArrayList<String> moneys;

    private final String serverTitle = config.getServerTitle();


    public Money() {

        moneys = new ArrayList<String>();
        moneys.add("Cash");
        moneys.add("Gold");
        moneys.add("Diamond");
        moneys.add("Emerald");

    }


    // money 명령어 입력
    public boolean MoneyCommand(CommandSender sender, Command command, String label, String[] args) {

        // 'data.money.user' 권한이 없을 경우
        if (!sender.hasPermission("data.money.user")) {
            SendCommandMessage(sender, false, false, null);
            return false;
        }

        if (args.length > 0) {

            if (args[0].equalsIgnoreCase("admin")) {

                // 'data.money.admin' 권한이 없을 경우
                if (!sender.hasPermission("data.money.admin")) {
                    SendCommandMessage(sender, false, false, null);
                    return false;
                }

                if (args.length > 1) {

                    if (args[1].equalsIgnoreCase("view")) {

                        if (args.length > 2) {

                            OfflinePlayer target = Bukkit.getOfflinePlayer(args[2]);

                            // 대상이 서버에 접속한 이력이 없는 경우
                            if (!target.hasPlayedBefore() && !target.isOnline()) {
                                sender.sendMessage(serverTitle + " §f§l'§6" + args[2] + "§f§l' 플레이어를 찾을 수 없습니다!");
                                return false;
                            }

                            HashMap<String, Integer> moneyMap = viewMoney(sender, target); // 플레이어 돈 조회

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            sender.sendMessage(" §fUUID: §7" + target.getUniqueId());
                            sender.sendMessage(" §fName: §6" + target.getName());
                            sender.sendMessage(" §fMoney: {");

                            int index = 0;
                            int lastIndex = moneys.size();
                            for (String money : moneys) {
                                index++;
                                boolean isLast = index == lastIndex;
                                sender.sendMessage("  §f" + money + ": §7" + new DecimalFormat("###,###").format(moneyMap.get(money)) + (isLast ? "§f" : "§f,"));
                            }

                            sender.sendMessage(" §f}");

                        }

                        else {

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            SendCommandMessage(sender, true, false, "view");

                        }

                    }

                    else if (args[1].equalsIgnoreCase("set")) {

                        if (args.length > 2) {

                            OfflinePlayer target = Bukkit.getOfflinePlayer(args[2]);

                            // 대상이 서버에 접속한 이력이 없는 경우
                            if (!target.hasPlayedBefore() && !target.isOnline()) {
                                sender.sendMessage(serverTitle + " §f§l'§6" + args[2] + "§f§l' 플레이어를 찾을 수 없습니다!");
                                return false;
                            }

                            if (args.length > 3) {

                                String money = args[3];

                                // 존재하는 돈이 아닐 경우
                                if (!moneys.contains(money)) {
                                    sender.sendMessage(serverTitle + " §f§l'§e" + money + "§f§l'은(는) 존재하지 않습니다!");
                                    return false;
                                }

                                if (args.length > 4) {

                                    // 액수 값이 정수형이 아닐 경우
                                    if (!args[4].chars().allMatch(Character::isDigit)) {
                                        sender.sendMessage(serverTitle + " §f§l올바르지 않은 값(§e" + args[4] + "§f§l)을 입력하셨습니다!");
                                        return false;
                                    }

                                    int amount = Integer.parseInt(args[4]);

                                    int prevAmount = getMoney(target, money);
                                    setMoney(sender, target, money, amount); // 돈 설정
                                    int newAmount = getMoney(target, money);

                                    sender.sendMessage("");
                                    sender.sendMessage(" " + serverTitle);
                                    sender.sendMessage(" §fUUID: §7" + target.getUniqueId());
                                    sender.sendMessage(" §fName: §6" + target.getName());
                                    sender.sendMessage(" §fMoney: {");
                                    sender.sendMessage("  §f" + money + ": §7" + new DecimalFormat("###,###").format(prevAmount) + " §f→ §a" + new DecimalFormat("###,###").format(newAmount));
                                    sender.sendMessage(" §f}");

                                }

                                else {

                                    sender.sendMessage("");
                                    sender.sendMessage(" " + serverTitle);
                                    SendCommandMessage(sender, true, false, "set");

                                }

                            }

                            else {

                                sender.sendMessage("");
                                sender.sendMessage(" " + serverTitle);
                                SendCommandMessage(sender, true, false, "set");

                            }

                        }

                        else {

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            SendCommandMessage(sender, true, false, "set");

                        }

                    }

                    else if (args[1].equalsIgnoreCase("add")) {

                        if (args.length > 2) {

                            OfflinePlayer target = Bukkit.getOfflinePlayer(args[2]);

                            // 대상이 서버에 접속한 이력이 없는 경우
                            if (!target.hasPlayedBefore() && !target.isOnline()) {
                                sender.sendMessage(serverTitle + " §f§l'§6" + args[2] + "§f§l' 플레이어를 찾을 수 없습니다!");
                                return false;
                            }

                            if (args.length > 3) {

                                String money = args[3];

                                // 존재하는 돈이 아닐 경우
                                if (!moneys.contains(money)) {
                                    sender.sendMessage(serverTitle + " §f§l'§e" + money + "§f§l'은(는) 존재하지 않습니다!");
                                    return false;
                                }

                                if (args.length > 4) {

                                    // 액수 값이 정수형이 아닐 경우
                                    if (!args[4].chars().allMatch(Character::isDigit)) {
                                        sender.sendMessage(serverTitle + " §f§l올바르지 않은 값(§e" + args[4] + "§f§l)을 입력하셨습니다!");
                                        return false;
                                    }

                                    int amount = Integer.parseInt(args[4]);

                                    int prevAmount = getMoney(target, money);
                                    addMoney(sender, target, money, amount); // 돈 설정
                                    int newAmount = getMoney(target, money);

                                    sender.sendMessage("");
                                    sender.sendMessage(" " + serverTitle);
                                    sender.sendMessage(" §fUUID: §7" + target.getUniqueId());
                                    sender.sendMessage(" §fName: §6" + target.getName());
                                    sender.sendMessage(" §fMoney: {");
                                    sender.sendMessage("  §f" + money + ": §7" + new DecimalFormat("###,###").format(prevAmount) + " §f→ §7" + new DecimalFormat("###,###").format(newAmount) + " §f(§a+" + new DecimalFormat("###,###").format(amount) + "§f)");
                                    sender.sendMessage(" §f}");

                                }

                                else {

                                    sender.sendMessage("");
                                    sender.sendMessage(" " + serverTitle);
                                    SendCommandMessage(sender, true, false, "add");

                                }

                            }

                            else {

                                sender.sendMessage("");
                                sender.sendMessage(" " + serverTitle);
                                SendCommandMessage(sender, true, false, "add");

                            }

                        }

                        else {

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            SendCommandMessage(sender, true, false, "add");

                        }

                    }

                    else if (args[1].equalsIgnoreCase("subtract")) {

                        if (args.length > 2) {

                            OfflinePlayer target = Bukkit.getOfflinePlayer(args[2]);

                            // 대상이 서버에 접속한 이력이 없는 경우
                            if (!target.hasPlayedBefore() && !target.isOnline()) {
                                sender.sendMessage(serverTitle + " §f§l'§6" + args[2] + "§f§l' 플레이어를 찾을 수 없습니다!");
                                return false;
                            }

                            if (args.length > 3) {

                                String money = args[3];

                                // 존재하는 돈이 아닐 경우
                                if (!moneys.contains(money)) {
                                    sender.sendMessage(serverTitle + " §f§l'§e" + money + "§f§l'은(는) 존재하지 않습니다!");
                                    return false;
                                }

                                if (args.length > 4) {

                                    // 액수 값이 정수형이 아닐 경우
                                    if (!args[4].chars().allMatch(Character::isDigit)) {
                                        sender.sendMessage(serverTitle + " §f§l올바르지 않은 값(§e" + args[4] + "§f§l)을 입력하셨습니다!");
                                        return false;
                                    }

                                    int amount = Integer.parseInt(args[4]);

                                    int prevAmount = getMoney(target, money);
                                    subtractMoney(sender, target, money, amount); // 돈 설정
                                    int newAmount = getMoney(target, money);

                                    sender.sendMessage("");
                                    sender.sendMessage(" " + serverTitle);
                                    sender.sendMessage(" §fUUID: §7" + target.getUniqueId());
                                    sender.sendMessage(" §fName: §6" + target.getName());
                                    sender.sendMessage(" §fMoney: {");
                                    sender.sendMessage("  §f" + money + ": §7" + new DecimalFormat("###,###").format(prevAmount) + " §f→ §7" + new DecimalFormat("###,###").format(newAmount) + " §f(§c-" + new DecimalFormat("###,###").format(amount) + "§f)");
                                    sender.sendMessage(" §f}");

                                }

                                else {

                                    sender.sendMessage("");
                                    sender.sendMessage(" " + serverTitle);
                                    SendCommandMessage(sender, true, false, "subtract");

                                }

                            }

                            else {

                                sender.sendMessage("");
                                sender.sendMessage(" " + serverTitle);
                                SendCommandMessage(sender, true, false, "subtract");

                            }

                        }

                        else {

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            SendCommandMessage(sender, true, false, "subtract");

                        }

                    }

                    else {

                        sender.sendMessage("");
                        sender.sendMessage(" " + serverTitle);
                        SendCommandMessage(sender, true, false, null);

                    }

                }

                else {

                    sender.sendMessage("");
                    sender.sendMessage(" " + serverTitle);
                    SendCommandMessage(sender, true, false, null);

                }

            }

            else if (args[0].equalsIgnoreCase("view")) {

                // 입력자가 플레이어가 아닐 경우
                if (!(sender instanceof Player)) {
                    sender.sendMessage(serverTitle + " §f§l플레이어만 입력 가능한 명령어입니다!");
                    return false;
                }

                OfflinePlayer target = ((Player) sender).getPlayer();

                HashMap<String, Integer> moneyMap = viewMoney(sender, target); // 플레이어 돈 조회

                sender.sendMessage("");
                sender.sendMessage(" " + serverTitle);
                sender.sendMessage(" §fUUID: §7" + target.getUniqueId());
                sender.sendMessage(" §fName: §6" + target.getName());
                sender.sendMessage(" §fMoney: {");

                int index = 0;
                int lastIndex = moneys.size();
                for (String money : moneys) {
                    index++;
                    boolean isLast = index == lastIndex;
                    sender.sendMessage("  §f" + money + ": §7" + new DecimalFormat("###,###").format(moneyMap.get(money)) + (isLast ? "§f" : "§f,"));
                }

                sender.sendMessage(" §f}");

            }

            else if (args[0].equalsIgnoreCase("send")) {

                // 입력자가 플레이어가 아닐 경우
                if (!(sender instanceof Player)) {
                    sender.sendMessage(serverTitle + " §f§l플레이어만 입력 가능한 명령어입니다!");
                    return false;
                }

                OfflinePlayer sSender = ((Player) sender).getPlayer();

                if (args.length > 1) {

                    OfflinePlayer sReceiver = Bukkit.getOfflinePlayer(args[1]);

                    // 수신자가 서버에 접속한 이력이 없을 경우
                    if (!sReceiver.hasPlayedBefore() && !sReceiver.isOnline()) {
                        sender.sendMessage(serverTitle + " §f§l'§6" + args[1] + "§f§l' 플레이어를 찾을 수 없습니다!");
                        return false;
                    }

                    // 송신자와 수신자가 같을 경우
                    if (sSender == sReceiver) {
                        sender.sendMessage(serverTitle + " §f§l자기 자신에게는 송금할 수 없습니다!");
                        return false;
                    }

                    if (args.length > 2) {

                        String money = args[2];

                        // 존재하는 돈이 아닐 경우
                        if (!moneys.contains(money)) {
                            sender.sendMessage(serverTitle + " §f§l'§e" + money + "§f§l'은(는) 존재하지 않습니다!");
                            return false;
                        }

                        if (args.length > 3) {

                            // 액수 값이 정수형이 아닐 경우
                            if (!args[3].chars().allMatch(Character::isDigit)) {
                                sender.sendMessage(serverTitle + " §f§l올바르지 않은 값(§e" + args[3] + "§f§l)을 입력하셨습니다!");
                                return false;
                            }

                            int amount = Integer.parseInt(args[3]);

                            boolean sendSuccess = sendMoney(sender, sSender, sReceiver, money, amount);
                            if (sendSuccess) { // 송금에 성공한 경우
                                sender.sendMessage(serverTitle + " §f§l'§6" + sReceiver.getName() + "§f§l' 플레이어에게 §e" + new DecimalFormat("###,###").format(amount) + " " + money + "§f§l(을)를 송금하였습니다.");
                            }
                            else { // 송금에 실패한 경우
                                sender.sendMessage(serverTitle + " §f§l잔액이 부족합니다!");
                            }

                        }

                        else {

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            SendCommandMessage(sender, false, true, "send");

                        }

                    }

                    else {

                        sender.sendMessage("");
                        sender.sendMessage(" " + serverTitle);
                        SendCommandMessage(sender, false, true, "send");

                    }

                }

                else {

                    sender.sendMessage("");
                    sender.sendMessage(" " + serverTitle);
                    SendCommandMessage(sender, false, true, "send");

                }

            }

            else {

                sender.sendMessage("");
                sender.sendMessage(" " + serverTitle);

                // 'data.money.admin' 권한이 있을 경우
                if (sender.hasPermission("data.money.admin")) {
                    SendCommandMessage(sender, true, false, null);
                }

                SendCommandMessage(sender, false, true, null);

            }

        }

        else {

            sender.sendMessage("");
            sender.sendMessage(" " + serverTitle);

            // 'data.money.admin' 권한이 있을 경우
            if (sender.hasPermission("data.money.admin")) {
                SendCommandMessage(sender, true, false, null);
            }

            // 'data.money.user' 권한이 있을 경우
            if (sender.hasPermission("data.money.user")) {
                SendCommandMessage(sender, false, true, null);
            }

        }

        return false;

    }

    // money 명령어 탭 완성
    public List<String> MoneyTabComplete(CommandSender sender, Command command, String label, String[] args) {

        List<String> tabList = null;

        // 'data.money.user' 권한이 없을 경우
        if (!sender.hasPermission("data.money.user")) {
            return null;
        }

        if (args.length == 1) {

            tabList = new ArrayList<String>();

            // 'data.money.admin' 권한이 있을 경우
            if (sender.hasPermission("data.money.admin")) {
                tabList.add("admin");
            }

            tabList.add("view");
            tabList.add("send");

            return tabList;

        }


        if (args[0].equalsIgnoreCase("admin")) {

            // 'data.money.admin' 권한이 없을 경우
            if (!sender.hasPermission("data.money.admin")) {
                return null;
            }

            if (args.length == 2) {

                tabList = new ArrayList<String>();

                tabList.add("view");
                tabList.add("set");
                tabList.add("add");
                tabList.add("subtract");

                return tabList;

            }


            if (args[1].equalsIgnoreCase("view")) {

                if (args.length == 3) {

                    tabList = new ArrayList<String>();

                    for (Player player : Bukkit.getOnlinePlayers()) {
                        tabList.add(player.getName());
                    }

                    return tabList;

                }

            }

            else if (args[1].equalsIgnoreCase("set")) {

                if (args.length == 3) {

                    tabList = new ArrayList<String>();

                    for (Player player : Bukkit.getOnlinePlayers()) {
                        tabList.add(player.getName());
                    }

                    return tabList;

                }

                if (args.length == 4) {

                    tabList = new ArrayList<String>();

                    for (String money : moneys) {
                        tabList.add(money);
                    }

                    return tabList;

                }

            }

            else if (args[1].equalsIgnoreCase("add")) {

                if (args.length == 3) {

                    tabList = new ArrayList<String>();

                    for (Player player : Bukkit.getOnlinePlayers()) {
                        tabList.add(player.getName());
                    }

                    return tabList;

                }

                if (args.length == 4) {

                    tabList = new ArrayList<String>();

                    for (String money : moneys) {
                        tabList.add(money);
                    }

                    return tabList;

                }

            }

            else if (args[1].equalsIgnoreCase("subtract")) {

                if (args.length == 3) {

                    tabList = new ArrayList<String>();

                    for (Player player : Bukkit.getOnlinePlayers()) {
                        tabList.add(player.getName());
                    }

                    return tabList;

                }

                if (args.length == 4) {

                    tabList = new ArrayList<String>();

                    for (String money : moneys) {
                        tabList.add(money);
                    }

                    return tabList;

                }

            }

        }

        else if (args[0].equalsIgnoreCase("send")) {

            if (args.length == 2) {

                tabList = new ArrayList<String>();

                for (Player player : Bukkit.getOnlinePlayers()) {
                    tabList.add(player.getName());
                }

                return tabList;

            }

            if (args.length == 3) {

                tabList = new ArrayList<String>();

                for (String money : moneys) {
                    tabList.add(money);
                }

                return tabList;

            }

        }

        return null;

    }


    private void SendCommandMessage(CommandSender sender, boolean isAdmin, boolean isUser, String part) {

        part = part == null ? "" : part;

        if (isAdmin) {

            switch (part) {

                case "view":
                    sender.sendMessage(" §f§l/Money Admin View §e§l<Player>§7§l: §f플레이어의 돈을 조회합니다.");
                    break;

                case "set":
                    sender.sendMessage(" §f§l/Money Admin Set §e§l<Player> <Money> <Amount>§7§l: §f플레이어의 돈을 설정합니다.");
                    break;

                case "add":
                    sender.sendMessage(" §f§l/Money Admin Add §e§l<Player> <Money> <Amount>§7§l: §f플레이어의 돈을 추가합니다.");
                    break;

                case "subtract":
                    sender.sendMessage(" §f§l/Money Admin Subtract §e§l<Player> <Money> <Amount>§7§l: §f플레이어의 돈을 차감합니다.");
                    break;

                default:
                    sender.sendMessage(" §f§l/Money Admin View §e§l<Player>§7§l: §f플레이어의 돈을 조회합니다.");
                    sender.sendMessage(" §f§l/Money Admin Set §e§l<Player> <Money> <Amount>§7§l: §f플레이어의 돈을 설정합니다.");
                    sender.sendMessage(" §f§l/Money Admin Add §e§l<Player> <Money> <Amount>§7§l: §f플레이어의 돈을 추가합니다.");
                    sender.sendMessage(" §f§l/Money Admin Subtract §e§l<Player> <Money> <Amount>§7§l: §f플레이어의 돈을 차감합니다.");

            }

        }

        else if (isUser) {

            switch (part) {

                case "view":
                    sender.sendMessage(" §f§l/Money View§7§l: §f자신의 돈을 조회합니다.");
                    break;

                case "send":
                    sender.sendMessage(" §f§l/Money Send §e§l<Player> <Money> <Amount>§7§l: §f플레이어에게 돈을 송금합니다.");
                    break;

                default:
                    sender.sendMessage(" §f§l/Money View§7§l: §f자신의 돈을 조회합니다.");
                    sender.sendMessage(" §f§l/Money Send §e§l<Player> <Money> <Amount>§7§l: §f플레이어에게 돈을 송금합니다.");

            }

        }

        else {

            sender.sendMessage(serverTitle + " §f§l해당 명령어를 사용할 권한이 없습니다!");

        }

    }


    public ArrayList<String> getMoneys() {
        return moneys;
    }
    public void setMoneys(ArrayList<String> moneys) {
        this.moneys = moneys;
    }


    public JsonObject getMoney(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (plugin.getPlayer(player).get("Money") == null) {

            // 데이터 생성
            JsonObject jsonObject = new JsonObject();
            for (String money : moneys) {
                jsonObject.addProperty(money, 0);
            }
            plugin.getPlayer(player).add("Money", jsonObject);

            plugin.SaveData(player); // 데이터 저장

        }

        return plugin.getPlayer(player).get("Money").getAsJsonObject();

    }
    public void setMoney(OfflinePlayer player, JsonObject jsonObject) {
        plugin.getPlayer(player).add("Money", jsonObject); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void removeMoney(OfflinePlayer player) {
        plugin.getPlayer(player).add("Money", null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }

    public int getMoney(OfflinePlayer player, String money) {

        // 존재하지 않는 돈일 경우
        if (!moneys.contains(money)) {
            return 0;
        }

        // 데이터가 없을 경우
        if (getMoney(player).get(money) == null) {
            getMoney(player).addProperty(money, 0); // 데이터 생성
            plugin.SaveData(player); // 데이터 저장
        }

        return getMoney(player).get(money).getAsInt();

    }
    public void setMoney(OfflinePlayer player, String money, int amount) {
        setMoney(null, player, money, amount);
    }
    public void setMoney(CommandSender commander, OfflinePlayer player, String money, int amount) {

        int currentAmount = getMoney(player, money);

        ChangeMoneyEvent changeMoneyEvent = new ChangeMoneyEvent(player, money, currentAmount, amount);
        Bukkit.getPluginManager().callEvent(changeMoneyEvent);

        if (!changeMoneyEvent.isCancelled()) {

            OfflinePlayer eventPlayer = changeMoneyEvent.getPlayer();
            String eventMoney = changeMoneyEvent.getMoney();
            int eventNewAmount = changeMoneyEvent.getNewAmount();

            getMoney(eventPlayer).addProperty(eventMoney, eventNewAmount); // 데이터 변경
            plugin.SaveData(eventPlayer); // 데이터 저장
            SetMoneyLog(commander, eventPlayer, eventMoney, eventNewAmount); // 로그 기록

        }

    }
    public void addMoney(OfflinePlayer player, String money, int amount) {
        addMoney(null, player, money, amount);
    }
    public void addMoney(CommandSender commander, OfflinePlayer player, String money, int amount) {

        int currentAmount = getMoney(player, money);

        AddMoneyEvent addMoneyEvent = new AddMoneyEvent(player, money, currentAmount, amount);
        Bukkit.getPluginManager().callEvent(addMoneyEvent);

        if (!addMoneyEvent.isCancelled()) {

            OfflinePlayer eventPlayer = addMoneyEvent.getPlayer();
            String eventMoney = addMoneyEvent.getMoney();
            int eventNewAmount = addMoneyEvent.getNewAmount();
            int eventAmount = addMoneyEvent.getAmount();

            getMoney(eventPlayer).addProperty(eventMoney, eventNewAmount); // 데이터 변경
            plugin.SaveData(eventPlayer); // 데이터 저장
            AddMoneyLog(commander, eventPlayer, eventMoney, eventAmount); // 로그 기록

        }

    }
    public void subtractMoney(OfflinePlayer player, String money, int amount) {
        subtractMoney(null, player, money, amount);
    }
    public void subtractMoney(CommandSender commander, OfflinePlayer player, String money, int amount) {

        int currentAmount = getMoney(player, money);

        SubtractMoneyEvent subtractMoneyEvent = new SubtractMoneyEvent(player, money, currentAmount, amount);
        Bukkit.getPluginManager().callEvent(subtractMoneyEvent);

        if(!subtractMoneyEvent.isCancelled()) {

            OfflinePlayer eventPlayer = subtractMoneyEvent.getPlayer();
            String eventMoney = subtractMoneyEvent.getMoney();
            int eventNewAmount = subtractMoneyEvent.getNewAmount();
            int eventAmount = subtractMoneyEvent.getAmount();

            getMoney(eventPlayer).addProperty(eventMoney, eventNewAmount); // 데이터 변경
            plugin.SaveData(eventPlayer); // 데이터 저장
            SubtractMoneyLog(commander, eventPlayer, eventMoney, eventAmount); // 로그 기록

        }

    }

    public HashMap<String, Integer> viewMoney(OfflinePlayer target) {
        return viewMoney(null, target);
    }
    public HashMap<String, Integer> viewMoney(CommandSender viewer, OfflinePlayer target) {

        HashMap<String, Integer> moneyMap = new HashMap<String, Integer>();

        for (String money : moneys) {
            moneyMap.put(money, getMoney(target, money));
        }

        ViewMoneyEvent viewMoneyEvent = new ViewMoneyEvent(viewer, target, moneyMap);
        Bukkit.getPluginManager().callEvent(viewMoneyEvent);

        if (!viewMoneyEvent.isCancelled()) {

            CommandSender eventViewer = viewMoneyEvent.getViewer();
            OfflinePlayer eventTarget = viewMoneyEvent.getTarget();
            HashMap<String, Integer> eventMoneyMap = viewMoneyEvent.getMoneyMap();

            ViewMoneyLog(eventViewer, eventTarget); // 로그 기록

            return eventMoneyMap;

        }

        return null;

    }

    public boolean sendMoney(OfflinePlayer sender, OfflinePlayer receiver, String money, int amount) {
        return sendMoney(null, sender, receiver, money, amount);
    }
    public boolean sendMoney(CommandSender commander, OfflinePlayer sender, OfflinePlayer receiver, String money, int amount) {

        // 돈 액수가 부족할 경우
        if (getMoney(sender, money) < amount) {
            SendMoneyFailureLog(commander, sender, receiver, money, amount); // 로그 기록
            return false;
        }

        SendMoneyEvent sendMoneyEvent = new SendMoneyEvent(sender, receiver, money, amount);
        Bukkit.getPluginManager().callEvent(sendMoneyEvent);

        OfflinePlayer eventSender = sendMoneyEvent.getSender();
        OfflinePlayer eventReceiver = sendMoneyEvent.getReceiver();
        String eventMoney = sendMoneyEvent.getMoney();
        int eventAmount = sendMoneyEvent.getAmount();

        if (!sendMoneyEvent.isCancelled()) {

            subtractMoney(commander, eventSender, eventMoney, eventAmount); // 돈 차감
            addMoney(commander, eventReceiver, eventMoney, eventAmount); // 돈 추가
            
            SendMoneySuccessLog(commander, eventSender, eventReceiver, eventMoney, eventAmount); // 로그 기록
            return true;

        }

        SendMoneyFailureLog(commander, eventSender, eventReceiver, eventMoney, eventAmount); // 로그 기록
        return false;

    }


    public void ViewMoneyLog(CommandSender viewer, OfflinePlayer target) {
        String viewerName = viewer != null ? viewer.getName() : "CONSOLE";
        logger.Log(viewerName + ": View " + target.getName() + "'s money");
    }

    public void SetMoneyLog(CommandSender commander, OfflinePlayer target, String money, int amount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": Set " + target.getName() + "'s " + money + " to " + new DecimalFormat("###,###").format(amount));
    }
    public void AddMoneyLog(CommandSender commander, OfflinePlayer target, String money, int amount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": Add " + new DecimalFormat("###,###").format(amount) + " to " + target.getName() + "'s " + money);
    }
    public void SubtractMoneyLog(CommandSender commander, OfflinePlayer target, String money, int amount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": Subtract " + new DecimalFormat("###,###").format(amount) + " from " + target.getName() + "'s " + money);
    }

    public void SendMoneySuccessLog(CommandSender commander, OfflinePlayer sender, OfflinePlayer receiver, String money, int amount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": " + sender.getName() + " sends " + new DecimalFormat("###,###").format(amount) + " " + money + " to " + receiver.getName());
    }
    public void SendMoneyFailureLog(CommandSender commander, OfflinePlayer sender, OfflinePlayer receiver, String money, int amount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": " + sender.getName() + " fails to sends " + new DecimalFormat("###,###").format(amount) + " " + money + " to " + receiver.getName());
    }

}
