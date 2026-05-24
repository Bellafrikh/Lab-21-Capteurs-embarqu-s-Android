package ensa.ma.sensors.utils;

import android.hardware.Sensor;

/**
 * Transforms raw sensor data into a beautiful, human-readable format.
 */
public class SensorFormatter {

    public static String format(Sensor sensor) {
        return "📋 Détails techniques :\n"
                + "────────────────────\n"
                + "🏷️ Modèle : " + sensor.getName() + "\n"
                + "🏗️ Constructeur : " + sensor.getVendor() + "\n"
                + "🔢 Version : " + sensor.getVersion() + "\n"
                + "🧬 Type : " + sensor.getStringType() + "\n"
                + "⚡ Consommation : " + sensor.getPower() + " mA\n"
                + "🎯 Résolution : " + sensor.getResolution() + "\n"
                + "📏 Portée Max : " + sensor.getMaximumRange() + "\n"
                + "⏱️ Délai Min : " + (sensor.getMinDelay() / 1000.0) + " ms\n";
    }
}
