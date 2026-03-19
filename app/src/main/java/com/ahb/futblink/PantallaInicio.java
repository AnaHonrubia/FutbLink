package com.ahb.futblink;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class PantallaInicio extends AppCompatActivity {

    //Declaración de los objetos que se van a usar
    private EditText editTextCorreo, editTextPassword;
    private FirebaseAuth mAuth; // Para el login
    private FirebaseFirestore db; // Archivador donde estan las tablas

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantalla_inicio);

        // 1. Inicializar Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // 2. Referenciar vistas
        editTextCorreo = findViewById(R.id.editTextCorreo);
        editTextPassword = findViewById(R.id.editTextContrasena);
        Button btnEntrar = findViewById(R.id.btnEntrar);
        TextView btnRegistrarse = findViewById(R.id.btnRegistrarse);

        // 3. Lógica del botón Entrar
        btnEntrar.setOnClickListener(v -> {
            String correo = editTextCorreo.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();

            if (!correo.isEmpty() && !password.isEmpty()) { //Comprobamos que no estén vacíos
                loginUsuario(correo, password); //Si no estan vacios, llamamos a la función para conectar con la base de datos
            } else {
                Toast.makeText(this, "Por favor, rellena todos los campos", Toast.LENGTH_SHORT).show();
            }
        });

        // 4. Ir a Registro (Cambiamos el botón por un texto clickeable, queda más moderno)
        btnRegistrarse.setOnClickListener(v -> {
            startActivity(new Intent(PantallaInicio.this, PantallaRegistro.class)); //Navega hasta la pantalla registro
        });
    }

    //La app se comunica con la base de datos para validar los datos
    private void loginUsuario(String correo, String password) {
        mAuth.signInWithEmailAndPassword(correo, password) //Verifica si el correo/contraseña existe en la base de datos
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Login correcto, ahora comprobamos quién es (Jugador o Club)
                        comprobarRolYRedirigir();
                    } else {
                        Toast.makeText(this, "Error: Datos incorrectos", Toast.LENGTH_SHORT).show();
                    }
                });
    }
    //Leer los datos de la tabla "Usuario" y redirigir a la pantalla correspondiente
    private void comprobarRolYRedirigir() {
        // Verificamos que realmente haya un usuario logueado para evitar el cierre
        if (mAuth.getCurrentUser() == null) return;

        String uid = mAuth.getCurrentUser().getUid();

        db.collection("Usuario").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String rol = documentSnapshot.getString("rol");

                        // Si el rol es nulo, evitamos que la app se rompa
                        if (rol == null) {
                            Toast.makeText(this, "Error: Usuario sin rol asignado", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        Intent intent;
                        // Comparamos ignorando mayúsculas/minúsculas para evitar errores
                        if (rol.equalsIgnoreCase("Club") || rol.equalsIgnoreCase("Ojeador")) {
                            intent = new Intent(this, PantallaPrincipalClub.class);
                        } else {
                            intent = new Intent(this, PantallaUsuario.class);
                        }

                        startActivity(intent);
                        finish(); // Cerramos el login
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error de red: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}