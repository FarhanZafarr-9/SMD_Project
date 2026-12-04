package com.example.pennytrack.ui.dialogs;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.example.pennytrack.R;
import com.example.pennytrack.data.FinanceRepository;
import com.example.pennytrack.databinding.DialogCategoryBinding;
import com.example.pennytrack.models.Category;
import com.example.pennytrack.utils.CategoryIcons;
import com.example.pennytrack.utils.Constants;
import com.example.pennytrack.utils.UiUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public final class CategoryDialog {

    /** created == null when the user cancelled. */
    public interface Callback {
        void onResult(Category created);
    }

    private CategoryDialog() {}

    public static void show(Context ctx, String type, Callback cb) {
        FinanceRepository repo = FinanceRepository.get(ctx);
        DialogCategoryBinding b = DialogCategoryBinding.inflate(LayoutInflater.from(ctx));
        boolean expense = Constants.TYPE_EXPENSE.equals(type);
        b.tvBudgetLabel.setText(expense ? "Monthly budget (optional)" : "Monthly target (optional)");

        final String[] selectedIcon = {Constants.ICON_CHOICES[0]};
        final List<ImageView> cells = new ArrayList<>();
        float d = ctx.getResources().getDisplayMetrics().density;
        int size = (int) (44 * d), margin = (int) (4 * d), pad = (int) (10 * d);

        for (String icon : Constants.ICON_CHOICES) {
            ImageView iv = new ImageView(ctx);
            iv.setImageResource(CategoryIcons.drawableFor(icon));
            iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            iv.setPadding(pad, pad, pad, pad);
            iv.setContentDescription(icon);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
            lp.width = size;
            lp.height = size;
            lp.setMargins(margin, margin, margin, margin);
            iv.setLayoutParams(lp);
            iv.setOnClickListener(v -> {
                selectedIcon[0] = icon;
                highlight(ctx, cells, iv);
            });
            cells.add(iv);
            b.glIcons.addView(iv);
        }
        highlight(ctx, cells, cells.get(0));

        final boolean[] created = {false};
        AlertDialog dialog = new MaterialAlertDialogBuilder(ctx).setView(b.getRoot()).create();
        dialog.setOnDismissListener(x -> {
            if (!created[0]) cb.onResult(null);
        });
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (ctx.getResources().getDisplayMetrics().widthPixels * 0.94f);
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        b.btnCancel.setOnClickListener(v -> dialog.dismiss());
        b.btnCreate.setOnClickListener(v -> {
            String name = b.etName.getText().toString().trim();
            if (name.isEmpty()) {
                error(b, "Category name cannot be empty");
                return;
            }
            double budget = 0;
            String bs = b.etBudget.getText().toString().trim();
            if (!bs.isEmpty()) {
                budget = UiUtils.parseAmount(bs);
                if (budget < 0) {
                    error(b, "Enter a valid budget amount");
                    return;
                }
            }
            Category c = repo.createCategory(name, selectedIcon[0], type, budget);
            if (c == null) {
                error(b, "A category named \"" + name + "\" already exists");
                return;
            }
            created[0] = true;
            Toast.makeText(ctx, "Category created", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
            cb.onResult(c);
        });
        dialog.show();
    }

    private static void highlight(Context ctx, List<ImageView> cells, ImageView selected) {
        for (ImageView v : cells) {
            boolean active = v == selected;
            v.setBackgroundResource(active ? R.drawable.bg_icon_selected : R.drawable.bg_icon_tile);
            v.setColorFilter(ContextCompat.getColor(ctx,
                    active ? R.color.on_accent : R.color.text_primary));
        }
    }

    private static void error(DialogCategoryBinding b, String msg) {
        b.tvError.setText(msg);
        b.tvError.setVisibility(View.VISIBLE);
    }
}
