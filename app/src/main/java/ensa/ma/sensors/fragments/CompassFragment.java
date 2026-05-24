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

/**
 * A digital compass that helps you find your way.
 * It combines the accelerometer and magnetometer to calculate precise orientation.
 */
public class CompassFragment extends Fragment implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private Sensor magnetometer;

    private TextView degreeView;
    private TextView directionView;
    private TextView statusView;

    private final float[] gravityValues = new float[3];
    private final float[] magneticValues = new float[3];

    private boolean hasGravity = false;
    private boolean hasMagnetic = false;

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

        TextView iconView = new TextView(requireContext());
        iconView.setText("🧭");
        iconView.setTextSize(80);
        iconView.setPadding(0, 0, 0, 40);
        layout.addView(iconView);

        degreeView = new TextView(requireContext());
        degreeView.setTextSize(48);
        degreeView.setTypeface(null, Typeface.BOLD);
        degreeView.setTextColor(Color.parseColor("#D32F2F")); // Compass Red
        degreeView.setText("0°");
        layout.addView(degreeView);

        directionView = new TextView(requireContext());
        directionView.setTextSize(28);
        directionView.setTypeface(null, Typeface.BOLD);
        directionView.setTextColor(Color.BLACK);
        directionView.setText("NORD");
        directionView.setPadding(0, 10, 0, 40);
        layout.addView(directionView);

        statusView = new TextView(requireContext());
        statusView.setTextSize(14);
        statusView.setTextColor(Color.GRAY);
        statusView.setText("Recherche du signal magnétique...");
        layout.addView(statusView);

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);

        return layout;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (accelerometer != null && magnetometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
            sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_UI);
        } else {
            statusView.setText("🚫 Capteurs requis manquants sur cet appareil.");
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(event.values, 0, gravityValues, 0, 3);
            hasGravity = true;
        }

        if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(event.values, 0, magneticValues, 0, 3);
            hasMagnetic = true;
        }

        if (hasGravity && hasMagnetic) {
            float[] rotationMatrix = new float[9];
            float[] orientation = new float[3];

            if (SensorManager.getRotationMatrix(rotationMatrix, null, gravityValues, magneticValues)) {
                SensorManager.getOrientation(rotationMatrix, orientation);
                float azimuthDegrees = (float) Math.toDegrees(orientation[0]);
                if (azimuthDegrees < 0) azimuthDegrees += 360;

                updateCompassUi(azimuthDegrees);
            }
        }
    }

    private void updateCompassUi(float degrees) {
        degreeView.setText(String.format("%.0f°", degrees));
        directionView.setText(getDirectionName(degrees).toUpperCase());
        statusView.setText("Boussole active et précise");
    }

    private String getDirectionName(float degree) {
        if (degree >= 337.5 || degree < 22.5) return "Nord";
        if (degree < 67.5) return "Nord-Est";
        if (degree < 112.5) return "Est";
        if (degree < 157.5) return "Sud-Est";
        if (degree < 202.5) return "Sud";
        if (degree < 247.5) return "Sud-Ouest";
        if (degree < 292.5) return "Ouest";
        return "Nord-Ouest";
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}
