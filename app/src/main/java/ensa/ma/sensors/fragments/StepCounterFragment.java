package ensa.ma.sensors.fragments;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

/**
 * A personal pedometer to track your physical activity throughout the day.
 * Respects user privacy by requesting appropriate permissions.
 */
public class StepCounterFragment extends Fragment implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor stepCounterSensor;
    private TextView textView;
    private TextView subTextView;

    private float initialSteps = -1;

    private final ActivityResultLauncher<String> permissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        if (isGranted) {
                            startSensor();
                        } else {
                            textView.setText("🔒 Permission requise");
                            subTextView.setText("L'accès à l'activité physique est nécessaire pour compter vos pas.");
                        }
                    });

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
        iconView.setText("👣");
        iconView.setTextSize(80);
        iconView.setPadding(0, 0, 0, 40);
        layout.addView(iconView);

        TextView titleView = new TextView(requireContext());
        titleView.setText("Mon Podomètre");
        titleView.setTextSize(26);
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setTextColor(Color.BLACK);
        titleView.setPadding(0, 0, 0, 20);
        layout.addView(titleView);

        textView = new TextView(requireContext());
        textView.setTextSize(34);
        textView.setTypeface(null, Typeface.BOLD);
        textView.setTextColor(Color.parseColor("#4CAF50")); // Healthy Green
        textView.setText("0");
        textView.setPadding(0, 40, 0, 10);
        layout.addView(textView);

        subTextView = new TextView(requireContext());
        subTextView.setText("Pas dans cette session");
        subTextView.setTextSize(16);
        subTextView.setTextColor(Color.GRAY);
        layout.addView(subTextView);

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);

        return layout;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (stepCounterSensor == null) {
            textView.setText("🚫");
            subTextView.setText("Ce téléphone ne dispose pas d'un compteur de pas matériel.");
            return;
        }

        // Handle modern Android activity recognition permissions
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                && ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACTIVITY_RECOGNITION)
                != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION);
        } else {
            startSensor();
        }
    }

    private void startSensor() {
        sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float totalStepsSinceBoot = event.values[0];

        if (initialSteps < 0) {
            initialSteps = totalStepsSinceBoot;
        }

        int sessionSteps = (int) (totalStepsSinceBoot - initialSteps);
        textView.setText(String.valueOf(sessionSteps));
        
        if (sessionSteps > 0) {
            subTextView.setText("Félicitations ! Vous êtes en mouvement.");
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}
