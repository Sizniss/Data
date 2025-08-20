package kr.sizniss.data.codi;

import com.google.gson.JsonObject;
import kr.sizniss.data.codi.event.ChangeColorEvent;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;

import static kr.sizniss.data.Data.*;

public class Codi {

    private ArrayList<String> parts;
    private ArrayList<String> colors;

    private final String serverTitle = config.getServerTitle();


    public Codi() {

        parts = new ArrayList<String>();
        parts.add("BorderColor");
        parts.add("PrefixColor");
        parts.add("NickColor");
        parts.add("ChatColor");

        colors = new ArrayList<String>();
        colors.add("White");
        colors.add("Green");
        colors.add("Skyblue");
        colors.add("Pink");
        colors.add("Magenta");
        colors.add("Yellow");

    }


    public ArrayList<String> getParts() {
        return parts;
    }
    public void setParts(ArrayList<String> parts) {
        this.parts = parts;
    }

    public ArrayList<String> getColors() {
        return colors;
    }
    public void setColors(ArrayList<String> colors) {
        this.colors = colors;
    }


    public JsonObject getCodi(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (plugin.getPlayer(player).get("Codi") == null) {

            // 데이터 생성
            JsonObject jsonObject1 = new JsonObject();
            for (String part : parts) {
                JsonObject jsonObject2 = new JsonObject();
                for (String color : colors) {
                    if (color.equals("White")) jsonObject2.addProperty(color, true);
                    else jsonObject2.addProperty(color, false);
                }
                jsonObject1.add(part, jsonObject2);
            }
            plugin.getPlayer(player).add("Codi", jsonObject1);

            plugin.SaveData(player); // 데이터 저장

        }

        return plugin.getPlayer(player).get("Codi").getAsJsonObject();

    }
    public void setCodi(OfflinePlayer player, JsonObject jsonObject) {
        plugin.getPlayer(player).add("Codi", jsonObject); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void removeCodi(OfflinePlayer player) {
        plugin.getPlayer(player).add("Codi", null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }

    public JsonObject getPart(OfflinePlayer player, String part) {

        // 존재하지 않는 부분일 경우
        if (!parts.contains(part)) {
            return null;
        }

        // 데이터가 없을 경우
        if (getCodi(player).get(part) == null) {

            // 데이터 생성
            JsonObject jsonObject = new JsonObject();
            for (String color : colors) {
                if (color.equals("White")) jsonObject.addProperty(color, true);
                else jsonObject.addProperty(color, false);
            }
            getCodi(player).add(part, jsonObject);

            plugin.SaveData(player); // 데이터 저장

        }

        return getCodi(player).get(part).getAsJsonObject();

    }
    public void setPart(OfflinePlayer player, String part, JsonObject jsonObject) {
        getCodi(player).add(part, jsonObject); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void removePart(OfflinePlayer player, String part) {
        getCodi(player).add(part, null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }

    public boolean getColor(OfflinePlayer player, String part, String color) {

        // 존재하지 않는 부분일 경우
        if (!parts.contains(part)) {
            return false;
        }

        // 존재하지 않는 색일 경우
        if (!colors.contains(color)) {
            return false;
        }

        // 데이터가 없을 경우
        if (getPart(player, part).get(color) == null) {

            // 데이터 생성
            if (color.equals("White")) getPart(player,part).addProperty(color, true);
            else getPart(player,part).addProperty(color, false);

            plugin.SaveData(player); // 데이터 저장

        }

        return getPart(player, part).get(color).getAsBoolean();

    }
    public void setColor(OfflinePlayer player, String part, String color, boolean value) {
        setColor(null, player, part, color, value);
    }
    public void setColor(CommandSender commander, OfflinePlayer player, String part, String color, boolean value) {

        boolean currentValue = getColor(player, part, color);

        ChangeColorEvent changeColorEvent = new ChangeColorEvent(player, part, color, currentValue, value);
        Bukkit.getPluginManager().callEvent(changeColorEvent);

        if (!changeColorEvent.isCancelled()) {

            OfflinePlayer eventPlayer = changeColorEvent.getPlayer();
            String eventPart = changeColorEvent.getPart();
            String eventColor = changeColorEvent.getColor();
            boolean eventNewValue = changeColorEvent.isNewValue();

            getPart(eventPlayer, eventPart).addProperty(eventColor, eventNewValue); // 데이터 변경
            plugin.SaveData(eventPlayer); // 데이터 저장
            SetColorLog(commander, eventPlayer, eventPart, eventColor, eventNewValue); // 로그 기록

        }
    }
    public void removeColor(OfflinePlayer player, String part, String color) {
        getPart(player, part).add(color, null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }


    public void SetColorLog(CommandSender commander, OfflinePlayer target, String part, String color, boolean value) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": Set " + target.getName() + "'s " + part + " " + color + " to " + value);
    }

}
