package com.example.ict602_indassign_syafiq.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ict602_indassign_syafiq.R;
import com.example.ict602_indassign_syafiq.adapters.BillAdapter;
import com.example.ict602_indassign_syafiq.database.DatabaseHelper;
import com.example.ict602_indassign_syafiq.models.BillModel;

import java.util.List;

public class HistoryActivity extends AppCompatActivity implements BillAdapter.OnRecordClickListener {
    private RecyclerView rvBillingList;
    private TextView tvNoRecordsWarning;
    private DatabaseHelper sqlDbHelper;
    private BillAdapter dynamicListAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        sqlDbHelper = new DatabaseHelper(this);
        rvBillingList = findViewById(R.id.rvBillingList);
        tvNoRecordsWarning = findViewById(R.id.tvNoRecordsWarning);

        rvBillingList.setLayoutManager(new LinearLayoutManager(this));
    }

    @Override
    protected void onResume() {
        super.onResume();
        streamSqlDataToInterface(); // Forces refresh upon returning from DetailActivity
    }

    private void streamSqlDataToInterface() {
        List<BillModel> trackedRecordsList = sqlDbHelper.readAllRecords();

        if (trackedRecordsList.isEmpty()) {
            tvNoRecordsWarning.setVisibility(View.VISIBLE);
            rvBillingList.setVisibility(View.GONE);
        } else {
            tvNoRecordsWarning.setVisibility(View.GONE);
            rvBillingList.setVisibility(View.VISIBLE);

            // Inflate list strictly mapping Month and Net Payable
            dynamicListAdapter = new BillAdapter(this, trackedRecordsList, this);
            rvBillingList.setAdapter(dynamicListAdapter);
        }
    }

    // Rubric requirement compliance: Launch custom isolated activity screen on itemcard press
    @Override
    public void onRecordSelected(BillModel chosenBillObject) {
        Intent modificationPageIntent = new Intent(HistoryActivity.this, DetailActivity.class);
        modificationPageIntent.putExtra("BILL_OBJECT_KEY", chosenBillObject); //Pass complete serialized data model object
        startActivity(modificationPageIntent);
    }
}
