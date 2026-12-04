package com.example.pennytrack.utils;

public final class Constants {

    private Constants() {}

    public static final String TYPE_INCOME = "INCOME";
    public static final String TYPE_EXPENSE = "EXPENSE";

    // Notification types
    public static final String N_BUDGET_80 = "BUDGET_80";
    public static final String N_BUDGET_EXCEEDED = "BUDGET_EXCEEDED";
    public static final String N_REMINDER = "REMINDER";
    public static final String N_INSIGHT = "INSIGHT";

    public static final double WARNING_THRESHOLD = 0.80;      // 80 %
    public static final double INSIGHT_INCREASE_RATIO = 0.30; // +30 % vs previous month

    // Intent / Bundle keys
    public static final String EXTRA_TRANSACTION_ID = "transaction_id";
    public static final String EXTRA_TYPE = "type";

    // Default categories created for every new user: {name, icon key}
    // Icon keys are resolved by CategoryIcons; legacy rows may still store emoji.
    public static final String[][] DEFAULT_EXPENSE_CATEGORIES = {
            {"Food", "food"},
            {"Transport", "transport"},
            {"Shopping", "shopping"},
            {"Education", "education"},
            {"Entertainment", "entertainment"},
            {"Utilities", "utilities"}
    };

    public static final String[][] DEFAULT_INCOME_CATEGORIES = {
            {"Salary", "salary"},
            {"Freelancing", "freelance"},
            {"Gift", "gift"},
            {"Investment", "investment"}
    };

    // Icon keys offered in the "Create new category" dialog
    public static final String[] ICON_CHOICES = {
            "groceries", "food", "transport", "shopping", "education", "entertainment",
            "utilities", "home", "health", "travel", "phone", "coffee",
            "salary", "freelance", "gift", "investment", "fitness", "other"
    };
}
