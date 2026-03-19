package com.ahb.futblink;

import android.os.Bundle;
import android.widget.TextView;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;

public class PantallaDetallesJugador extends AppCompatActivity {

    private TextView tvNombre, tvDatos, tvVideo;
    private FirebaseFirestore db;
    private String idJugador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantalla_detalles_jugador);

        db = FirebaseFirestore.getInstance();
        idJugador = getIntent().getStringExtra("idJugador");

        tvNombre = findViewById(R.id.tvNombreDetalle);
        tvDatos = findViewById(R.id.tvDatosCV);
        tvVideo = findViewById(R.id.tvLinkVideo);

        cargarInfoJugador();

        findViewById(R.id.btnVolverLista).setOnClickListener(v -> finish());

        findViewById(R.id.btnContactar).setOnClickListener(v -> {
            Intent intent = new Intent(PantallaDetallesJugador.this, PantallaHacerOferta.class);
            intent.putExtra("idJugador", idJugador);
            startActivity(intent);
        });
    }

    private void cargarInfoJugador() {
        // Nombre del usuario
        db.collection("Usuario").document(idJugador).get().addOnSuccessListener(doc -> {
            if (doc.exists()) tvNombre.setText(doc.getString("Nombre"));
        });

        // Curriculum (Campos en minúsculas según tu captura de Firebase)
        db.collection("Curriculum").document(idJugador).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                String info = "Posición: " + doc.getString("posicion") + "\n" +
                        "Equipo: " + doc.getString("equipo") + "\n" +
                        "Altura: " + doc.getString("altura") + " cm";
                tvDatos.setText(info); // Esto quita el mensaje de "Cargando datos..."
            }
        });

        // Vídeo pulsable
        db.collection("Video").document(idJugador).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                String urlVideo = doc.getString("url");
                tvVideo.setText("Ver Vídeo de Jugadas");
                tvVideo.setTextColor(Color.BLUE);
                tvVideo.setOnClickListener(v -> {
                    if (urlVideo != null && !urlVideo.isEmpty()) {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(urlVideo)));
                    }
                });
            }
        });
    }
}