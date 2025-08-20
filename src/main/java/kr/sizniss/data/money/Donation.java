package kr.sizniss.data.money;

import com.google.gson.*;
import kr.sizniss.data.money.event.AddDonationEvent;
import kr.sizniss.data.money.event.ViewDonationEvent;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static kr.sizniss.data.Data.*;

public class Donation {

    private JsonObject sponsor;
    private JsonObject ledger;

    private final String serverTitle = config.getServerTitle();


    public Donation() {

        LoadSponsor(); // 후원자 목록 불러오기
        LoadLedger(); // 후원 내역 불러오기

    }


    // donation 명령어 입력
    public boolean DonationCommand(CommandSender sender, Command command, String label, String[] args) {

        // 'data.money.admin' 권한이 없을 경우
        if (!sender.hasPermission("data.money.admin")) {
            SendCommandMessage(sender, false, null);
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

                    ViewDonationEvent viewDonationEvent = new ViewDonationEvent(sender, target);
                    Bukkit.getPluginManager().callEvent(viewDonationEvent);

                    if (!viewDonationEvent.isCancelled()) {

                        CommandSender eventViewer = viewDonationEvent.getViewer();
                        OfflinePlayer eventTarget = viewDonationEvent.getTarget();

                        eventViewer.sendMessage("");
                        eventViewer.sendMessage(" " + serverTitle);
                        eventViewer.sendMessage(" §fUUID: §7" + eventTarget.getUniqueId());
                        eventViewer.sendMessage(" §fName: §6" + eventTarget.getName());

                        if (getSponsor().get(eventTarget.getUniqueId().toString()) == null) { // 후원 내역이 없을 경우
                            eventViewer.sendMessage(" §fNameList: §7" + eventTarget.getName());
                            eventViewer.sendMessage(" §fAmount: §7" + 0);
                            eventViewer.sendMessage(" §fCash: §7" + new DecimalFormat("###,###").format(money.getMoney(eventTarget, "Cash")));
                        }
                        else { // 후원 내역이 있을 경우
                            eventViewer.sendMessage(" §fNameList: §7" + getSponsorNameList(eventTarget));
                            eventViewer.sendMessage(" §fAmount: §7" + new DecimalFormat("###,###").format(getSponsorAmount(eventTarget)));
                            eventViewer.sendMessage(" §fCash: §7" + new DecimalFormat("###,###").format(money.getMoney(eventTarget, "Cash")));
                        }

                        ViewDonationLog(eventViewer, eventTarget); // 로그 기록

                    }

                }

                else {

                    sender.sendMessage("");
                    sender.sendMessage(" " + serverTitle);
                    SendCommandMessage(sender, true, "info");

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

                        // 액수 값이 정수형이 아닐 경우
                        if (!args[2].chars().allMatch(Character::isDigit)) {
                            sender.sendMessage(serverTitle + " §f§l올바르지 않은 값(§e" + args[2] + "§f§l)을 입력하셨습니다!");
                            return false;
                        }

                        int amount = Integer.parseInt(args[2]);

                        AddDonationEvent addDonationEvent = new AddDonationEvent(target, amount);
                        Bukkit.getPluginManager().callEvent(addDonationEvent);

                        if (!addDonationEvent.isCancelled()) {

                            OfflinePlayer eventTarget = addDonationEvent.getPlayer();
                            int eventAmount = addDonationEvent.getAmount();

                            int prevAmount = getSponsorAmount(eventTarget);
                            int prevCash = money.getMoney(eventTarget, "Cash");

                            addDonationBreakdown(new Date(), eventTarget, eventAmount); // 후원 내역 추가
                            addTotalAmount(eventAmount); // 후원 장부 수정

                            // 후원 장부 이름과 플레이어 이름이 일치하지 않을 경우
                            if (!getSponsorName(eventTarget).equals(eventTarget.getName())) {
                                setSponsorName(eventTarget, eventTarget.getName());
                                addSponsorNameList(eventTarget, eventTarget.getName());
                            }
                            addSponsorAmount(eventTarget, eventAmount);

                            money.addMoney(sender, eventTarget, "Cash", eventAmount); // 자산 추가

                            int newAmount = getSponsorAmount(eventTarget);
                            int newCash = money.getMoney(eventTarget, "Cash");

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            sender.sendMessage(" §fUUID: §7" + eventTarget.getUniqueId());
                            sender.sendMessage(" §fName: §6" + eventTarget.getName());
                            sender.sendMessage(" §fNameList: §7" + getSponsorNameList(eventTarget));
                            sender.sendMessage(" §fAmount: §7" + new DecimalFormat("###,###").format(prevAmount) + " §f→ §7" + new DecimalFormat("###,###").format(newAmount) + " §f(§a+" + new DecimalFormat("###,###").format(eventAmount) + "§f)");
                            sender.sendMessage(" §fCash: §7" + new DecimalFormat("###,###").format(prevCash) + " §f→ §7" + new DecimalFormat("###,###").format(newCash) + " §f(§a+" + new DecimalFormat("###,###").format(eventAmount) + "§f)");

                            AddDonationLog(sender, eventTarget, eventAmount); // 로그 기록

                        }

                    }

                    else {

                        sender.sendMessage("");
                        sender.sendMessage(" " + serverTitle);
                        SendCommandMessage(sender, true, "add");

                    }

                }

                else {

                    sender.sendMessage("");
                    sender.sendMessage(" " + serverTitle);
                    SendCommandMessage(sender, true, "add");

                }

            }

            else {

                sender.sendMessage("");
                sender.sendMessage(" " + serverTitle);
                SendCommandMessage(sender, true, null);

            }

        }

        else {

            sender.sendMessage("");
            sender.sendMessage(" " + serverTitle);
            SendCommandMessage(sender, true, null);

        }

        return false;

    }

    // donation 명령어 탭 완성
    public List<String> DonationTabComplete(CommandSender sender, Command command, String label, String[] args) {

        List<String> tabList = null;

        // 'data.money.admin' 권한이 없을 경우
        if (!sender.hasPermission("data.money.admin")) {
            return null;
        }

        if (args.length == 1) {

            tabList = new ArrayList<String>();

            tabList.add("info");
            tabList.add("add");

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

        return null;

    }


    private void SendCommandMessage(CommandSender sender, boolean isAdmin, String part) {

        part = part == null ? "" : part;

        if (isAdmin) {

            switch (part) {

                case "info":
                    sender.sendMessage(" §f§l/Donation Info §e§l<Player>§7§l: §f플레이어의 후원 내역을 확인합니다.");
                    break;

                case "add":
                    sender.sendMessage(" §f§l/Donation Add §e§l<Player> <Amount>§7§l: §f플레이어의 후원 내역을 추가합니다.");
                    break;

                default:
                    sender.sendMessage(" §f§l/Donation Info §e§l<Player>§7§l: §f플레이어의 후원 내역을 확인합니다.");
                    sender.sendMessage(" §f§l/Donation Add §e§l<Player> <Amount>§7§l: §f플레이어의 후원 내역을 추가합니다.");

            }

        }

        else {

            sender.sendMessage(serverTitle + " §f§l해당 명령어를 사용할 권한이 없습니다!");

        }

    }


    // 후원자 목록 불러오기
    public void LoadSponsor() {

        File file = new File(plugin.getDataFolder() + File.separator + "donation", "sponsor.json");
        if (!file.exists()) {
            plugin.saveResource("sponsor.json", false);
            File savedFile = new File(plugin.getDataFolder(), "sponsor.json");
            if (savedFile.exists()) {
                savedFile.renameTo(file);
            }
        }

        try {

            InputStream inputStream = new FileInputStream(file);
            Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);

            JsonParser parser = new JsonParser();
            sponsor = parser.parse(reader).getAsJsonObject();

            reader.close();
            inputStream.close();

        }
        catch (FileNotFoundException ex) {
            ex.printStackTrace();
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    // 후원자 목록 저장
    public void SaveSponsor() {

        File file = new File(plugin.getDataFolder() + File.separator + "donation", "sponsor.json");
        if (!file.exists()) {
            plugin.saveResource("sponsor.json", false);
            File savedFile = new File(plugin.getDataFolder(), "sponsor.json");
            if (savedFile.exists()) {
                savedFile.renameTo(file);
            }
        }

        try {

            Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);

            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(sponsor, writer);
            writer.append(System.lineSeparator());
            writer.flush();

            writer.close();

        }
        catch (IOException ex) {
            ex.printStackTrace();
        }

    }


    // 후원금 총액
    public int getTotalAmount() {

        // 데이터가 없을 경우
        if (sponsor.get("TotalAmount") == null) {
            sponsor.addProperty("TotalAmount", 0); // 데이터 생성
            SaveSponsor(); // 데이터 저장
        }

        return sponsor.get("TotalAmount").getAsInt();

    }
    public void setTotalAmount(int amount) {
        sponsor.addProperty("TotalAmount", amount); // 데이터 변경
        SaveSponsor(); // 데이터 저장
    }
    public void addTotalAmount(int amount) {
        sponsor.addProperty("TotalAmount", getTotalAmount() + amount); // 데이터 변경
        SaveSponsor(); // 데이터 저장
    }
    public void subtractTotalAmount(int amount) {
        sponsor.addProperty("TotalAmount", getTotalAmount() - amount); // 데이터 변경
        SaveSponsor(); // 데이터 저장
    }
    public void removeTotalAmount() {
        sponsor.add("TotalAmount", null); // 데이터 제거
        SaveSponsor(); // 데이터 저장
    }

    // 후원자 목록
    public JsonObject getSponsor() {

        // 데이터가 없을 경우
        if (sponsor.get("Sponsor") == null) {
            sponsor.add("Sponsor", new JsonObject()); // 데이터 생성
            SaveSponsor(); // 데이터 저장
        }

        return sponsor.get("Sponsor").getAsJsonObject();

    }
    public void removeSponsor() {
        sponsor.add("Sponsor", null); // 데이터 제거
        SaveSponsor(); // 데이터 저장
    }

    // 후원자 플레이어
    public JsonObject getSponsorPlayer(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (getSponsor().get(player.getUniqueId().toString()) == null) {

            // 데이터 생성
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("Name", player.getName()); // 플레이어의 이름
            JsonArray jsonArray = new JsonArray();
            jsonArray.add(player.getName());
            jsonObject.add("NameList", jsonArray); // 플레이어의 이름 목록
            jsonObject.addProperty("Amount", 0); // 플레이어의 후원 금액
            getSponsor().add(player.getUniqueId().toString(), jsonObject); // 플레이어의 UUID

            SaveSponsor(); // 데이터 저장

        }

        return getSponsor().get(player.getUniqueId().toString()).getAsJsonObject();

    }
    public void removeSponsorPlayer(OfflinePlayer player) {
        getSponsor().add(player.getUniqueId().toString(), null); //  데이터 제거
        SaveSponsor(); // 데이터 저장
    }

    // 후원자 플레이어의 이름
    public String getSponsorName(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (getSponsorPlayer(player).get("Name") == null) {
            getSponsorPlayer(player).addProperty("Name", player.getName()); // 데이터 생성
            SaveSponsor(); // 데이터 저장
        }

        return getSponsorPlayer(player).get("Name").getAsString();

    }
    public void setSponsorName(OfflinePlayer player, String name) {
        getSponsorPlayer(player).addProperty("Name", name); // 데이터 변경
        SaveSponsor(); // 데이터 저장
    }
    public void removeSponsorName(OfflinePlayer player) {
        getSponsorPlayer(player).add("Name", null); // 데이터 제거
        SaveSponsor(); // 데이터 저장
    }

    // 후원자 플레이어의 이름 목록
    public ArrayList<String> getSponsorNameList(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (getSponsorPlayer(player).get("NameList") == null) {

            // 데이터 생성
            JsonArray jsonArray = new JsonArray();
            jsonArray.add(player.getName());
            getSponsorPlayer(player).add("NameList", jsonArray);

            SaveSponsor(); // 데이터 저장

        }

        return utility.toArrayList(getSponsorPlayer(player).get("NameList").getAsJsonArray());

    }
    public void setSponsorNameList(OfflinePlayer player, ArrayList<String> list) {
        getSponsorPlayer(player).add("NameList", utility.toJsonArray(list)); // 데이터 변경
        SaveSponsor(); // 데이터 저장
    }
    public void addSponsorNameList(OfflinePlayer player, String name) {

        // 데이터 변경
        ArrayList<String> list = new ArrayList<String>(getSponsorNameList(player));
        if (!list.contains(name)) { // 목록에 이름이 포함되어 있지 않을 경우
            list.add(name); // 목록에 이름 추가
        }
        getSponsorPlayer(player).add("NameList", utility.toJsonArray(list));

        SaveSponsor(); // 데이터 저장

    }
    public void removeSponsorNameList(OfflinePlayer player) {
        getSponsorPlayer(player).add("NameList", null); // 데이터 제거
        SaveSponsor(); // 데이터 저장
    }
    public void removeSponsorNameList(OfflinePlayer player, String name) {

        // 데이터 변경
        ArrayList<String> list = new ArrayList<String>(getSponsorNameList(player));
        list.remove(name);
        getSponsorPlayer(player).add("NameList", utility.toJsonArray(list));

        SaveSponsor(); // 데이터 저장

    }

    // 후원자 플레이어의 후원 금액
    public int getSponsorAmount(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (getSponsorPlayer(player).get("Amount") == null) {
            getSponsorPlayer(player).addProperty("Amount", 0); // 데이터 생성
            SaveSponsor(); // 데이터 저장
        }

        return getSponsorPlayer(player).get("Amount").getAsInt();

    }
    public void setSponsorAmount(OfflinePlayer player, int amount) {
        getSponsorPlayer(player).addProperty("Amount", amount); // 데이터 변경
        SaveSponsor(); // 데이터 저장
    }
    public void addSponsorAmount(OfflinePlayer player, int amount) {
        getSponsorPlayer(player).addProperty("Amount", getSponsorAmount(player) + amount); // 데이터 변경
        SaveSponsor(); // 데이터 저장
    }
    public void subtractSponsorAmount(OfflinePlayer player, int amount) {
        getSponsorPlayer(player).addProperty("Amount", getSponsorAmount(player) - amount); // 데이터 변경
        SaveSponsor(); // 데이터 저장
    }
    public void removeSponsorAmount(OfflinePlayer player) {
        getSponsorPlayer(player).add("Amount", null); // 데이터 제거
        SaveSponsor(); // 데이터 저장
    }


    // 후원 내역 불러오기
    public void LoadLedger() {

        File file = new File(plugin.getDataFolder() + File.separator + "donation", "ledger.json");

        if (!file.exists()) {
            try {
                if (file.createNewFile()) {
                    FileWriter fileWriter = new FileWriter(file);
                    fileWriter.write("{}");
                    fileWriter.close();
                }
            }
            catch (IOException ex) {
                ex.printStackTrace();
            }
        }

        try {
            InputStream inputStream = new FileInputStream(file);
            Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);

            JsonParser parser = new JsonParser();
            ledger = parser.parse(reader).getAsJsonObject();

            reader.close();
            inputStream.close();
        }
        catch (FileNotFoundException ex) {
            ex.printStackTrace();
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    // 후원 내역 저장
    public void SaveLedger() {

        File file = new File(plugin.getDataFolder() + File.separator + "donation", "ledger.json");

        if (!file.exists()) {
            try {
                FileWriter fileWriter = new FileWriter(file);
                fileWriter.write("{}");
                fileWriter.close();
            }
            catch (IOException ex) {
                ex.printStackTrace();
            }
        }

        try {
            Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);

            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(ledger, writer);
            writer.append(System.lineSeparator());
            writer.flush();

            writer.close();
        }
        catch (IOException ex) {
            ex.printStackTrace();
        }

    }


    // 후원 내역 추가
    public void addDonationBreakdown(Date date, OfflinePlayer player, int amount) {

        // 데이터 변경
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("UUID", player.getUniqueId().toString()); // 플레이어의 UUID
        jsonObject.addProperty("Name", player.getName()); // 플레이어의 이름
        jsonObject.addProperty("Amount", amount); // 후원 금액
        ledger.add(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date), jsonObject); // 후원 날짜

        SaveLedger(); // 데이터 저장

    }


    // 후원 내역 조회 로그
    public void ViewDonationLog(CommandSender viewer, OfflinePlayer target) {
        String viewerName = viewer != null ? viewer.getName() : "CONSOLE";
        logger.Log(viewerName + ": View " + target.getName() + "'s donation details");
    }

    // 후원 로그
    public void AddDonationLog(CommandSender commander, OfflinePlayer target, int amount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": " + target.getName() + " donates " + new DecimalFormat("###,###").format(amount) + " won to the server");
    }

}
