package com.example.pennytrack.ui.dialogs;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.Window;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.example.pennytrack.R;
import com.example.pennytrack.data.FinanceRepository;
import com.example.pennytrack.databinding.DialogTransactionDetailBinding;
import com.example.pennytrack.models.Transaction;
import com.example.pennytrack.utils.Constants;
import com.example.pennytrack.utils.CurrencyUtils;
import com.example.pennytrack.utils.DateUtils;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public final class TransactionDetailDialog {

    private TransactionDetailDialog() {}

    public static void show(Context ctx, Transaction t) {
        DialogTransactionDetailBinding b = DialogTransactionDetailBinding.inflate(LayoutInflater.from(ctx));
        boolean income = Constants.TYPE_INCOME.equals(t.type);

        b.tvType.setText(income ? "Credit (income)" : "Debit (expense)");
        b.tvAmount.setText(CurrencyUtils.styledSigned(t.amount, income));
        b.tvAmount.setTextColor(ContextCompat.getColor(ctx, income ? R.color.accent_green : R.color.accent_red));
        b.tvCategory.setText(t.categoryName);
        b.tvAccount.setText(t.accountName == null || t.accountName.isEmpty() ? "-" : t.accountName);
        b.tvDate.setText(DateUtils.format(t.date));
        b.tvDescription.setText(t.description == null || t.description.isEmpty() ? "-" : t.description);

        AlertDialog dialog = new MaterialAlertDialogBuilder(ctx).setView(b.getRoot()).create();
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (ctx.getResources().getDisplayMetrics().widthPixels * 0.94f);
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        b.btnEdit.setOnClickListener(v -> {
            dialog.dismiss();
            TransactionFormDialog.show(ctx, t.type, t);
        });
        b.btnDelete.setOnClickListener(v -> new MaterialAlertDialogBuilder(ctx)
                .setTitle("Delete transaction?")
                .setMessage("This cannot be undone. Balances, budgets and reports will be updated.")
                .setPositiveButton("Delete", (d, w) -> {
                    FinanceRepository.get(ctx).deleteTransaction(t);
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show());
        dialog.show();
    }
}
