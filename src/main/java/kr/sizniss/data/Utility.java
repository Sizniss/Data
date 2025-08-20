package kr.sizniss.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import java.util.ArrayList;

public class Utility {

    public ArrayList<String> toArrayList(JsonArray jsonArray) {

        ArrayList<String> list = new ArrayList<String>();

        for (JsonElement element : jsonArray) {
            list.add(element.getAsString());
        }

        return list;

    }
    public JsonArray toJsonArray(ArrayList<String> list) {

        JsonArray jsonArray = new JsonArray();

        for (String string : list) {
            jsonArray.add(string);
        }

        return jsonArray;

    }

}
