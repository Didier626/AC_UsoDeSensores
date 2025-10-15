package com.example.ap_usodesensores;

import androidx.appcompat.app.AppCompatActivity;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer, gyroscope, magnetometer;

    private TextView accX, accY, accZ, accState, accAccuracy, accInfo;
    private TextView gyrX, gyrY, gyrZ, gyrState, gyrAccuracy, gyrInfo;
    private TextView magX, magY, magZ, magState, magAccuracy, magInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        accX = findViewById(R.id.acc_x);
        accY = findViewById(R.id.acc_y);
        accZ = findViewById(R.id.acc_z);
        accState = findViewById(R.id.acc_state);
        accAccuracy = findViewById(R.id.acc_accuracy);
        accInfo = findViewById(R.id.acc_info);

        gyrX = findViewById(R.id.gyr_x);
        gyrY = findViewById(R.id.gyr_y);
        gyrZ = findViewById(R.id.gyr_z);
        gyrState = findViewById(R.id.gyr_state);
        gyrAccuracy = findViewById(R.id.gyr_accuracy);
        gyrInfo = findViewById(R.id.gyr_info);

        magX = findViewById(R.id.mag_x);
        magY = findViewById(R.id.mag_y);
        magZ = findViewById(R.id.mag_z);
        magState = findViewById(R.id.mag_state);
        magAccuracy = findViewById(R.id.mag_accuracy);
        magInfo = findViewById(R.id.mag_info);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);

        if (accelerometer == null) Toast.makeText(this, "No accelerometer", Toast.LENGTH_LONG).show();
        if (gyroscope == null) Toast.makeText(this, "No gyroscope", Toast.LENGTH_LONG).show();
        if (magnetometer == null) Toast.makeText(this, "No magnetometer", Toast.LENGTH_LONG).show();

        if (accelerometer != null) sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        if (gyroscope != null) sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_UI);
        if (magnetometer != null) sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_UI);

        if (accelerometer != null) {
            String info = buildInfo(accelerometer);
            accInfo.setText(info);
        }
        if (gyroscope != null) {
            String info = buildInfo(gyroscope);
            gyrInfo.setText(info);
        }
        if (magnetometer != null) {
            String info = buildInfo(magnetometer);
            magInfo.setText(info);
        }
    }

    private String buildInfo(Sensor s) {
        return "Name: " + s.getName() +
                "\nVendor: " + s.getVendor() +
                "\nVersion: " + s.getVersion() +
                "\nPower (mA): " + s.getPower() +
                "\nResolution: " + s.getResolution() +
                "\nMaxRange: " + s.getMaximumRange();
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        int type = event.sensor.getType();
        if (type == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            accX.setText(String.format("X: %.2f m/s²", x));
            accY.setText(String.format("Y: %.2f m/s²", y));
            accZ.setText(String.format("Z: %.2f m/s²", z));
            double mag = Math.sqrt(x * x + y * y + z * z);
            if (mag > 11) accState.setText("High motion");
            else if (mag < 9) accState.setText("Tilted");
            else accState.setText("Stable");
        } else if (type == Sensor.TYPE_GYROSCOPE) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            gyrX.setText(String.format("X: %.3f rad/s", x));
            gyrY.setText(String.format("Y: %.3f rad/s", y));
            gyrZ.setText(String.format("Z: %.3f rad/s", z));
            double spin = Math.sqrt(x * x + y * y + z * z);
            if (spin > 1.5) gyrState.setText("Fast rotation");
            else if (spin > 0.2) gyrState.setText("Rotating");
            else gyrState.setText("Idle");
        } else if (type == Sensor.TYPE_MAGNETIC_FIELD) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            magX.setText(String.format("X: %.1f uT", x));
            magY.setText(String.format("Y: %.1f uT", y));
            magZ.setText(String.format("Z: %.1f uT", z));
            double field = Math.sqrt(x * x + y * y + z * z);
            if (field > 90) magState.setText("Strong field");
            else if (field < 25) magState.setText("Weak field");
            else magState.setText("Normal field");
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        String txt;
        if (accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE) txt = "Unreliable";
        else if (accuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW) txt = "Low";
        else if (accuracy == SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM) txt = "Medium";
        else if (accuracy == SensorManager.SENSOR_STATUS_ACCURACY_HIGH) txt = "High";
        else txt = "Unknown";

        int type = sensor.getType();
        if (type == Sensor.TYPE_ACCELEROMETER) accAccuracy.setText(txt);
        else if (type == Sensor.TYPE_GYROSCOPE) gyrAccuracy.setText(txt);
        else if (type == Sensor.TYPE_MAGNETIC_FIELD) magAccuracy.setText(txt);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (accelerometer != null) sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
        if (gyroscope != null) sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_UI);
        if (magnetometer != null) sensorManager.registerListener(this, magnetometer, SensorManager.SENSOR_DELAY_UI);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }
}
