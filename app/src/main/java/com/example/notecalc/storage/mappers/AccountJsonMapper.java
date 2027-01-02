package com.example.notecalc.storage.mappers;
import com.example.notecalc.accounts.models.*;
import com.example.notecalc.records.models.Record;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AccountJsonMapper {

    public static JSONObject toJSONObject(Account account) throws JSONException {
        JSONObject obj = new JSONObject();
        obj.put("uid", account.getUid());
        obj.put("title", account.getTitle());
        obj.put("lastModified", account.getLastModified());
        obj.put("pinned", account.isPinned());
        obj.put("isArchived", account.isArchived());
        obj.put("isDeleted", account.isDeleted());

        JSONArray recordsArray = new JSONArray();
        for (Record record : account.getRecords()) {
            recordsArray.put(RecordJsonMapper.toJSONObject(record));
        }
        obj.put("records", recordsArray);

        obj.put("hasBudget", account.hasBudget());
        JSONArray budgetArray = new JSONArray();
        for (Record record : account.getBudgetRecords()) {
            budgetArray.put(RecordJsonMapper.toJSONObject(record));
        }
        obj.put("budgetRecords", budgetArray);

        if (!account.getCategoryBudgets().isEmpty()) {
            JSONObject catBudgetsObj = new JSONObject();
            for (Map.Entry<String, Double> entry : account.getCategoryBudgets().entrySet()) {
                catBudgetsObj.put(entry.getKey(), entry.getValue());
            }
            obj.put("categoryBudgets", catBudgetsObj);
        }

        return obj;
    }

    public static Account fromJSONObject(JSONObject obj) throws JSONException {
        String title = obj.getString("title");
        long lastModified = obj.optLong("lastModified", System.currentTimeMillis());
        boolean pinned = obj.optBoolean("pinned", false);
        boolean isArchived = obj.optBoolean("isArchived", false);
        boolean isDeleted = obj.optBoolean("isDeleted", false);

        List<Record> records = new ArrayList<>();
        JSONArray recordsArray = obj.getJSONArray("records");
        for (int i = 0; i < recordsArray.length(); i++) {
            records.add(RecordJsonMapper.fromJSONObject(recordsArray.getJSONObject(i)));
        }

        boolean hasBudget = obj.optBoolean("hasBudget", false);
        List<Record> budgetRecords = new ArrayList<>();
        if (obj.has("budgetRecords")) {
            JSONArray budgetArray = obj.getJSONArray("budgetRecords");
            for (int i = 0; i < budgetArray.length(); i++) {
                budgetRecords.add(RecordJsonMapper.fromJSONObject(budgetArray.getJSONObject(i)));
            }
        }
        Account acc = new Account(title, records, lastModified, pinned, hasBudget, budgetRecords);
        if (obj.has("categoryBudgets")) {
            JSONObject catBudgetsObj = obj.optJSONObject("categoryBudgets");
            if (catBudgetsObj != null) {
                Map<String, Double> catBudgets = new LinkedHashMap<>();
                Iterator<String> keys = catBudgetsObj.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    catBudgets.put(key, catBudgetsObj.optDouble(key, 0.0));
                }
                acc.setCategoryBudgets(catBudgets);
            }
        }
        acc.setUid(obj.optString("uid", title));
        acc.setArchived(isArchived);
        acc.setDeleted(isDeleted);
        acc.setLastModified(lastModified);
        return acc;
    }
}