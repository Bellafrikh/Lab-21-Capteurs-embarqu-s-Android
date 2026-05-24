package ensa.ma.sensors;

import android.hardware.Sensor;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;

import ensa.ma.sensors.fragments.ActivityRecognitionFragment;
import ensa.ma.sensors.fragments.CompassFragment;
import ensa.ma.sensors.fragments.MotionSensorFragment;
import ensa.ma.sensors.fragments.SensorGraphFragment;
import ensa.ma.sensors.fragments.SensorsListFragment;
import ensa.ma.sensors.fragments.StepCounterFragment;

/**
 * Main Entry point of our Sensor Explorer App.
 * Designed to demonstrate the power of Android hardware sensors.
 */
public class MainActivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // Setup our beautiful toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // We don't need the default floating button for now
        if (findViewById(R.id.fab) != null) {
            findViewById(R.id.fab).setVisibility(android.view.View.GONE);
        }

        DrawerLayout drawer = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);

        // Set up destinations where the "back" arrow shouldn't show
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home, R.id.menu_sensors)
                .setOpenableLayout(drawer)
                .build();

        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);

        // Welcome our user
        Toast.makeText(this, "Prêt à explorer vos capteurs !", Toast.LENGTH_SHORT).show();

        // Custom menu handling to swap fragments dynamically
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();

                if (id == R.id.menu_sensors) {
                    openFragment(new SensorsListFragment());
                } else if (id == R.id.menu_temperature) {
                    openFragment(SensorGraphFragment.newInstance(
                            Sensor.TYPE_AMBIENT_TEMPERATURE, "🌡️ Température Ambiante", "FIRST_VALUE"));
                } else if (id == R.id.menu_humidity) {
                    openFragment(SensorGraphFragment.newInstance(
                            Sensor.TYPE_RELATIVE_HUMIDITY, "💧 Humidité Relative", "FIRST_VALUE"));
                } else if (id == R.id.menu_proximity) {
                    openFragment(SensorGraphFragment.newInstance(
                            Sensor.TYPE_PROXIMITY, "📏 Capteur de Proximité", "FIRST_VALUE"));
                } else if (id == R.id.menu_magnetic) {
                    openFragment(SensorGraphFragment.newInstance(
                            Sensor.TYPE_MAGNETIC_FIELD, "🧲 Champ Magnétique", "MAGNITUDE"));
                } else if (id == R.id.menu_accelerometer) {
                    openFragment(MotionSensorFragment.newInstance(
                            Sensor.TYPE_ACCELEROMETER, "🚀 Accéléromètre (m/s²)"));
                } else if (id == R.id.menu_gravity) {
                    openFragment(MotionSensorFragment.newInstance(
                            Sensor.TYPE_GRAVITY, "🌍 Gravité Terrestre"));
                } else if (id == R.id.menu_gyroscope) {
                    openFragment(MotionSensorFragment.newInstance(
                            Sensor.TYPE_GYROSCOPE, "🔄 Gyroscope (Rotation)"));
                } else if (id == R.id.menu_steps) {
                    openFragment(new StepCounterFragment());
                } else if (id == R.id.menu_compass) {
                    openFragment(new CompassFragment());
                } else if (id == R.id.menu_activity) {
                    openFragment(new ActivityRecognitionFragment());
                } else {
                    // Let the default navigation system handle standard destinations
                    NavigationUI.onNavDestinationSelected(item, navController);
                }

                // Update toolbar title and close drawer
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle(item.getTitle());
                }
                drawer.closeDrawers();
                return true;
            }
        });
    }

    /**
     * Replaces the current fragment with a new one in the main container.
     */
    private void openFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.nav_host_fragment, fragment)
                .addToBackStack(null) // Allow user to go back
                .commit();
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
}
