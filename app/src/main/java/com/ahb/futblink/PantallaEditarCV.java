package com.ahb.futblink;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class PantallaEditarCV extends AppCompatActivity {

    private EditText etEquipo, etAltura;
    private Spinner spinnerPosicion, spinnerCategoria;
    private RadioGroup rgPierna;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantalla_editar_cv);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        etEquipo = findViewById(R.id.etEquipoActual);
        etAltura = findViewById(R.id.etAltura);
        spinnerPosicion = findViewById(R.id.spinnerPosicion);
        spinnerCategoria = findViewById(R.id.spinnerCategoria);
        rgPierna = findViewById(R.id.rgPierna);

        // Spinner Posiciones
        String[] posiciones = {"Portero", "Defensa", "Centrocampista", "Delantero"};
        ArrayAdapter<String> adapterPos = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, posiciones);
        spinnerPosicion.setAdapter(adapterPos);

        // Spinner Categorías
        String[] categorias = {"Alevín", "Infantil", "Cadete", "Juvenil", "Senior"};
        ArrayAdapter<String> adapterCat = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categorias);
        spinnerCategoria.setAdapter(adapterCat);

        findViewById(R.id.btnGuardarCV).setOnClickListener(v -> guardarCV());
    }

    private void guardarCV() {
        String uid = mAuth.getCurrentUser().getUid();
        String equipo = etEquipo.getText().toString();
        String altura = etAltura.getText().toString();
        String posicion = spinnerPosicion.getSelectedItem().toString();
        String categoria = spinnerCategoria.getSelectedItem().toString();
        String pierna = (rgPierna.getCheckedRadioButtonId() == R.id.rbDiestro) ? "Diestro" : "Zurdo";

        Map<String, Object> cv = new HashMap<>();
        cv.put("equipo", equipo);
        cv.put("posicion", posicion);
        cv.put("categoria", categoria);
        cv.put("pierna", pierna);
        cv.put("altura", altura);

        db.collection("Curriculum").document(uid).set(cv)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Currículum guardado correctamente", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show());
    }
}