package ensa.ma.sensors.fragments;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.LinkedList;
import java.util.Queue;

/**
 * 🧠 Assistant de reconnaissance d'activité.
 * Cet algorithme analyse vos mouvements pour deviner si vous marchez, sautez ou vous reposez.
 */
public class ActivityRecognitionFragment extends Fragment implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;

    private TextView statusIconView;
    private TextView activityNameView;
    private TextView intensityView;

    private final float[] gravity = new float[3];
    private final Queue<Float> movementWindow = new LinkedList<>();

    private static final int WINDOW_SIZE = 30;
    private static final float ALPHA = 0.8f;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, @Nullable Bundle savedInstanceState) {

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 100, 60, 60);
        layout.setBackgroundColor(Color.WHITE);
        layout.setClickable(true);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        layout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        statusIconView = new TextView(requireContext());
        statusIconView.setText("🤔");
        statusIconView.setTextSize(90);
        statusIconView.setPadding(0, 0, 0, 40);
        layout.addView(statusIconView);

        activityNameView = new TextView(requireContext());
        activityNameView.setText("Initialisation...");
        activityNameView.setTextSize(28);
        activityNameView.setTypeface(null, Typeface.BOLD);
        activityNameView.setTextColor(Color.BLACK);
        activityNameView.setPadding(0, 0, 0, 20);
        layout.addView(activityNameView);

        intensityView = new TextView(requireContext());
        intensityView.setTextSize(16);
        intensityView.setTextColor(Color.GRAY);
        intensityView.setText("Analyse du mouvement en cours...");
        layout.addView(intensityView);

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        return layout;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
        } else {
            activityNameView.setText("Capteur manquant 🚫");
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        // Filtre pour isoler le mouvement pur de la gravité
        gravity[0] = ALPHA * gravity[0] + (1 - ALPHA) * x;
        gravity[1] = ALPHA * gravity[1] + (1 - ALPHA) * y;
        gravity[2] = ALPHA * gravity[2] + (1 - ALPHA) * z;

        float movement = (float) Math.sqrt(Math.pow(x - gravity[0], 2) + Math.pow(y - gravity[1], 2) + Math.pow(z - gravity[2], 2));
        
        if (movementWindow.size() >= WINDOW_SIZE) movementWindow.poll();
        movementWindow.add(movement);

        updateDisplay(x, y, z, movement);
    }

    private void updateDisplay(float x, float y, float z, float intensity) {
        String activity = classifyActivity(x, y, z);
        activityNameView.setText(activity.toUpperCase());
        intensityView.setText(String.format("Intensité du signal : %.2f", intensity));

        if (activity.contains("marche")) statusIconView.setText("🚶");
        else if (activity.contains("saut")) statusIconView.setText("🚀");
        else if (activity.contains("plat")) statusIconView.setText("📱");
        else statusIconView.setText("🧘");
    }

    private String classifyActivity(float x, float y, float z) {
        if (movementWindow.size() < WINDOW_SIZE) return "Calibration...";

        float max = 0;
        float sum = 0;
        for (float m : movementWindow) {
            max = Math.max(max, m);
            sum += m;
        }
        float avg = sum / movementWindow.size();

        if (max > 13f) return "Saut détecté !";
        if (avg > 1.5f) return "En marche";
        if (Math.abs(z) > 9f) return "Stable (à plat)";
        return "Repos total";
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}
