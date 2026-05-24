package ensa.ma.sensors.fragments;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import ensa.ma.sensors.views.LineChartView;

/**
 * Visualizes sensor data in real-time using a line chart.
 * Features a fallback simulation mode for devices missing specific hardware.
 */
public class SensorGraphFragment extends Fragment implements SensorEventListener {

    private static final String ARG_SENSOR_TYPE = "sensor_type";
    private static final String ARG_TITLE = "title";
    private static final String ARG_MODE = "mode";

    private SensorManager sensorManager;
    private Sensor sensor;

    private TextView valueView;
    private LineChartView chartView;

    private int sensorType;
    private String title;
    private String mode;

    private boolean dataReceived = false;
    private final Handler timeoutHandler = new Handler(Looper.getMainLooper());
    private final Handler simulationHandler = new Handler(Looper.getMainLooper());
    private float simulationTime = 0f;

    public static SensorGraphFragment newInstance(int sensorType, String title, String mode) {
        SensorGraphFragment fragment = new SensorGraphFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_SENSOR_TYPE, sensorType);
        args.putString(ARG_TITLE, title);
        args.putString(ARG_MODE, mode);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, @Nullable Bundle savedInstanceState) {
        sensorType = requireArguments().getInt(ARG_SENSOR_TYPE);
        title = requireArguments().getString(ARG_TITLE);
        mode = requireArguments().getString(ARG_MODE);

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        sensor = sensorManager.getDefaultSensor(sensorType);

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 50, 50, 50);
        layout.setBackgroundColor(Color.WHITE); 
        layout.setClickable(true);

        TextView titleView = new TextView(requireContext());
        titleView.setText(title);
        titleView.setTextSize(24);
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setTextColor(Color.parseColor("#212121"));
        titleView.setPadding(0, 0, 0, 30);

        valueView = new TextView(requireContext());
        valueView.setText("⏳ Connexion au capteur...");
        valueView.setTextSize(18);
        valueView.setTextColor(Color.parseColor("#757575"));
        valueView.setPadding(0, 0, 0, 40);

        chartView = new LineChartView(requireContext());
        chartView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 700));

        layout.addView(titleView);
        layout.addView(valueView);
        layout.addView(chartView);

        return layout;
    }

    @Override
    public void onResume() {
        super.onResume();
        dataReceived = false;
        if (sensor != null) {
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI);
            
            // Watchdog: If no real data arrives, start the simulation
            timeoutHandler.postDelayed(() -> {
                if (!dataReceived) {
                    valueView.setText("ℹ️ Mode Simulation activé (Capteur physique inactif)");
                    startSimulation();
                }
            }, 2500);
        } else {
            valueView.setText("❌ Capteur absent. Simulation en cours.");
            startSimulation();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
        timeoutHandler.removeCallbacksAndMessages(null);
        simulationHandler.removeCallbacksAndMessages(null);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        dataReceived = true;
        timeoutHandler.removeCallbacksAndMessages(null);
        float value = extractValue(event.values);
        updateUi(value);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    private float extractValue(float[] values) {
        if ("MAGNITUDE".equals(mode)) {
            return (float) Math.sqrt(values[0]*values[0] + values[1]*values[1] + values[2]*values[2]);
        }
        return values[0];
    }

    private void updateUi(float value) {
        String unit = getUnit();
        valueView.setText(String.format("📈 Valeur actuelle : %.2f %s", value, unit));
        valueView.setTextColor(Color.parseColor("#1976D2")); // Nice Material Blue
        chartView.addValue(value);
    }

    private String getUnit() {
        if (sensorType == Sensor.TYPE_AMBIENT_TEMPERATURE) return "°C";
        if (sensorType == Sensor.TYPE_RELATIVE_HUMIDITY) return "%";
        if (sensorType == Sensor.TYPE_PROXIMITY) return "cm";
        if (sensorType == Sensor.TYPE_MAGNETIC_FIELD) return "µT";
        return "";
    }

    private void startSimulation() {
        simulationHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                simulationTime += 0.5f;
                float value;
                if (sensorType == Sensor.TYPE_AMBIENT_TEMPERATURE) {
                    value = 22f + (float) Math.sin(simulationTime / 5f) * 2f + (float)Math.random();
                } else if (sensorType == Sensor.TYPE_RELATIVE_HUMIDITY) {
                    value = 45f + (float) Math.cos(simulationTime / 8f) * 5f;
                } else if (sensorType == Sensor.TYPE_PROXIMITY) {
                    value = (simulationTime % 10 < 5) ? 0f : 8f;
                } else {
                    value = (float) (Math.random() * 10);
                }
                updateUi(value);
                simulationHandler.postDelayed(this, 800);
            }
        }, 1000);
    }
}
