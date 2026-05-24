package ensa.ma.sensors.fragments;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import ensa.ma.sensors.utils.SensorFormatter;

import java.util.List;

/**
 * A friendly explorer that lists every piece of hardware 
 * your phone uses to sense the world.
 */
public class SensorsListFragment extends Fragment {

    private SensorManager sensorManager;
    private LinearLayout container;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, @Nullable Bundle savedInstanceState) {
        
        // Root scroll view for long lists of hardware
        ScrollView scrollView = new ScrollView(requireContext());
        scrollView.setBackgroundColor(Color.parseColor("#F5F5F5"));

        container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(32, 32, 32, 32);

        scrollView.addView(container);

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);

        addHeader();
        displaySensors();

        return scrollView;
    }

    private void addHeader() {
        TextView header = new TextView(requireContext());
        header.setText("📦 Matériel Détecté");
        header.setTextSize(24);
        header.setTypeface(null, Typeface.BOLD);
        header.setTextColor(Color.BLACK);
        header.setPadding(0, 0, 0, 40);
        header.setGravity(Gravity.CENTER_HORIZONTAL);
        container.addView(header);
    }

    private void displaySensors() {
        List<Sensor> sensors = sensorManager.getSensorList(Sensor.TYPE_ALL);

        for (Sensor sensor : sensors) {
            // A card-like view for each sensor
            LinearLayout card = new LinearLayout(requireContext());
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(30, 30, 30, 30);
            card.setBackgroundColor(Color.WHITE);
            
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 0, 20);
            card.setLayoutParams(params);
            card.setElevation(4); // Add some depth

            TextView nameView = new TextView(requireContext());
            nameView.setText("🔍 " + sensor.getName());
            nameView.setTextSize(16);
            nameView.setTypeface(null, Typeface.BOLD);
            nameView.setTextColor(Color.parseColor("#333333"));
            card.addView(nameView);

            TextView infoView = new TextView(requireContext());
            infoView.setText(SensorFormatter.format(sensor));
            infoView.setTextSize(13);
            infoView.setLineSpacing(1.2f, 1.2f);
            infoView.setPadding(0, 10, 0, 0);
            card.addView(infoView);

            container.addView(card);
        }
    }
}
