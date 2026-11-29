package com.example.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla principal (LEER): muestra en tiempo real todas las mascotas de la colección "mascotas".
 */
public class ListarActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private final List<Mascota> listaMascotas = new ArrayList<>();
    private MascotaAdapter adaptador;
    private TextView tvContador;
    private TextView tvVacio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        tvContador = findViewById(R.id.tvContador);
        tvVacio = findViewById(R.id.tvVacio);

        // RecyclerView: lista vertical + Adapter propio
        RecyclerView rvMascotas = findViewById(R.id.rvMascotas);
        rvMascotas.setLayoutManager(new LinearLayoutManager(this));
        adaptador = new MascotaAdapter(listaMascotas, mascota -> abrirDetalle(mascota));
        rvMascotas.setAdapter(adaptador);

        // Botón para agregar una mascota nueva
        Button btnAgregar = findViewById(R.id.btnAgregar);
        btnAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(this, AgregarActivity.class);
            startActivity(intent);
        });

        escucharMascotas();
    }

    // addSnapshotListener: Firestore avisa cada vez que la colección cambia (agregar, editar o eliminar),
    // así la lista se actualiza en tiempo real sin reiniciar la app
    private void escucharMascotas() {
        db.collection("mascotas")
                .orderBy("nombre")
                .addSnapshotListener(this, (value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error al cargar: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (value == null) {
                        return;
                    }

                    listaMascotas.clear();
                    for (QueryDocumentSnapshot documento : value) {
                        Mascota mascota = documento.toObject(Mascota.class);
                        mascota.setId(documento.getId()); // guardamos el ID del documento
                        listaMascotas.add(mascota);
                    }
                    adaptador.notifyDataSetChanged();

                    tvContador.setText("Mascotas registradas: " + listaMascotas.size());
                    if (listaMascotas.isEmpty()) {
                        tvVacio.setVisibility(View.VISIBLE);
                    } else {
                        tvVacio.setVisibility(View.GONE);
                    }
                });
    }

    // Se ejecuta al presionar una mascota de la lista
    private void abrirDetalle(Mascota mascota) {
        // Envío del ID del documento a VerActivity con putExtra
        Intent intent = new Intent(this, VerActivity.class);
        intent.putExtra("id_mascota", mascota.getId());
        startActivity(intent);
    }
}