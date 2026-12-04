package com.example.pennytrack.utils;

import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;

import com.example.pennytrack.R;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Resolves a stored category icon value to a line-icon drawable.
 *
 * <p>New categories store a stable key such as {@code "food"}. Older rows may
 * still contain an emoji (the previous data model), so both forms are mapped.
 * Unknown values fall back to {@link R.drawable#ic_cat_other}.</p>
 */
public final class CategoryIcons {

    private static final Map<String, Integer> BY_KEY = new HashMap<>();

    static {
        BY_KEY.put("groceries", R.drawable.ic_cat_groceries);
        BY_KEY.put("food", R.drawable.ic_cat_food);
        BY_KEY.put("transport", R.drawable.ic_cat_transport);
        BY_KEY.put("shopping", R.drawable.ic_cat_shopping);
        BY_KEY.put("education", R.drawable.ic_cat_education);
        BY_KEY.put("entertainment", R.drawable.ic_cat_entertainment);
        BY_KEY.put("utilities", R.drawable.ic_cat_utilities);
        BY_KEY.put("home", R.drawable.ic_cat_home);
        BY_KEY.put("health", R.drawable.ic_cat_health);
        BY_KEY.put("travel", R.drawable.ic_cat_travel);
        BY_KEY.put("phone", R.drawable.ic_cat_phone);
        BY_KEY.put("coffee", R.drawable.ic_cat_coffee);
        BY_KEY.put("salary", R.drawable.ic_cat_salary);
        BY_KEY.put("freelance", R.drawable.ic_cat_freelance);
        BY_KEY.put("freelancing", R.drawable.ic_cat_freelance);
        BY_KEY.put("gift", R.drawable.ic_cat_gift);
        BY_KEY.put("investment", R.drawable.ic_cat_investment);
        BY_KEY.put("fitness", R.drawable.ic_cat_fitness);
        BY_KEY.put("other", R.drawable.ic_cat_other);
    }

    private CategoryIcons() {}

    public static int drawableFor(String icon) {
        return drawableFor(icon, null);
    }

    public static int drawableFor(String icon, String name) {
        Integer fromIcon = resolve(icon);
        if (fromIcon != null) return fromIcon;
        Integer fromName = resolve(name);
        if (fromName != null) return fromName;
        return R.drawable.ic_cat_other;
    }

    public static Drawable tinted(Context context, String icon, String name, int color) {
        Drawable d = ContextCompat.getDrawable(context, drawableFor(icon, name));
        if (d == null) return null;
        Drawable wrapped = DrawableCompat.wrap(d.mutate());
        DrawableCompat.setTint(wrapped, color);
        return wrapped;
    }

    private static Integer resolve(String raw) {
        if (raw == null) return null;
        String key = raw.trim().toLowerCase(Locale.ROOT);
        if (key.isEmpty()) return null;

        Integer keyed = BY_KEY.get(key);
        if (keyed != null) return keyed;

        switch (key) {
            case "🍔": return R.drawable.ic_cat_food;
            case "🚗": return R.drawable.ic_cat_transport;
            case "🛍️":
            case "🛍": return R.drawable.ic_cat_shopping;
            case "🎓":
            case "📚": return R.drawable.ic_cat_education;
            case "🎬":
            case "🎮": return R.drawable.ic_cat_entertainment;
            case "⚡": return R.drawable.ic_cat_utilities;
            case "🏠": return R.drawable.ic_cat_home;
            case "💊": return R.drawable.ic_cat_health;
            case "✈️":
            case "✈": return R.drawable.ic_cat_travel;
            case "📱": return R.drawable.ic_cat_phone;
            case "☕": return R.drawable.ic_cat_coffee;
            case "💼": return R.drawable.ic_cat_salary;
            case "💻": return R.drawable.ic_cat_freelance;
            case "🎁": return R.drawable.ic_cat_gift;
            case "📈": return R.drawable.ic_cat_investment;
            case "💰": return R.drawable.ic_cat_other;
            case "🏋️":
            case "🏋": return R.drawable.ic_cat_fitness;
            case "🛒": return R.drawable.ic_cat_groceries;
            default: return null;
        }
    }
}
