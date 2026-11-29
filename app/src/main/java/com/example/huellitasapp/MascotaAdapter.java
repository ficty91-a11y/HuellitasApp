package com.example.huellitasapp;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter propio del RecyclerView: pone los datos de cada Mascota en una tarjeta item_mascota.xml.
 */
public class MascotaAdapter extends RecyclerView.Adapter<MascotaAdapter.MascotaViewHolder> {

    // Avisa a ListarActivity qué mascota se presionó
    public interface OnMascotaClickListener {
        void onMascotaClick(Mascota mascota);
    }

    private final List<Mascota> mascotas;
    private final OnMascotaClickListener listener;

    public MascotaAdapter(List<Mascota> mascotas, OnMascotaClickListener listener) {
        this.mascotas = mascotas;
        this.listener = listener;
    }

    // 1) Crea la vista de una tarjeta a partir de item_mascota.xml
    @NonNull
    @Override
    public MascotaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mascota, parent, false);
        return new MascotaViewHolder(vista);
    }

    // 2) Llena la tarjeta con los datos de la mascota en esa posición
    @Override
    public void onBindViewHolder(@NonNull MascotaViewHolder holder, int position) {
        Mascota mascota = mascotas.get(position);

        holder.tvNombre.setText(mascota.getNombre());
        holder.tvEspecieEdad.setText(mascota.getEspecie() + " · " + mascota.getEdad()
                + (mascota.getEdad() == 1 ? " año" : " años"));
        holder.tvVacunado.setText(mascota.isVacunado() ? "✓ Vacunado" : "✗ Sin vacunas");
        holder.tvDescripcion.setText(mascota.getDescripcion());

        // Color del estado: verde = Disponible, naranjo = En proceso, gris = Adoptado
        String estado = mascota.getEstado();
        holder.tvEstado.setText(estado);
        if ("Disponible".equals(estado)) {
            holder.tvEstado.setTextColor(Color.parseColor("#2E7D32"));
        } else if ("En proceso".equals(estado)) {
            holder.tvEstado.setTextColor(Color.parseColor("#EF6C00"));
        } else {
            holder.tvEstado.setTextColor(Color.parseColor("#757575"));
        }

        // Al presionar la tarjeta se entrega la mascota (con su id) a ListarActivity
        holder.itemView.setOnClickListener(v -> listener.onMascotaClick(mascota));
    }

    // 3) Cantidad de tarjetas
    @Override
    public int getItemCount() {
        return mascotas.size();
    }

    // Guarda las vistas de una tarjeta para no buscarlas cada vez
    static class MascotaViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre;
        TextView tvEstado;
        TextView tvEspecieEdad;
        TextView tvVacunado;
        TextView tvDescripcion;

        MascotaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvEstado = itemView.findViewById(R.id.tvEstado);
            tvEspecieEdad = itemView.findViewById(R.id.tvEspecieEdad);
            tvVacunado = itemView.findViewById(R.id.tvVacunado);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcion);
        }
    }
}