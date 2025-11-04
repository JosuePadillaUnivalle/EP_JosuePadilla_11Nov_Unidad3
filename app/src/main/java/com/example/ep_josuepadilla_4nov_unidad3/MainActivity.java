package com.example.ep_josuepadilla_4nov_unidad3;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

public class MainActivity extends AppCompatActivity {

    FragmentSensor fragmentSensor;
    FragmentMapa fragmentMapa;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fragmentSensor = new FragmentSensor();
        fragmentMapa = new FragmentMapa();

        fragmentMapa.setFragmentSensor(fragmentSensor);
        fragmentSensor.setMovimientoListener(new FragmentSensor.MovimientoListener() {
            @Override
            public void onMovimientoBrusco(int consecutivos) {
                if (fragmentMapa != null) {
                    fragmentMapa.onMovimientoBruscoConsecutivo(consecutivos);
                }
            }

            @Override
            public void onTipoMovimientoCambiado(String tipo) {
                if (fragmentMapa != null) {
                    fragmentMapa.onTipoMovimientoCambiado(tipo);
                }
            }
        });

        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();

        transaction.replace(R.id.fragment_sensores, fragmentSensor);
        transaction.replace(R.id.fragment_mapa, fragmentMapa);

        transaction.commit();
    }
}
