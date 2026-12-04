package com.example.pennytrack.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.pennytrack.R;
import com.example.pennytrack.models.Category;
import com.example.pennytrack.utils.CategoryIcons;
import com.example.pennytrack.utils.Constants;
import com.example.pennytrack.utils.CurrencyUtils;

import java.util.List;

/** Spinner adapter for the transaction form's inline category field. */
public class CategorySpinnerAdapter extends BaseAdapter {

    public static final int CREATE_POS = 0;
    public static final int SELECT_POS = 1;

    private final Context ctx;
    private final List<Category> categories;
    private final boolean expense;
    private final LayoutInflater inflater;
    private int selectedPos;

    public CategorySpinnerAdapter(Context ctx, List<Category> categories, boolean expense, int selectedPos) {
        this.ctx = ctx;
        this.categories = categories;
        this.expense = expense;
        this.inflater = LayoutInflater.from(ctx);
        this.selectedPos = selectedPos;
    }

    public static int categoryPosition(int index) {
        return SELECT_POS + 1 + index;
    }

    public void setSelectedPosition(int position) {
        selectedPos = position;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return categories.size() + 2;
    }

    @Override
    public Category getItem(int position) {
        if (position < SELECT_POS + 1 || position >= getCount()) return null;
        return categories.get(position - SELECT_POS - 1);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = convertView;
        if (v == null) {
            v = inflater.inflate(R.layout.item_category_selected, parent, false);
        }
        ImageView icon = v.findViewById(R.id.ivIcon);
        TextView name = v.findViewById(R.id.tvName);

        if (position == CREATE_POS) {
            icon.setImageResource(R.drawable.ic_add);
            icon.setColorFilter(ContextCompat.getColor(ctx, R.color.accent_green));
            name.setText("Create new category");
            return v;
        }

        Category cat = getItem(position);
        if (cat == null) {
            icon.setImageResource(R.drawable.ic_cat_other);
            icon.setColorFilter(ContextCompat.getColor(ctx, R.color.text_primary));
            name.setText("Select category");
        } else {
            icon.setImageResource(CategoryIcons.drawableFor(cat.icon, cat.name));
            icon.setColorFilter(ContextCompat.getColor(ctx, R.color.text_primary));
            name.setText(cat.name);
        }
        return v;
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        if (position == CREATE_POS) {
            return inflater.inflate(R.layout.item_category_create, parent, false);
        }

        View v = convertView;
        if (v == null || v.findViewById(R.id.tvSub) == null) {
            v = inflater.inflate(R.layout.item_category_dropdown, parent, false);
        }
        ImageView icon = v.findViewById(R.id.ivIcon);
        TextView name = v.findViewById(R.id.tvName);
        TextView sub = v.findViewById(R.id.tvSub);
        ImageView check = v.findViewById(R.id.ivCheck);

        Category cat = getItem(position);
        if (cat == null) {
            icon.setImageResource(R.drawable.ic_cat_other);
            name.setText("Select category");
            sub.setText("Choose an existing category");
        } else {
            icon.setImageResource(CategoryIcons.drawableFor(cat.icon, cat.name));
            name.setText(cat.name);
            sub.setText(subtitle(cat));
        }
        check.setVisibility(position == selectedPos ? View.VISIBLE : View.GONE);
        return v;
    }

    private String subtitle(Category cat) {
        if (cat.budget > 0) {
            return "Budget " + CurrencyUtils.format(cat.budget);
        }
        if (cat.type != null && Constants.TYPE_INCOME.equals(cat.type)) return "Income category";
        return expense ? "Expense category" : "Income category";
    }
}
