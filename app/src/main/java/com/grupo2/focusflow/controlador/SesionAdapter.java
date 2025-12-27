package com.grupo2.focusflow.controlador;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.grupo2.focusflow.R;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.sesion.SesionTrabajo;

import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SesionAdapter extends RecyclerView.Adapter<SesionAdapter.SesionViewHolder> {

    private ArrayList<SesionTrabajo> lista;
    private DateTimeFormatter formatterModerno = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public SesionAdapter(ArrayList<SesionTrabajo> lista) {
        this.lista = lista;
    }

    @NonNull
    @Override
    public SesionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sesion, parent, false);
        return new SesionViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull SesionViewHolder holder, int position) {
        SesionTrabajo s = lista.get(position);
        // --- CORRECCIÓN PARA LOCALDATE ---
        if (s.getFecha() != null) {
            // LocalDate se formatea así:
            String fechaStr = s.getFecha().format(formatterModerno);
            holder.tvFecha.setText(fechaStr);
        } else {
            holder.tvFecha.setText("Sin Fecha");
        }
        holder.tvTecnica.setText(s.getTecnica()); // Asegúrate que tu modelo tenga 'tecnica'
        holder.tvDuracion.setText(String.valueOf(s.getMinutosTrabajados()));
    }

    @Override
    public int getItemCount() { return lista.size(); }

    public static class SesionViewHolder extends RecyclerView.ViewHolder {
        TextView tvFecha, tvTecnica, tvDuracion;

        public SesionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFecha = itemView.findViewById(R.id.colFecha);
            tvTecnica = itemView.findViewById(R.id.colTecnica);
            tvDuracion = itemView.findViewById(R.id.colDuracion);
        }
    }
}