package com.example.ep_josuepadilla_4nov_unidad3;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

public class FragmentMapa extends Fragment implements OnMapReadyCallback {

    private GoogleMap miMapa;
    private Marker marcador;
    
    private LatLng ubicacionBase = new LatLng(-17.74564662144148, -63.167488789414705);
    
    private String tipoMovimientoActual = "Suave";
    
    private FragmentSensor fragmentSensor;

    public void setFragmentSensor(FragmentSensor fragmentSensor) {
        this.fragmentSensor = fragmentSensor;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mapa, container, false);
        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.mapa);
        
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        } else {
            Toast.makeText(getContext(), "Error: No se encontro el fragment del mapa", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        miMapa = googleMap;

        if (miMapa != null) {
            Toast.makeText(getContext(), "Mapa listo", Toast.LENGTH_SHORT).show();

            miMapa.getUiSettings().setZoomControlsEnabled(true);
            miMapa.getUiSettings().setMyLocationButtonEnabled(false);
            miMapa.getUiSettings().setCompassEnabled(true);
            miMapa.getUiSettings().setZoomGesturesEnabled(true);
            miMapa.getUiSettings().setScrollGesturesEnabled(true);

            crearMarcador(ubicacionBase, "Ubicación Base", BitmapDescriptorFactory.HUE_BLUE);

            miMapa.moveCamera(CameraUpdateFactory.newLatLngZoom(ubicacionBase, 15));

            verificarZonaRiesgo();
        }
    }

    private void crearMarcador(LatLng ubicacion, String titulo, float color) {
        if (marcador != null) {
            marcador.remove();
        }

        MarkerOptions opciones = new MarkerOptions()
                .position(ubicacion)
                .title(titulo)
                .icon(BitmapDescriptorFactory.defaultMarker(color));

        marcador = miMapa.addMarker(opciones);
    }

    public void actualizarMarcadorPorMovimiento(String tipo) {
        tipoMovimientoActual = tipo;

        if (miMapa == null || marcador == null) {
            return;
        }

        float color;
        String titulo;

        if (tipo.contains("Suave")) {
            color = BitmapDescriptorFactory.HUE_GREEN;
            titulo = "Movimiento Suave";
        } else if (tipo.contains("Moderado")) {
            color = BitmapDescriptorFactory.HUE_ORANGE;
            titulo = "Movimiento Moderado";
        } else {
            color = BitmapDescriptorFactory.HUE_RED;
            titulo = "Movimiento Brusco";
        }

        marcador.setIcon(BitmapDescriptorFactory.defaultMarker(color));
        marcador.setTitle(titulo);
    }

    public void moverMarcadorPorMovimientosBruscos() {
        if (miMapa == null || marcador == null) {
            return;
        }

        LatLng posicionActual = marcador.getPosition();
        
        double nuevaLatitud = posicionActual.latitude - 0.01;
        double nuevaLongitud = posicionActual.longitude + 0.01;
        
        LatLng nuevaUbicacion = new LatLng(nuevaLatitud, nuevaLongitud);

        crearMarcador(nuevaUbicacion, "Marcador Movido", BitmapDescriptorFactory.HUE_RED);

        miMapa.animateCamera(CameraUpdateFactory.newLatLng(nuevaUbicacion));

        Toast.makeText(getContext(), "3 movimientos bruscos detectados. Marcador movido", Toast.LENGTH_SHORT).show();

        verificarZonaRiesgo();
    }

    private void verificarZonaRiesgo() {
        if (marcador == null || fragmentSensor == null) {
            return;
        }

        LatLng posicion = marcador.getPosition();
        
        if (posicion.latitude < -17.8) {
            fragmentSensor.mostrarAlertaZona(true);
        } else {
            fragmentSensor.mostrarAlertaZona(false);
        }
    }

    public void onMovimientoBruscoConsecutivo(int consecutivos) {
        if (consecutivos >= 3) {
            moverMarcadorPorMovimientosBruscos();
        }
    }

    public void onTipoMovimientoCambiado(String tipo) {
        actualizarMarcadorPorMovimiento(tipo);
        verificarZonaRiesgo();
    }
}
