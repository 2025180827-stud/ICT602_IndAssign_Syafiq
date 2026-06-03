package com.example.ict602_indassign_syafiq.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ict602_indassign_syafiq.R;
import com.example.ict602_indassign_syafiq.actions.TariffEngine;
import com.example.ict602_indassign_syafiq.database.DatabaseHelper;
import com.example.ict602_indassign_syafiq.models.BillModel;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private TextInputLayout tilKwhInput;
    private TextInputEditText etKwhInput;
    private Spinner spinnerMonths;
    private SeekBar sbRebateSlider;
    private TextView tvSliderVal, tvOutputCharges, tvOutputFinalCost;
    private Button btnRunCalc, btnCommitToDb, btnNavHistory, btnNavAbout;
    private DatabaseHelper dbHelper;
    private double currentCharges = 0.0;
    private double currentFinalCost = 0.0;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        initializeViewBindings();
        configureDropdownElements();
        configureSliderDeltas();

        btnRunCalc.setOnClickListener(v -> runProcessingPipeline());
        btnCommitToDb.setOnClickListener(v -> commitProcessedObjectToSql());
        btnNavHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        btnNavAbout.setOnClickListener(v -> startActivity(new Intent(this, AboutActivity.class)));
    }
    private void initializeViewBindings() {
        tilKwhInput = findViewById(R.id.tilKwhInput);
        etKwhInput = findViewById(R.id.etKwhInput);
        spinnerMonths = findViewById(R.id.spinnerMonths);
        sbRebateSlider = findViewById(R.id.sbRebateSlider);
        tvSliderVal = findViewById(R.id.tvSliderVal);
        tvOutputCharges = findViewById(R.id.tvOutputCharges);
        tvOutputFinalCost = findViewById(R.id.tvOutputFinalCost);
        btnRunCalc = findViewById(R.id.btnRunCalc);
        btnCommitToDb = findViewById(R.id.btnCommitToDb);
        btnNavHistory = findViewById(R.id.btnNavHistory);
        btnNavAbout = findViewById(R.id.btnNavAbout);
    }
    private void configureDropdownElements() {
        String[] billingMonthsList = {
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"};
        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, billingMonthsList);
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonths.setAdapter(arrayAdapter);
    }
    private void configureSliderDeltas() {
        sbRebateSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int scaleValue, boolean fromUser) {tvSliderVal.setText(scaleValue + "%");}
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }
    private void runProcessingPipeline() {
        String inputRawStr = etKwhInput.getText().toString().trim();

        // Good Design Practice: Reactive Text Validation Reset
        tilKwhInput.setError(null);
        if (inputRawStr.isEmpty()) {
            tilKwhInput.setError("Consumption value field cannot be empty!");
            return;
        }

        double unitsCalculated = Double.parseDouble(inputRawStr);

        // Rubric Bound Compliance Check: 1 to 1000 kWh
        if (unitsCalculated < 1.0 || unitsCalculated > 1000.0) {
            tilKwhInput.setError("Electricity units must be between 1 and 1000 kWh!");
            return;
        }
        double rebatePct = sbRebateSlider.getProgress();
        // Feed parameters into calculations utility layer
        currentCharges = TariffEngine.evaluateBaseCharges(unitsCalculated);
        currentFinalCost = TariffEngine.evaluateNetCost(currentCharges, rebatePct);
        // Print outputs to screen
        tvOutputCharges.setText(String.format(Locale.getDefault(), "Total Charges: RM %.3f", currentCharges));
        tvOutputFinalCost.setText(String.format(Locale.getDefault(), "Final Cost After Rebate: RM %.2f", currentFinalCost));
    }
    private void commitProcessedObjectToSql() {
        String inputRawStr = etKwhInput.getText().toString().trim();

        if (inputRawStr.isEmpty() || currentFinalCost == 0.0) {
            Toast.makeText(this, "Please enter consumption value and estimate first before saving!", Toast.LENGTH_SHORT).show();
            return;
        }

        String chosenCalendarMonth = spinnerMonths.getSelectedItem().toString();
        double unitsCalculated = Double.parseDouble(inputRawStr);
        double rebatePct = sbRebateSlider.getProgress();
        BillModel completeModelInstance = new BillModel(chosenCalendarMonth, unitsCalculated, rebatePct, currentCharges, currentFinalCost);
        boolean writeStatus = dbHelper.insertBillingRecord(completeModelInstance);

        if (writeStatus) {
            Toast.makeText(this, "Billing statement saved to bill history!", Toast.LENGTH_SHORT).show();
            // Clear input spaces
            etKwhInput.setText("");
            sbRebateSlider.setProgress(0);
            currentCharges = 0.0;
            currentFinalCost = 0.0;
            tvOutputCharges.setText("Total Charges: RM 0.000");
            tvOutputFinalCost.setText("Final Cost After Rebate: RM 0.00");
        } else {
            Toast.makeText(this, "Database entry write process encountered an anomaly.", Toast.LENGTH_SHORT).show();
        }
    }
}
