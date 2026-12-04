package com.example.pennytrack.ui.adapters;

import android.graphics.Typeface;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pennytrack.R;
import com.example.pennytrack.models.AppNotification;
import com.example.pennytrack.utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.Holder> {

    public interface Listener {
        void onToggleRead(AppNotification n);
        void onDelete(AppNotification n);
    }

    private final List<AppNotification> items = new ArrayList<>();
    private final Listener listener;

    public NotificationAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<AppNotification> list) {
        items.clear();
        items.addAll(list);
        notifyDataSetChanged();
    }

    private static int iconForType(String type) {
        if (Constants.N_BUDGET_EXCEEDED.equals(type)) return R.drawable.ic_expenses;
        if (Constants.N_BUDGET_80.equals(type)) return R.drawable.ic_budgets;
        if (Constants.N_REMINDER.equals(type)) return R.drawable.ic_calendar;
        return R.drawable.ic_reports;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notification, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        AppNotification n = items.get(position);
        h.ivIcon.setImageResource(iconForType(n.type));
        h.title.setText(n.title);
        h.title.setTypeface(null, n.read ? Typeface.NORMAL : Typeface.BOLD);
        h.message.setText(n.message);
        h.time.setText(DateUtils.getRelativeTimeSpanString(
                n.createdAt, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS));
        h.unread.setVisibility(n.read ? View.GONE : View.VISIBLE);
        h.btnRead.setVisibility(n.read ? View.GONE : View.VISIBLE);
        h.btnDelete.setVisibility(n.read ? View.VISIBLE : View.GONE);
        h.btnDelete.setAlpha(0.6f);
        h.btnRead.setOnClickListener(v -> listener.onToggleRead(n));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(n));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ImageView ivIcon;
        final TextView title, message, time;
        final View unread;
        final ImageButton btnRead, btnDelete;

        Holder(View v) {
            super(v);
            ivIcon = v.findViewById(R.id.ivIcon);
            title = v.findViewById(R.id.tvTitle);
            message = v.findViewById(R.id.tvMessage);
            time = v.findViewById(R.id.tvTime);
            unread = v.findViewById(R.id.viewUnread);
            btnRead = v.findViewById(R.id.btnRead);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}
