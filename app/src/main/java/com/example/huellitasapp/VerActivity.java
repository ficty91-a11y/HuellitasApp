package com.example.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

/**
 * VerActivity (DETALLE y ELIMINAR): recibe el ID del documento, lo consulta en Firestore,
 * muestra todos sus campos y permite ir a Editar o Eliminar (con confirmación).
 */
public class VerActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String idMascota;
    private String nombreMascota = "";

    private TextView tvNombre;
    private TextView tvIdDocumento;
    private TextView tvEspecie;
    private TextView tvEdad;
    private TextView tvVacunado;
    private TextView tvEstado;
    private TextView tvDescripcion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ver);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        tvNombre = findViewById(R.id.tvNombre);
        tvIdDocumento = findViewById(R.id.tvIdDocumento);
        tvEspecie = findViewById(R.id.tvEspecie);
        tvEdad = findViewById(R.id.tvEdad);
        tvVacunado = findViewById(R.id.tvVacunado);
        tvEstado = findViewById(R.id.tvEstado);
        tvDescripcion = findViewById(R.id.tvDescripcion);

        // 1. Recibir el ID del documento enviado desde ListarActivity
        idMascota = getIntent().getStringExtra("id_mascota");
        if (idMascota == null) {
            Toast.makeText(this, "No se recibió el ID de la mascota", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        tvIdDocumento.setText("ID del documento: " + idMascota);

        // 2. Consultar el documento en Firestore
        cargarMascota();

        // 3. Botón Editar: envía el mismo ID a EditarActivity
        Button btnEditar = findViewById(R.id.btnEditar);
        btnEditar.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditarActivity.class);
            intent.putExtra("id_mascota", idMascota);
            startActivity(intent);
        });

        // 4. Botón Eliminar: primero pide confirmación
        Button btnEliminar = findViewById(R.id.btnEliminar);
        btnEliminar.setOnClickListener(v -> confirmarEliminacion());
    }

    private void cargarMascota() {
        db.collection("mascotas").document(idMascota)
                .get()
                .addOnSuccessListener(documento -> {
                    if (!documento.exists()) {
                        Toast.makeText(this, "La mascota ya no existe", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                    Mascota mascota = documento.toObject(Mascota.class);
                    if (mascota != null) {
                        mostrarDatos(mascota);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al cargar: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void mostrarDatos(Mascota mascota) {
        nombreMascota = mascota.getNombre();
        tvNombre.setText(mascota.getNombre());
        tvEspecie.setText("Especie: " + mascota.getEspecie());
        tvEdad.setText("Edad: " + mascota.getEdad() + (mascota.getEdad() == 1 ? " año" : " años"));
        tvVacunado.setText("Vacunado: " + (mascota.isVacunado() ? "Sí" : "No"));
        tvEstado.setText("Estado: " + mascota.getEstado());
        tvDescripcion.setText("Descripción: " + mascota.getDescripcion());
    }

    // ---------- ELIMINAR (con confirmación) ----------
    private void confirmarEliminacion() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar mascota")
                .setMessage("¿Seguro que quieres eliminar a " + nombreMascota + "? Esta acción no se puede deshacer.")
                .setPositiveButton("Eliminar", (dialogo, boton) -> eliminarMascota())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarMascota() {
        db.collection("mascotas").document(idMascota)
                .delete()
                .addOnSuccessListener(nada -> {
                    Toast.makeText(this, "Mascota eliminada", Toast.LENGTH_SHORT).show();
                    volverAlListado();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "No se pudo eliminar: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    // Vuelve a ListarActivity cerrando las pantallas que quedaron encima
    private void volverAlListado() {
        Intent intent = new Intent(this, ListarActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}