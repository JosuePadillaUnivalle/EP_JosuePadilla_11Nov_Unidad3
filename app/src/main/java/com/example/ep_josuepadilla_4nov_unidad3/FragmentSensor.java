package com.example.ep_josuepadilla_4nov_unidad3;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import java.util.ArrayList;

public class FragmentSensor extends Fragment implements SensorEventListener {

    TextView acelX, acelY, acelZ;
    TextView giroX, giroY, giroZ;
    TextView tipoMovimiento;
    TextView promedio, maximo, minimo, contadorBruscos;
    TextView alertaZona;

    SensorManager gestorSensores;
    Sensor acelerometro;
    Sensor giroscopio;

    ArrayList<Float> historialX = new ArrayList<>();
    ArrayList<Float> historialY = new ArrayList<>();
    ArrayList<Float> historialZ = new ArrayList<>();
    ArrayList<Float> historialDeltaX = new ArrayList<>();
    ArrayList<Float> historialDeltaY = new ArrayList<>();
    ArrayList<Float> historialDeltaZ = new ArrayList<>();

    float anteriorX = 0, anteriorY = 0, anteriorZ = 0;
    boolean primeraLectura = true;
    int contadorBruscosConsecutivos = 0;
    int totalMovimientosBruscos = 0;

    public interface MovimientoListener {
        void onMovimientoBrusco(int consecutivos);
        void onTipoMovimientoCambiado(String tipo);
    }

    MovimientoListener listener;

    public void setMovimientoListener(MovimientoListener listener) {
        this.listener = listener;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sensores, container, false);

        acelX = view.findViewById(R.id.acel_x);
        acelY = view.findViewById(R.id.acel_y);
        acelZ = view.findViewById(R.id.acel_z);

        giroX = view.findViewById(R.id.giro_x);
        giroY = view.findViewById(R.id.giro_y);
        giroZ = view.findViewById(R.id.giro_z);

        tipoMovimiento = view.findViewById(R.id.tipo_movimiento);
        promedio = view.findViewById(R.id.promedio);
        maximo = view.findViewById(R.id.maximo);
        minimo = view.findViewById(R.id.minimo);
        contadorBruscos = view.findViewById(R.id.contador_bruscos);
        alertaZona = view.findViewById(R.id.alerta_zona);

        contadorBruscos.setText("Movimientos Bruscos: 0");

        gestorSensores = (SensorManager) getActivity().getSystemService(android.content.Context.SENSOR_SERVICE);
        acelerometro = gestorSensores.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        giroscopio = gestorSensores.getDefaultSensor(Sensor.TYPE_GYROSCOPE);

        if (acelerometro != null) {
            gestorSensores.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            Toast.makeText(getContext(), "Tu dispositivo no tiene acelerómetro", Toast.LENGTH_LONG).show();
        }

        if (giroscopio != null) {
            gestorSensores.registerListener(this, giroscopio, SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            Toast.makeText(getContext(), "Tu dispositivo no tiene giroscopio", Toast.LENGTH_LONG).show();
        }

        return view;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            acelX.setText(String.format("X: %.2f", x));
            acelY.setText(String.format("Y: %.2f", y));
            acelZ.setText(String.format("Z: %.2f", z));

            float deltaX = 0, deltaY = 0, deltaZ = 0;
            
            if (!primeraLectura) {
                deltaX = x - anteriorX;
                deltaY = y - anteriorY;
                deltaZ = z - anteriorZ;
            } else {
                primeraLectura = false;
            }
            
            anteriorX = x;
            anteriorY = y;
            anteriorZ = z;

            historialX.add(x);
            historialY.add(y);
            historialZ.add(z);
            historialDeltaX.add(deltaX);
            historialDeltaY.add(deltaY);
            historialDeltaZ.add(deltaZ);

            if (historialX.size() > 10) {
                historialX.remove(0);
                historialY.remove(0);
                historialZ.remove(0);
                historialDeltaX.remove(0);
                historialDeltaY.remove(0);
                historialDeltaZ.remove(0);
            }

            String tipo = clasificarMovimiento(deltaX, deltaY, deltaZ);
            tipoMovimiento.setText(tipo);

            if (tipo.contains("Suave")) {
                tipoMovimiento.setTextColor(0xFF4CAF50);
                tipoMovimiento.setBackgroundColor(0xFFE8F5E9);
            } else if (tipo.contains("Moderado")) {
                tipoMovimiento.setTextColor(0xFFFF9800);
                tipoMovimiento.setBackgroundColor(0xFFFFF3E0);
            } else {
                tipoMovimiento.setTextColor(0xFFF44336);
                tipoMovimiento.setBackgroundColor(0xFFFFEBEE);
            }

            contadorBruscos.setText("Movimientos Bruscos: " + totalMovimientosBruscos);

            if (listener != null) {
                listener.onTipoMovimientoCambiado(tipo);
            }

            if (historialX.size() >= 10) {
                calcularEstadisticas();
            }
        }

        if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            giroX.setText(String.format("X: %.2f", x));
            giroY.setText(String.format("Y: %.2f", y));
            giroZ.setText(String.format("Z: %.2f", z));
        }
    }

    private String clasificarMovimiento(float deltaX, float deltaY, float deltaZ) {
        float maxAbs = Math.max(Math.max(Math.abs(deltaX), Math.abs(deltaY)), Math.abs(deltaZ));

        if (maxAbs >= 0 && maxAbs <= 2) {
            contadorBruscosConsecutivos = 0;
            return "Suave";
        } else if (maxAbs > 2 && maxAbs <= 5) {
            contadorBruscosConsecutivos = 0;
            return "Moderado";
        } else {
            contadorBruscosConsecutivos++;
            totalMovimientosBruscos++;
            
            if (contadorBruscosConsecutivos >= 3 && listener != null) {
                listener.onMovimientoBrusco(contadorBruscosConsecutivos);
                contadorBruscosConsecutivos = 0;
            }

            return "Brusco";
        }
    }

    private void calcularEstadisticas() {
        float sumX = 0, sumY = 0, sumZ = 0;
        float maxX = historialX.get(0);
        float maxY = historialY.get(0);
        float maxZ = historialZ.get(0);
        float minX = historialX.get(0);
        float minY = historialY.get(0);
        float minZ = historialZ.get(0);

        for (int i = 0; i < historialX.size(); i++) {
            sumX += historialX.get(i);
            sumY += historialY.get(i);
            sumZ += historialZ.get(i);

            if (historialX.get(i) > maxX) maxX = historialX.get(i);
            if (historialY.get(i) > maxY) maxY = historialY.get(i);
            if (historialZ.get(i) > maxZ) maxZ = historialZ.get(i);

            if (historialX.get(i) < minX) minX = historialX.get(i);
            if (historialY.get(i) < minY) minY = historialY.get(i);
            if (historialZ.get(i) < minZ) minZ = historialZ.get(i);
        }

        float promX = sumX / 10;
        float promY = sumY / 10;
        float promZ = sumZ / 10;

        promedio.setText(String.format("Promedio: X:%.2f Y:%.2f Z:%.2f", promX, promY, promZ));
        maximo.setText(String.format("Máximo: X:%.2f Y:%.2f Z:%.2f", maxX, maxY, maxZ));
        minimo.setText(String.format("Mínimo: X:%.2f Y:%.2f Z:%.2f", minX, minY, minZ));
        contadorBruscos.setText("Movimientos Bruscos: " + totalMovimientosBruscos);
    }

    public void mostrarAlertaZona(boolean mostrar) {
        if (mostrar) {
            alertaZona.setText("Zona de riesgo");
            alertaZona.setVisibility(View.VISIBLE);
        } else {
            alertaZona.setVisibility(View.GONE);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    @Override
    public void onResume() {
        super.onResume();
        if (acelerometro != null) {
            gestorSensores.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_NORMAL);
        }
        if (giroscopio != null) {
            gestorSensores.registerListener(this, giroscopio, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        gestorSensores.unregisterListener(this);
    }
}
