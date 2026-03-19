package com.ahb.futblink;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

public class PantallaPrincipalClub extends AppCompatActivity {

    private RecyclerView rvJugadores;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    // Lista para guardar los nombres de los jugadores que encontremos
    private List<String> listaNombres = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pantalla_principal_club);

        // 1. Inicializamos Firebase y las vistas
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        rvJugadores = findViewById(R.id.rvJugadores);
        Button btnCerrarSesion = findViewById(R.id.btnCerrarSesionClub);

        // 2. Configuramos el RecyclerView (cómo se debe mostrar la lista)
        rvJugadores.setLayoutManager(new LinearLayoutManager(this));

        // 3. Llamamos a la función para buscar jugadores en la base de datos
        obtenerJugadoresDeFirebase();

        // 4. Configurar botón de cerrar sesión
        btnCerrarSesion.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(this, PantallaInicio.class));
            finish();
        });
    }
    //Elegir jugadores de la base de datos

    private List<String> listaIds = new ArrayList<>();

    private void obtenerJugadoresDeFirebase() {
        db.collection("Usuario")
                .whereEqualTo("rol", "Jugador")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        listaNombres.clear();
                        listaIds.clear(); // Limpiamos ambas listas

                        for (com.google.firebase.firestore.QueryDocumentSnapshot document : task.getResult()) {
                            listaNombres.add(document.getString("Nombre"));
                            listaIds.add(document.getId()); // Guardamos el ID del documento
                        }

                        // Pasamos ambas listas al adaptador corregido
                        ElegirJugadores adapter = new ElegirJugadores(listaNombres, listaIds);
                        rvJugadores.setAdapter(adapter);

                    }
                });
    }
}