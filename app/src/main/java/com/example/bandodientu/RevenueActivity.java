package com.example.bandodientu;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import com.example.bandodientu.database.AppDatabase;
import com.example.bandodientu.model.Order;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;

import java.util.ArrayList;
import java.util.List;

public class RevenueActivity extends BaseActivity {

    private TextView txtTotalRevenue;
    private TextView txtPendingCount, txtPickupCount, txtShippingCount, txtDeliveredCount, txtCanceledCount, txtTotalCount;
    private PieChart pieChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_revenue);

        txtTotalRevenue  = findViewById(R.id.txtTotalRevenue);
        txtPendingCount  = findViewById(R.id.txtCountPending);
        txtPickupCount   = findViewById(R.id.txtCountPickup);
        txtShippingCount = findViewById(R.id.txtCountShipping);
        txtDeliveredCount= findViewById(R.id.txtCountDelivered);
        txtCanceledCount = findViewById(R.id.txtCountCanceled);
        txtTotalCount    = findViewById(R.id.txtCountTotal);
        pieChart         = findViewById(R.id.pieChart);

        setupPieChart();
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        loadStats();
    }

    private void setupPieChart() {
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setExtraOffsets(5, 10, 5, 5);
        pieChart.setDragDecelerationFrictionCoef(0.95f);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setHoleRadius(45f);
        pieChart.setTransparentCircleRadius(50f);
        pieChart.setDrawCenterText(true);
        pieChart.setCenterText(getString(R.string.admin_order_stats));
        pieChart.setCenterTextSize(13f);
        pieChart.setCenterTextColor(Color.parseColor("#333333"));
        pieChart.setRotationAngle(0);
        pieChart.setRotationEnabled(true);
        pieChart.setHighlightPerTapEnabled(true);
        pieChart.getLegend().setEnabled(true);
        pieChart.getLegend().setTextSize(11f);
        pieChart.getLegend().setTextColor(Color.parseColor("#333333"));
        pieChart.setEntryLabelColor(Color.WHITE);
        pieChart.setEntryLabelTextSize(10f);
    }

    private void loadStats() {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(this);

            List<Order> deliveredOrders = db.shopDao().getAdminOrdersByStatus(4);
            double revenue = 0;
            for (Order o : deliveredOrders) revenue += o.total_amount;

            int pending   = db.shopDao().getAdminOrderCountByStatus(1);
            int pickup    = db.shopDao().getAdminOrderCountByStatus(2);
            int shipping  = db.shopDao().getAdminOrderCountByStatus(3);
            int delivered = db.shopDao().getAdminOrderCountByStatus(4);
            int canceled  = db.shopDao().getAdminOrderCountByStatus(-1);
            int total     = db.shopDao().getAdminTotalPaidOrders();

            final double finalRevenue = revenue;
            runOnUiThread(() -> {
                txtTotalRevenue.setText(String.format("%,.0f₫", finalRevenue));
                txtPendingCount.setText(String.valueOf(pending));
                txtPickupCount.setText(String.valueOf(pickup));
                txtShippingCount.setText(String.valueOf(shipping));
                txtDeliveredCount.setText(String.valueOf(delivered));
                txtCanceledCount.setText(String.valueOf(canceled));
                txtTotalCount.setText(String.valueOf(total));

                updatePieChart(pending, pickup, shipping, delivered, canceled);
            });
        }).start();
    }

    private void updatePieChart(int pending, int pickup, int shipping, int delivered, int canceled) {
        List<PieEntry> entries = new ArrayList<>();
        if (pending > 0)   entries.add(new PieEntry(pending,   getString(R.string.admin_stat_pending)));
        if (pickup > 0)    entries.add(new PieEntry(pickup,    getString(R.string.admin_stat_pickup)));
        if (shipping > 0)  entries.add(new PieEntry(shipping,  getString(R.string.admin_stat_shipping)));
        if (delivered > 0) entries.add(new PieEntry(delivered, getString(R.string.admin_stat_delivered)));
        if (canceled > 0)  entries.add(new PieEntry(canceled,  getString(R.string.admin_stat_canceled)));

        if (entries.isEmpty()) {
            entries.add(new PieEntry(1f, getString(R.string.admin_no_orders)));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(5f);

        List<Integer> colors = new ArrayList<>();
        colors.add(Color.parseColor("#FF9800")); // pending - orange
        colors.add(Color.parseColor("#4285F4")); // pickup - blue
        colors.add(Color.parseColor("#0066FF")); // shipping - blue
        colors.add(Color.parseColor("#009933")); // delivered - green
        colors.add(Color.parseColor("#FF4444")); // canceled - red
        dataSet.setColors(colors);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new PercentFormatter(pieChart));
        data.setValueTextSize(11f);
        data.setValueTextColor(Color.WHITE);

        pieChart.setData(data);
        pieChart.highlightValues(null);
        pieChart.invalidate();
    }
}
