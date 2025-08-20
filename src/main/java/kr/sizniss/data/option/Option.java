package kr.sizniss.data.option;

import com.google.gson.JsonObject;
import org.bukkit.OfflinePlayer;

import static kr.sizniss.data.Data.*;

public class Option {

    public JsonObject getOption(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (plugin.getPlayer(player).get("Option") == null) {
            plugin.getPlayer(player).add("Option", new JsonObject()); // 데이터 생성
            plugin.SaveData(player); // 데이터 저장
        }

        return plugin.getPlayer(player).get("Option").getAsJsonObject();

    }
    public void setOption(OfflinePlayer player, JsonObject jsonObject) {
        plugin.getPlayer(player).add("Option", jsonObject); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void removeOption(OfflinePlayer player) {
        plugin.getPlayer(player).add("Option", null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }

    public JsonObject getCodi(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (getOption(player).get("Codi") == null) {

            // 데이터 생성
            JsonObject jsonObject = new JsonObject();
            for (String part : codi.getParts()) {
                jsonObject.addProperty(part, "White");
            }
            getOption(player).add("Codi", jsonObject);

            plugin.SaveData(player); // 데이터 저장

        }

        return getOption(player).get("Codi").getAsJsonObject();

    }
    public void setCodi(OfflinePlayer player, JsonObject jsonObject) {
        getOption(player).add("Codi", jsonObject); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void removeCodi(OfflinePlayer player) {
        getOption(player).add("Codi", null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }

    public String getCodi(OfflinePlayer player, String part) {

        // 존재하지 않는 부분일 경우
        if (!codi.getParts().contains(part)) {
            return null;
        }

        // 데이터가 없을 경우
        if (getCodi(player).get(part) == null) {
            getCodi(player).addProperty(part, "White");
            plugin.SaveData(player); // 데이터 저장
        }

        return getCodi(player).get(part).getAsString();

    }
    public void setCodi(OfflinePlayer player, String part, String color) {
        getCodi(player).addProperty(part, color); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void removeCodi(OfflinePlayer player, String part) {
        getCodi(player).add(part, null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }

}
