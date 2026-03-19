package com.ahb.futblink;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class PantallaRegistro extends AppCompatActivity {

    private EditText editNombre, editCorreo, editContraseña, editConfirmar, editFecha, editTelefono;
    private RadioGroup rgRol;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantalla_registro);

        // 1. Inicializar Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // 2. Referenciar las vistas del XML
        editNombre = findViewById(R.id.editTextNombre);
        editCorreo = findViewById(R.id.editTextCorreo);
        editContraseña = findViewById(R.id.editTextContraseña);
        editConfirmar = findViewById(R.id.editTextConfirmarContraseña);
        editFecha = findViewById(R.id.editTextFecha);
        editTelefono = findViewById(R.id.editTextTelefono);
        rgRol = findViewById(R.id.rgRol);

        Button btnRegistrarse = findViewById(R.id.btnRegistrarse);
        Button btnVolver = findViewById(R.id.btnVolverInicio);

        // 3. Configurar clics
        btnRegistrarse.setOnClickListener(v -> registrarUsuario());

        btnVolver.setOnClickListener(v -> finish()); // Cierra esta pantalla y vuelve al login
    }

    private void registrarUsuario() {
        String nombre = editNombre.getText().toString().trim();
        String correo = editCorreo.getText().toString().trim();
        String pass = editContraseña.getText().toString().trim();
        String confirmar = editConfirmar.getText().toString().trim();
        String fecha = editFecha.getText().toString().trim();
        String telefono = editTelefono.getText().toString().trim();

        // Determinar el rol seleccionado (El "robot" que escribe el String)
        final String rolSeleccionado = (rgRol.getCheckedRadioButtonId() == R.id.rbJugador) ? "Jugador" : "Club";

        // Validaciones básicas
        if (nombre.isEmpty() || correo.isEmpty() || pass.isEmpty() || !pass.equals(confirmar)) {
            Toast.makeText(this, "Por favor, completa los campos correctamente", Toast.LENGTH_SHORT).show();
            return;
        }

        // 4. Crear usuario en Firebase Auth
        mAuth.createUserWithEmailAndPassword(correo, pass).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                // Obtenemos el ID único generado por Firebase
                String uid = mAuth.getCurrentUser().getUid();

                // 5. Preparar los datos para la tabla "Usuario"
                Map<String, Object> datosUsuario = new HashMap<>();
                datosUsuario.put("Nombre", nombre);
                datosUsuario.put("Correo", correo);
                datosUsuario.put("Edad", fecha);
                datosUsuario.put("Teléfono", telefono);
                datosUsuario.put("rol", rolSeleccionado); // Se guarda el String automático

                // 6. Guardar en Firestore
                db.collection("Usuario").document(uid).set(datosUsuario)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Registro exitoso como " + rolSeleccionado, Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(this, PantallaInicio.class));
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(this, "Error al guardar datos", Toast.LENGTH_SHORT).show();
                        });
            } else {
                Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
