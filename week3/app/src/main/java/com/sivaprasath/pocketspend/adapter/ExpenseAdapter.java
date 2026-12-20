package com.sivaprasath.pocketspend.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.sivaprasath.pocketspend.R;
import com.sivaprasath.pocketspend.model.Expense;
import com.sivaprasath.pocketspend.util.FormatUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter displaying saved Expense rows newest-first.
 */
public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    public interface OnDeleteClickListener {
        void onDeleteClick(Expense expense);
    }

    private final List<Expense> items = new ArrayList<>();
    private final boolean showDelete;
    private final OnDeleteClickListener deleteListener;

    public ExpenseAdapter(boolean showDelete, OnDeleteClickListener deleteListener) {
        this.showDelete = showDelete;
        this.deleteListener = deleteListener;
    }

    public void submitList(List<Expense> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense item = items.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvCategoryBadge.setText(FormatUtils.getCategoryBadgeLetter(item.getCategory()));
        holder.tvCategoryBadge.setTextColor(FormatUtils.getCategoryFgColor(ctx, item.getCategory()));
        ViewCompat.setBackgroundTintList(
                holder.tvCategoryBadge,
                ColorStateList.valueOf(FormatUtils.getCategoryBgColor(ctx, item.getCategory()))
        );

        holder.tvTitle.setText(item.getDisplayTitle());
        String subtitle = item.getCategory() + " • " + FormatUtils.formatDisplayDate(item.getDate());
        holder.tvSubtitle.setText(subtitle);
        holder.tvAmount.setText(FormatUtils.formatCurrencyCompact(item.getAmount()));

        if (showDelete && deleteListener != null) {
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(v -> deleteListener.onDeleteClick(item));
        } else {
            holder.btnDelete.setVisibility(View.GONE);
            holder.btnDelete.setOnClickListener(null);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCategoryBadge;
        final TextView tvTitle;
        final TextView tvSubtitle;
        final TextView tvAmount;
        final ImageButton btnDelete;

        ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryBadge = itemView.findViewById(R.id.tvCategoryBadge);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
