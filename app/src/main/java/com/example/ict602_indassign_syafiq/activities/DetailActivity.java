package com.example.ict602_indassign_syafiq.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ict602_indassign_syafiq.R;
import com.example.ict602_indassign_syafiq.actions.TariffEngine;
import com.example.ict602_indassign_syafiq.database.DatabaseHelper;
import com.example.ict602_indassign_syafiq.models.BillModel;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {
    private TextView tvMetaMonth, tvMetaBaseCharges, tvMetaFinalCost;
    private EditText etModifyKwh, etModifyRebate;
    private Button btnExecuteUpdate, btnExecuteDelete;

    private DatabaseHelper localSqlDbHelper;
    private BillModel historicalModelCursor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        localSqlDbHelper = new DatabaseHelper(this);
        linkStructuralXmlWidgets();

        // Extract forwarded serialized model extra data pack
        historicalModelCursor = (BillModel) getIntent().getSerializableExtra("BILL_OBJECT_KEY");

        if (historicalModelCursor != null) {
            prepopulateFormInputs();
        }

        btnExecuteUpdate.setOnClickListener(v -> commitAlteredDataModelUpdate());
        btnExecuteDelete.setOnClickListener(v -> promptDestructivePurgeAlert());
    }

    private void linkStructuralXmlWidgets() {
        tvMetaMonth = findViewById(R.id.tvMetaMonth);
        etModifyKwh = findViewById(R.id.etModifyKwh);
        etModifyRebate = findViewById(R.id.etModifyRebate);
        tvMetaBaseCharges = findViewById(R.id.tvMetaBaseCharges);
        tvMetaFinalCost = findViewById(R.id.tvMetaFinalCost);
        btnExecuteUpdate = findViewById(R.id.btnExecuteUpdate);
        btnExecuteDelete = findViewById(R.id.btnExecuteDelete);
    }

    private void prepopulateFormInputs() {
        tvMetaMonth.setText("Selected Bill Month: " + historicalModelCursor.getMonth());
        etModifyKwh.setText(String.valueOf(historicalModelCursor.getUnits()));
        etModifyRebate.setText(String.valueOf((int) historicalModelCursor.getRebate()));

        tvMetaBaseCharges.setText(String.format(Locale.getDefault(), "New Total Charges: RM %.3f", historicalModelCursor.getTotalCharges()));
        tvMetaFinalCost.setText(String.format(Locale.getDefault(), "New Final Cost After Rebate: RM %.2f", historicalModelCursor.getFinalCost()));
    }

    // CRUD: UPDATE Implementation Routine
    private void commitAlteredDataModelUpdate() {
        String rawKwh = etModifyKwh.getText().toString().trim();
        String rawRebate = etModifyRebate.getText().toString().trim();

        if (rawKwh.isEmpty() || rawRebate.isEmpty()) {
            Toast.makeText(this, "Please fill in all empty fields.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        double convertedKwh = Double.parseDouble(rawKwh);
        double convertedRebate = Double.parseDouble(rawRebate);

        // Good Design Practice: Structural bounds check during live execution adjustments
        if (convertedKwh < 1.0 || convertedKwh > 1000.0) {
            etModifyKwh.setError("Please enter an amount between 1 and 1000 kWh.");
            return;
        }

        if (convertedRebate < 0.0 || convertedRebate > 5.0) {
            etModifyRebate.setError("Rebate percentage must be between 0% and 5%.");
            return;
        }

        // Run mutated parameter properties back through the calculations layer
        double reCalculatedCharges = TariffEngine.evaluateBaseCharges(convertedKwh);
        double reCalculatedFinalCost = TariffEngine.evaluateNetCost(reCalculatedCharges, convertedRebate);

        // Inject modified tracking details into data layer model object
        historicalModelCursor.setUnits(convertedKwh);
        historicalModelCursor.setRebate(convertedRebate);
        historicalModelCursor.setTotalCharges(reCalculatedCharges);
        historicalModelCursor.setFinalCost(reCalculatedFinalCost);

        boolean confirmationStatus = localSqlDbHelper.updateBillingRecord(historicalModelCursor);

        if (confirmationStatus) {
            Toast.makeText(this, "Changes saved successfully!", Toast.LENGTH_SHORT).show();
            finish(); // Exits alteration activity, returns workflow loop down to ledger page
        } else {
            Toast.makeText(this, "Could not save changes. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    // CRUD: DELETE Implementation Routine
    private void promptDestructivePurgeAlert() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Saved Bill")
                .setMessage("Are you sure you want to permanently delete this saved bill history item?")
                .setPositiveButton("Delete", (dialogInterface, uniqueToken) -> {
            boolean deletionStatus = localSqlDbHelper.deleteBillingRecord(historicalModelCursor.getId());

            if (deletionStatus) {
            Toast.makeText(DetailActivity.this, "Bill deleted successfully.", Toast.LENGTH_SHORT).show();
            finish(); // Returns workflow loop down to ledger page
            } else {
            Toast.makeText(DetailActivity.this, "Could not delete bill. Please try again.", Toast.LENGTH_SHORT).show();
            }
        }).setNegativeButton("Cancel", null).show();
    }
}
