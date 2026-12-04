package com.example.pennytrack.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pennytrack.R;
import com.example.pennytrack.models.Transaction;
import com.example.pennytrack.utils.CategoryIcons;
import com.example.pennytrack.utils.Constants;
import com.example.pennytrack.utils.CurrencyUtils;
import com.example.pennytrack.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnClick {
        void onClick(Transaction t);
    }

    private static class Header {
        String label;
        double total;
        boolean income;
    }

    private static final int T_HEADER = 0, T_ROW = 1;

    private boolean showHeaders;
    private final OnClick listener;
    private final List<Object> items = new ArrayList<>();

    public TransactionAdapter(boolean showHeaders, OnClick listener) {
        this.showHeaders = showHeaders;
        this.listener = listener;
    }

    public void setShowHeaders(boolean show) {
        this.showHeaders = show;
    }

    public void submit(List<Transaction> list) {
        items.clear();
        long lastDay = -1;
        Header current = null;
        for (Transaction t : list) {
            if (showHeaders) {
                long day = DateUtils.startOfDay(t.date);
                if (day != lastDay) {
                    current = new Header();
                    current.label = DateUtils.dayHeader(t.date);
                    current.income = Constants.TYPE_INCOME.equals(t.type);
                    items.add(current);
                    lastDay = day;
                }
                current.total += t.amount;
            }
            items.add(t);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return items.get(position) instanceof Header ? T_HEADER : T_ROW;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inf = LayoutInflater.from(parent.getContext());
        if (viewType == T_HEADER) {
            return new HeaderHolder(inf.inflate(R.layout.item_date_header, parent, false));
        }
        return new RowHolder(inf.inflate(R.layout.item_transaction, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object o = items.get(position);
        if (holder instanceof HeaderHolder) {
            Header h = (Header) o;
            HeaderHolder hh = (HeaderHolder) holder;
            hh.label.setText(h.label);
            hh.total.setText(CurrencyUtils.styledSigned(h.total, h.income));
        } else {
            Transaction t = (Transaction) o;
            RowHolder r = (RowHolder) holder;
            boolean income = Constants.TYPE_INCOME.equals(t.type);
            boolean hasDescription = t.description != null && !t.description.trim().isEmpty();
            String title = hasDescription ? t.description : t.categoryName;

            boolean first = position == 0 || items.get(position - 1) instanceof Header;
            boolean last = position == items.size() - 1 || items.get(position + 1) instanceof Header;
            r.itemView.setBackgroundResource(first && last ? R.drawable.bg_tx_single
                    : first ? R.drawable.bg_tx_top
                    : last ? R.drawable.bg_tx_bottom
                    : R.drawable.bg_tx_middle);
            r.divider.setVisibility(last ? View.GONE : View.VISIBLE);

            String sub;
            if (showHeaders) {
                if (hasDescription) {
                    sub = t.categoryName;
                    if (t.accountName != null && !t.accountName.trim().isEmpty()) {
                        sub += " • " + t.accountName;
                    }
                } else {
                    sub = t.accountName != null && !t.accountName.trim().isEmpty()
                            ? t.accountName : t.categoryName;
                }
            } else {
                sub = t.categoryName + " • " + DateUtils.format(t.date);
            }

            r.icon.setImageResource(CategoryIcons.drawableFor(t.categoryIcon, t.categoryName));
            r.icon.setColorFilter(ContextCompat.getColor(r.itemView.getContext(), R.color.text_primary));
            r.title.setText(title);
            r.sub.setText(sub);
            r.amount.setText(CurrencyUtils.styledSigned(t.amount, income));
            r.amount.setTextColor(ContextCompat.getColor(r.itemView.getContext(),
                    income ? R.color.accent_green : R.color.accent_red));
            r.itemView.setOnClickListener(v -> listener.onClick(t));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HeaderHolder extends RecyclerView.ViewHolder {
        final TextView label, total;
        HeaderHolder(View v) {
            super(v);
            label = v.findViewById(R.id.tvLabel);
            total = v.findViewById(R.id.tvTotal);
        }
    }

    static class RowHolder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView title, sub, amount;
        final View divider;
        RowHolder(View v) {
            super(v);
            icon = v.findViewById(R.id.ivIcon);
            title = v.findViewById(R.id.tvTitle);
            sub = v.findViewById(R.id.tvSub);
            amount = v.findViewById(R.id.tvAmount);
            divider = v.findViewById(R.id.divider);
        }
    }
}
