package com.example.ict602_indassign_syafiq.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ict602_indassign_syafiq.R;
import com.example.ict602_indassign_syafiq.models.BillModel;
import java.util.List;
import java.util.Locale;

public class BillAdapter extends RecyclerView.Adapter<BillAdapter.BillViewHolder> {
    private final Context context;
    private final List<BillModel> dataList;
    private final OnRecordClickListener clickListener;

    public interface OnRecordClickListener {
        void onRecordSelected(BillModel bill);
    }

    public BillAdapter(Context context, List<BillModel> dataList, OnRecordClickListener clickListener) {
        this.context = context;
        this.dataList = dataList;
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public BillViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_bill, parent, false);
        return new BillViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BillViewHolder holder, int position) {
        BillModel record = dataList.get(position);

        // Suppress additional variables, show ONLY month and final cost properties
        holder.tvRowMonth.setText(record.getMonth());
        holder.tvRowFinalCost.setText(String.format(Locale.getDefault(), "RM %.2f", record.getFinalCost()));
        holder.itemView.setOnClickListener(v -> clickListener.onRecordSelected(record));
    }

    @Override
    public int getItemCount() { return dataList.size(); }
    public static class BillViewHolder extends RecyclerView.ViewHolder {
        TextView tvRowMonth, tvRowFinalCost;
        public BillViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRowMonth = itemView.findViewById(R.id.tvRowMonth);
            tvRowFinalCost = itemView.findViewById(R.id.tvRowFinalCost);
        }
    }
}
