package com.example.notecalc.accounts.models;
import com.example.notecalc.records.models.Record;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Account {
    private String uid = java.util.UUID.randomUUID().toString();
    private String title;
    private List<Record> records;
    private long lastModified;
    private boolean pinned;
    private boolean hasBudget;
    private List<Record> budgetRecords;
    private boolean isArchived;
    private boolean isDeleted;
    private Map<String, Double> categoryBudgets = new LinkedHashMap<>();

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public Account(String title) {
        this.title = title;
        this.records = new ArrayList<>();
        this.budgetRecords = new ArrayList<>();
        this.lastModified = System.currentTimeMillis();
        this.pinned = false;
        this.hasBudget = false;
        this.isArchived = false;
        this.isDeleted = false;
    }

    public Account(String title, List<Record> records, long lastModified) {
        this.title = title;
        this.records = records;
        this.budgetRecords = new ArrayList<>();
        this.lastModified = lastModified;
        this.pinned = false;
        this.hasBudget = false;
        this.isArchived = false;
    }

    public Account(String title, List<Record> records, long lastModified, boolean pinned) {
        this.title = title;
        this.records = records;
        this.budgetRecords = new ArrayList<>();
        this.lastModified = lastModified;
        this.pinned = pinned;
        this.hasBudget = false;
        this.isArchived = false;
    }

    public Account(String title, List<Record> records, long lastModified, boolean pinned, boolean hasBudget, List<Record> budgetRecords) {
        this.title = title;
        this.records = records;
        this.lastModified = lastModified;
        this.pinned = pinned;
        this.hasBudget = hasBudget;
        this.budgetRecords = budgetRecords != null ? budgetRecords : new ArrayList<>();
        this.isArchived = false;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.lastModified = System.currentTimeMillis();
    }

    public List<Record> getRecords() {
        return records;
    }

    public void setRecords(List<Record> records) {
        this.records = records;
        this.lastModified = System.currentTimeMillis();
    }

    public long getLastModified() {
        return lastModified;
    }

    public void setLastModified(long lastModified) {
        this.lastModified = lastModified;
    }

    public void updateLastModified() {
        this.lastModified = System.currentTimeMillis();
    }

    public boolean isPinned() {
        return pinned;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }

    public boolean isArchived() {
        return isArchived;
    }

    public void setArchived(boolean archived) {
        this.isArchived = archived;
        this.lastModified = System.currentTimeMillis();
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        this.isDeleted = deleted;
        this.lastModified = System.currentTimeMillis();
    }

    public double calculateTotal() {
        double total = 0;
        for (Record record : records) {
            total += record.getAmount();
        }
        return total;
    }

    public boolean hasBudget() {
        return hasBudget;
    }

    public void setHasBudget(boolean hasBudget) {
        this.hasBudget = hasBudget;
        this.lastModified = System.currentTimeMillis();
    }

    public List<Record> getBudgetRecords() {
        return budgetRecords;
    }

    public void setBudgetRecords(List<Record> budgetRecords) {
        this.budgetRecords = budgetRecords;
        this.lastModified = System.currentTimeMillis();
    }

    public double calculateTotalBudget() {
        double total = 0;
        for (Record record : budgetRecords) {
            total += record.getAmount();
        }
        return total;
    }

    public Map<String, Double> getCategoryBudgets() {
        if (categoryBudgets == null) {
            categoryBudgets = new LinkedHashMap<>();
        }
        return categoryBudgets;
    }

    public void setCategoryBudgets(Map<String, Double> categoryBudgets) {
        this.categoryBudgets = categoryBudgets != null ? categoryBudgets : new LinkedHashMap<>();
    }

    public void setCategoryBudget(String category, double amount) {
        if (category == null || category.trim().isEmpty()) return;
        getCategoryBudgets().put(category.trim(), amount);
        this.lastModified = System.currentTimeMillis();
    }

    public void removeCategoryBudget(String category) {
        if (category == null || category.trim().isEmpty() || categoryBudgets == null) return;
        if (categoryBudgets.remove(category.trim()) != null) {
            this.lastModified = System.currentTimeMillis();
        }
    }

    /**
     * Returns the sum of unspent reserved amounts (budget - alreadySpent, clamped to >= 0)
     * across all configured category budgets.
     */
    public double calculateReservedCategoryBudgets() {
        if (categoryBudgets == null || categoryBudgets.isEmpty()) return 0.0;
        double reserved = 0.0;
        for (Map.Entry<String, Double> entry : categoryBudgets.entrySet()) {
            String cat = entry.getKey();
            double budget = entry.getValue() != null ? entry.getValue() : 0.0;
            double spent = 0.0;
            if (records != null) {
                for (Record r : records) {
                    if (r.getCategory() != null && r.getCategory().trim().equalsIgnoreCase(cat)) {
                        spent += Math.abs(r.getAmount());
                    }
                }
            }
            reserved += Math.max(0.0, budget - spent);
        }
        return reserved;
    }
}