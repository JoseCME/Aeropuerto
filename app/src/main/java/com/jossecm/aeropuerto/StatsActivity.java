package com.jossecm.aeropuerto;

import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class StatsActivity extends AppCompatActivity {

    private LinearLayout layoutStats;
    private Button btnExport;
    private DatabaseHelper databaseHelper;
    private ExportUtils exportUtils;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        initViews();
        setupButtons();
        loadStatistics();
    }

    private void initViews() {
        layoutStats = findViewById(R.id.layoutStats);
        btnExport = findViewById(R.id.btnExport);

        databaseHelper = DatabaseHelper.getInstance(this);
        exportUtils = new ExportUtils(this);
    }

    private void setupButtons() {
        btnExport.setOnClickListener(v -> exportData());
    }

    private void loadStatistics() {
        layoutStats.removeAllViews();

        List<String> nationalities = databaseHelper.getDistinctNationalities();

        if (nationalities.isEmpty()) {
            TextView noDataView = new TextView(this);
            noDataView.setText("No hay datos disponibles para mostrar estadísticas");
            noDataView.setTextSize(16);
            noDataView.setPadding(16, 16, 16, 16);
            layoutStats.addView(noDataView);
            return;
        }

        // Título
        TextView titleView = new TextView(this);
        titleView.setText("Tiempo Promedio por Nacionalidad");
        titleView.setTextSize(20);
        titleView.setTypeface(null, android.graphics.Typeface.BOLD);
        titleView.setPadding(16, 16, 16, 32);
        layoutStats.addView(titleView);

        // Estadísticas por nacionalidad
        for (String nationality : nationalities) {
            double avgTime = databaseHelper.getAverageTimeByNationality(nationality);
            List<UserRecord> users = databaseHelper.getUsersByNacionality(nationality);

            LinearLayout statRow = new LinearLayout(this);
            statRow.setOrientation(LinearLayout.VERTICAL);
            statRow.setPadding(16, 8, 16, 8);

            TextView nationalityView = new TextView(this);
            nationalityView.setText(nationality);
            nationalityView.setTextSize(18);
            nationalityView.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView avgTimeView = new TextView(this);
            avgTimeView.setText(String.format("Tiempo promedio: %s", formatTime((long)avgTime)));
            avgTimeView.setTextSize(16);

            TextView countView = new TextView(this);
            countView.setText(String.format("Registros: %d usuarios", users.size()));
            countView.setTextSize(14);
            countView.setTextColor(getResources().getColor(android.R.color.darker_gray));

            // Calcular tiempo más rápido y más lento
            if (!users.isEmpty()) {
                long minTime = Long.MAX_VALUE;
                long maxTime = 0;

                for (UserRecord user : users) {
                    if (user.getTiempoRegistro() < minTime) {
                        minTime = user.getTiempoRegistro();
                    }
                    if (user.getTiempoRegistro() > maxTime) {
                        maxTime = user.getTiempoRegistro();
                    }
                }

                TextView rangeView = new TextView(this);
                rangeView.setText(String.format("Rango: %s - %s", formatTime(minTime), formatTime(maxTime)));
                rangeView.setTextSize(12);
                rangeView.setTextColor(getResources().getColor(android.R.color.darker_gray));

                statRow.addView(rangeView);
            }

            statRow.addView(nationalityView);
            statRow.addView(avgTimeView);
            statRow.addView(countView);

            // Línea divisoria
            TextView divider = new TextView(this);
            divider.setHeight(1);
            divider.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
            divider.setPadding(0, 16, 0, 16);

            layoutStats.addView(statRow);
            layoutStats.addView(divider);
        }

        // Estadísticas generales
        addGeneralStats();
    }

    private void addGeneralStats() {
        List<UserRecord> allUsers = databaseHelper.getAllUsers();

        if (allUsers.isEmpty()) return;

        TextView generalTitle = new TextView(this);
        generalTitle.setText("Estadísticas Generales");
        generalTitle.setTextSize(20);
        generalTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        generalTitle.setPadding(16, 32, 16, 16);
        layoutStats.addView(generalTitle);

        // Tiempo promedio general
        long totalTime = 0;
        for (UserRecord user : allUsers) {
            totalTime += user.getTiempoRegistro();
        }
        double avgTime = (double) totalTime / allUsers.size();

        TextView avgGeneralView = new TextView(this);
        avgGeneralView.setText(String.format("Tiempo promedio general: %s", formatTime((long)avgTime)));
        avgGeneralView.setTextSize(16);
        avgGeneralView.setPadding(16, 8, 16, 8);
        layoutStats.addView(avgGeneralView);

        // Total de registros
        TextView totalView = new TextView(this);
        totalView.setText(String.format("Total de registros: %d", allUsers.size()));
        totalView.setTextSize(16);
        totalView.setPadding(16, 8, 16, 8);
        layoutStats.addView(totalView);

        // Porcentajes de datos biométricos
        int withPhoto = 0, withFingerprint = 0, withRetina = 0;
        for (UserRecord user : allUsers) {
            if (user.isTieneFoto()) withPhoto++;
            if (user.isTieneHuella()) withFingerprint++;
            if (user.isTieneRetina()) withRetina++;
        }

        TextView biometricView = new TextView(this);
        biometricView.setText(String.format("Datos biométricos:\n• Foto: %.1f%%\n• Huella: %.1f%%\n• Retina: %.1f%%",
                (withPhoto * 100.0 / allUsers.size()),
                (withFingerprint * 100.0 / allUsers.size()),
                (withRetina * 100.0 / allUsers.size())));
        biometricView.setTextSize(14);
        biometricView.setPadding(16, 8, 16, 8);
        layoutStats.addView(biometricView);
    }

    private void exportData() {
        try {
            String result = exportUtils.exportToCSV();
            Toast.makeText(this, result, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error al exportar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private String formatTime(long timeInMillis) {
        long seconds = timeInMillis / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;

        if (minutes > 0) {
            return String.format("%d:%02d min", minutes, seconds);
        } else {
            return String.format("%d seg", seconds);
        }
    }
}
