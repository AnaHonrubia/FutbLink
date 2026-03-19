package com.ahb.futblink;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class PantallaVideo extends AppCompatActivity {

    private EditText etEnlace, etDescripcion;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantalla_video);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etEnlace = findViewById(R.id.etEnlaceVideo);
        etDescripcion = findViewById(R.id.etDescripcionVideo);
        Button btnGuardar = findViewById(R.id.btnGuardarVideo);
        TextView tvCancelar = findViewById(R.id.tvCancelarVideo);

        btnGuardar.setOnClickListener(v -> {
            String url = etEnlace.getText().toString().trim();
            String descripcion = etDescripcion.getText().toString().trim();

            if (url.isEmpty() || descripcion.isEmpty()) {
                Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show();
            } else {
                guardarVideoCompleto(url, descripcion);
            }
        });

        tvCancelar.setOnClickListener(v -> finish());
    }

    private void guardarVideoCompleto(String url, String descripcion) {
        String uid = mAuth.getCurrentUser().getUid();

        // Obtener fecha actual formateada (día/mes/año)
        String fechaSubida = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

        Map<String, Object> videoData = new HashMap<>();
        videoData.put("url", url);
        videoData.put("descripcion", descripcion);
        videoData.put("fecha", fechaSubida);

        db.collection("Video").document(uid)
                .set(videoData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Datos guardados en la nube", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
                });
    }
}
