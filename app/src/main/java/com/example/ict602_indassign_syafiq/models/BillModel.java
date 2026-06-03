package com.example.ict602_indassign_syafiq.models;

import java.io.Serializable;

public class BillModel implements Serializable {
    private int id;
    private String month;
    private double units;
    private double rebate;
    private double totalCharges;
    private double finalCost;

    public BillModel(String month, double units, double rebate, double totalCharges, double finalCost) {
        this.month = month;
        this.units = units;
        this.rebate = rebate;
        this.totalCharges = totalCharges;
        this.finalCost = finalCost;
    }

    public BillModel(int id, String month, double units, double rebate, double totalCharges, double finalCost) {
        this.id = id;
        this.month = month;
        this.units = units;
        this.rebate = rebate;
        this.totalCharges = totalCharges;
        this.finalCost = finalCost;
    }

    public int getId() { return id; }
    public String getMonth() { return month; }
    public double getUnits() { return units; }
    public double getRebate() { return rebate; }
    public double getTotalCharges() { return totalCharges; }
    public double getFinalCost() { return finalCost; }
    public void setMonth(String month) { this.month = month; }
    public void setUnits(double units) { this.units = units; }
    public void setRebate(double rebate) { this.rebate = rebate; }
    public void setTotalCharges(double totalCharges) { this.totalCharges = totalCharges; }
    public void setFinalCost(double finalCost) { this.finalCost = finalCost; }
}