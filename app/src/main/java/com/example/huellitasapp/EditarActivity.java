package com.example.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * EditarActivity (ACTUALIZAR): recibe el ID del documento, carga los datos actuales
 * en el formulario y guarda los cambios en Firestore con update.
 */
public class EditarActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private String idMascota;

    private TextView tvIdDocumento;
    private EditText etNombre;
    private EditText etEdad;
    private EditText etDescripcion;
    private Spinner spEspecie;
    private Spinner spEstado;
    private CheckBox cbVacunado;
    private Button btnGuardar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_editar);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        tvIdDocumento = findViewById(R.id.tvIdDocumento);
        etNombre = findViewById(R.id.etNombre);
        etEdad = findViewById(R.id.etEdad);
        etDescripcion = findViewById(R.id.etDescripcion);
        spEspecie = findViewById(R.id.spEspecie);
        spEstado = findViewById(R.id.spEstado);
        cbVacunado = findViewById(R.id.cbVacunado);
        btnGuardar = findViewById(R.id.btnGuardar);

        ArrayAdapter<String> adaptadorEspecies = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Mascota.ESPECIES);
        adaptadorEspecies.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEspecie.setAdapter(adaptadorEspecies);

        ArrayAdapter<String> adaptadorEstados = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Mascota.ESTADOS);
        adaptadorEstados.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEstado.setAdapter(adaptadorEstados);

        // 1. Recibir el ID del documento enviado desde VerActivity
        idMascota = getIntent().getStringExtra("id_mascota");
        if (idMascota == null) {
            Toast.makeText(this, "No se recibió el ID de la mascota", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        tvIdDocumento.setText("ID del documento: " + idMascota);

        // 2. Cargar los datos actuales en el formulario
        cargarDatos();

        // 3. Guardar los cambios con update
        btnGuardar.setOnClickListener(v -> actualizarMascota());
    }

    private void cargarDatos() {
        db.collection("mascotas").document(idMascota)
                .get()
                .addOnSuccessListener(documento -> {
                    Mascota mascota = documento.toObject(Mascota.class);
                    if (mascota == null) {
                        Toast.makeText(this, "La mascota ya no existe", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                    etNombre.setText(mascota.getNombre());
                    etEdad.setText(String.valueOf(mascota.getEdad()));
                    etDescripcion.setText(mascota.getDescripcion());
                    cbVacunado.setChecked(mascota.isVacunado());
                    spEspecie.setSelection(posicionEn(Mascota.ESPECIES, mascota.getEspecie()));
                    spEstado.setSelection(posicionEn(Mascota.ESTADOS, mascota.getEstado()));
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error al cargar: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    // Busca en qué posición del Spinner está el valor guardado
    private int posicionEn(String[] opciones, String valor) {
        for (int i = 0; i < opciones.length; i++) {
            if (opciones[i].equals(valor)) {
                return i;
            }
        }
        return 0;
    }

    private void actualizarMascota() {
        String nombre = etNombre.getText().toString().trim();
        String textoEdad = etEdad.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();

        if (nombre.isEmpty()) {
            etNombre.setError("Ingresa el nombre");
            etNombre.requestFocus();
            Toast.makeText(this, "Falta el nombre", Toast.LENGTH_SHORT).show();
            return;
        }
        if (textoEdad.isEmpty()) {
            etEdad.setError("Ingresa la edad");
            etEdad.requestFocus();
            Toast.makeText(this, "Falta la edad", Toast.LENGTH_SHORT).show();
            return;
        }
        if (descripcion.isEmpty()) {
            etDescripcion.setError("Ingresa una descripción");
            etDescripcion.requestFocus();
            Toast.makeText(this, "Falta la descripción", Toast.LENGTH_SHORT).show();
            return;
        }

        // Campos que se van a actualizar en el documento
        Map<String, Object> cambios = new HashMap<>();
        cambios.put("nombre", nombre);
        cambios.put("especie", spEspecie.getSelectedItem().toString());
        cambios.put("edad", Integer.parseInt(textoEdad));
        cambios.put("vacunado", cbVacunado.isChecked());
        cambios.put("estado", spEstado.getSelectedItem().toString());
        cambios.put("descripcion", descripcion);

        btnGuardar.setEnabled(false);

        db.collection("mascotas").document(idMascota)
                .update(cambios)
                .addOnSuccessListener(nada -> {
                    Toast.makeText(this, "Mascota actualizada", Toast.LENGTH_SHORT).show();
                    volverAlListado();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "No se pudo actualizar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    btnGuardar.setEnabled(true);
                });
    }

    // Vuelve a ListarActivity cerrando las pantallas que quedaron encima
    private void volverAlListado() {
        Intent intent = new Intent(this, ListarActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}