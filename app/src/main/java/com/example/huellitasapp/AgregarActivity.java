package com.example.huellitasapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

/**
 * AgregarActivity (CREAR): registra una mascota nueva en la colección "mascotas" de Firestore.
 */
public class AgregarActivity extends AppCompatActivity {

    private FirebaseFirestore db;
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
        setContentView(R.layout.activity_agregar);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        etNombre = findViewById(R.id.etNombre);
        etEdad = findViewById(R.id.etEdad);
        etDescripcion = findViewById(R.id.etDescripcion);
        spEspecie = findViewById(R.id.spEspecie);
        spEstado = findViewById(R.id.spEstado);
        cbVacunado = findViewById(R.id.cbVacunado);
        btnGuardar = findViewById(R.id.btnGuardar);

        // Opciones de los Spinner (están en Mascota.ESPECIES y Mascota.ESTADOS)
        ArrayAdapter<String> adaptadorEspecies = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Mascota.ESPECIES);
        adaptadorEspecies.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEspecie.setAdapter(adaptadorEspecies);

        ArrayAdapter<String> adaptadorEstados = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Mascota.ESTADOS);
        adaptadorEstados.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEstado.setAdapter(adaptadorEstados);

        btnGuardar.setOnClickListener(v -> guardarMascota());
    }

    private void guardarMascota() {
        // 1. Leer lo que escribió el usuario
        String nombre = etNombre.getText().toString().trim();
        String textoEdad = etEdad.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        String especie = spEspecie.getSelectedItem().toString();
        String estado = spEstado.getSelectedItem().toString();
        boolean vacunado = cbVacunado.isChecked();

        // 2. Validar los campos obligatorios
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
        int edad = Integer.parseInt(textoEdad);

        // 3. Registrar en Firestore con add (el ID del documento lo genera Firestore)
        Mascota nueva = new Mascota(nombre, especie, edad, vacunado, estado, descripcion);
        btnGuardar.setEnabled(false); // evita guardar dos veces

        db.collection("mascotas")
                .add(nueva)
                .addOnSuccessListener(documento -> {
                    Toast.makeText(this, "Mascota registrada correctamente", Toast.LENGTH_SHORT).show();
                    finish(); // vuelve a la lista, que se actualiza sola
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "No se pudo registrar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    btnGuardar.setEnabled(true);
                });
    }
}