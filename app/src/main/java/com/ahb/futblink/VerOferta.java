package com.ahb.futblink;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class VerOferta extends AppCompatActivity {

    private TextView tvDetalle;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver_oferta);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        tvDetalle = findViewById(R.id.tvDetalleOferta);

        String miUid = mAuth.getCurrentUser().getUid();

        // Buscamos en "Oferta" (singular) y campos con Mayúscula inicial
        db.collection("Oferta").document(miUid).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                String msg = "EQUIPO: " + doc.getString("Equipo") + "\n\n" +
                        "ESTUDIOS: " + doc.getString("Estudios") + "\n\n" +
                        "VIVIENDA: " + doc.getString("Vivienda");
                tvDetalle.setText(msg);
            } else {
                tvDetalle.setText("No tienes ofertas pendientes."); // Mensaje si está vacío
            }
        });

        // Botón para contactar por correo
        findViewById(R.id.btnAceptarOferta).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:club@ejemplo.com"));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Interés en la oferta - FutbLink");
            startActivity(intent);
        });
    }
}
