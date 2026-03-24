package com.example.testfinal;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    public interface OnTransactionClickListener {
        void onTransactionClick(Transaction transaction);
    }
    private Context context;
    private List<Transaction> transactions;
    private OnTransactionClickListener listener;

    public TransactionAdapter(Context context, List<Transaction> transactions, OnTransactionClickListener listener) {
        this.context      = context;
        this.transactions = transactions;
        this.listener     = listener;
    }

    public void updateData(List<Transaction> newList) {
        this.transactions = newList;
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction t = transactions.get(position);

        holder.tvIcon.setText(getCategoryEmoji(t.getCategory()));
        holder.tvName.setText(t.getCategory());
        holder.tvDate.setText(t.getDate());
        holder.tvNote.setText(t.getNote() != null && !t.getNote().isEmpty()
                ? t.getNote() : t.getCategory());
        if ("Income".equals(t.getType())) {
            holder.tvAmount.setText(String.format("+ $ %.2f", t.getAmount()));
            holder.tvAmount.setTextColor(context.getResources().getColor(R.color.income_color, null));
        } else {
            holder.tvAmount.setText(String.format("- $ %.2f", t.getAmount()));
            holder.tvAmount.setTextColor(context.getResources().getColor(R.color.expense_color, null));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onTransactionClick(t);
        });
    }
    @Override
    public int getItemCount() {
        return transactions == null ? 0 : transactions.size();
    }

    private String getCategoryEmoji(String category) {
        if (category == null) return "💰";
        switch (category) {
            case "Food":    return "🛒";
            case "Transport":     return "🚌";
            case "Housing":    return "🏠";
            case "Bills":  return "⚡";
            case "Health":     return "🏥";
            case "Education":   return "🎓";
            case "Entertainment":   return "🎮";
            case "Salary":    return "💼";
            default:        return "💰";
        }
    }
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvIcon, tvName, tvNote, tvDate, tvAmount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIcon   = itemView.findViewById(R.id.tv_transaction_icon);
            tvName   = itemView.findViewById(R.id.tv_transaction_name);
            tvNote   = itemView.findViewById(R.id.tv_transaction_note);
            tvDate   = itemView.findViewById(R.id.tv_transaction_date);
            tvAmount = itemView.findViewById(R.id.tv_transaction_amount);
        }
    }
}