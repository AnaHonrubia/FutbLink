package com.ahb.futblink;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class PantallaUsuario extends AppCompatActivity {

    private TextView tvBienvenida;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantalla_usuario);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        tvBienvenida = findViewById(R.id.tvBienvenidaJugador);

        // Recuperar el nombre del jugador para darle la bienvenida
        obtenerDatosJugador();

        // Configurar botones de la pantalla
        findViewById(R.id.btnEditarCV).setOnClickListener(v ->
                startActivity(new Intent(this, PantallaEditarCV.class)));

        findViewById(R.id.btnSubirVideo).setOnClickListener(v -> {
            android.util.Log.d("FUTBLINK_TEST", "¡Botón pulsado correctamente!");
            startActivity(new Intent(this, PantallaVideo.class));
        });

        findViewById(R.id.btnVerOfertas).setOnClickListener(v ->
                startActivity(new Intent(this, VerOferta.class)));

        findViewById(R.id.btnCerrarSesionJugador).setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(PantallaUsuario.this, PantallaInicio.class));
            finish();
        });
    }

    private void obtenerDatosJugador() {
        String uid = mAuth.getCurrentUser().getUid();
        db.collection("Usuario").document(uid).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String nombreCompleto = documentSnapshot.getString("Nombre");

                if (nombreCompleto != null && !nombreCompleto.isEmpty()) {
                    // Dividimos el nombre por espacios y cogemos la primera posición [0]
                    String primerNombre = nombreCompleto.split(" ")[0];
                    tvBienvenida.setText("Hola, " + primerNombre);
                }
            }
        });
    }
}
