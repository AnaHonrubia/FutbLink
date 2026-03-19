package com.ahb.futblink;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class PantallaHacerOferta extends AppCompatActivity {

    private EditText etEquipo, etEstudios, etVivienda;
    private FirebaseFirestore db;
    private String idJugador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantalla_hacer_oferta);

        db = FirebaseFirestore.getInstance();
        idJugador = getIntent().getStringExtra("idJugador");

        etEquipo = findViewById(R.id.equipOferta);
        etEstudios = findViewById(R.id.etEstudiosOferta);
        etVivienda = findViewById(R.id.etViviendaOferta);
        Button btnEnviar = findViewById(R.id.btnEnviarOferta);

        btnEnviar.setOnClickListener(v -> {
            String equipo = etEquipo.getText().toString().trim();
            String estudios = etEstudios.getText().toString().trim();
            String vivienda = etVivienda.getText().toString().trim();

            if (!equipo.isEmpty() && !estudios.isEmpty() && !vivienda.isEmpty()) {
                guardarOferta(equipo, estudios, vivienda);
            } else {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.tvCancelarOferta).setOnClickListener(v -> finish());
    }

    private void guardarOferta(String equipo, String estudios, String vivienda) {
        Map<String, Object> oferta = new HashMap<>();
        // Guardamos con Mayúsculas para que coincida con tu Firebase
        oferta.put("Equipo", equipo);
        oferta.put("Estudios", estudios);
        oferta.put("Vivienda", vivienda);

        // Usamos la colección "Oferta" (singular)
        db.collection("Oferta").document(idJugador).set(oferta)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "¡Oferta enviada con éxito!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error al enviar", Toast.LENGTH_SHORT).show());
    }
}