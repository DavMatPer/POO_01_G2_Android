package com.grupo2.focusflow.controlador;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.grupo2.focusflow.MostrarActividadActivity;
import com.grupo2.focusflow.R;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Academico;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Actividad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Personal;

import java.util.List;

/**
 * Adaptador para la lista de actividdades
 */
public class ActividadAdapter extends RecyclerView.Adapter<ActividadAdapter.ActividadViewHolder> {

    private List<Actividad> listaActividades;

    public ActividadAdapter(List<Actividad> listaActividades) {
    this.listaActividades = listaActividades;
    }

    @NonNull
    @Override
    public ActividadViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflamos el diseño de la tarjeta que creamos anteriormente
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_actividad, parent, false);
        return new ActividadViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ActividadViewHolder holder, int position) {
        Actividad actividad = listaActividades.get(position);

        // 1. Asignar datos comunes [cite: 95]
        holder.tvID.setText("ID: " + actividad.getId());
        holder.tvName.setText("Nombre: " + actividad.getNombre());
        holder.tvDate.setText("Fecha: " + actividad.getFechaLimite());
        holder.tvPriority.setText("Prioridad: " + actividad.getPrioridad());
        holder.tvProgress.setText("Avance: " + actividad.getAvance() + "%");

        if ( actividad instanceof  Academico) {
            holder.tvType.setText("Tipo: " + actividad.getTipo().name());
            holder.tvType.setVisibility(View.VISIBLE);
        } else {
            String place = ((Personal) actividad).getLugar();
            holder.tvType.setText("Lugar: "+ place);
            holder.tvType.setVisibility(View.VISIBLE);
        }


        // 2. Lógica de visibilidad: Botón Avance [cite: 26]
        // Solo visible si el avance es menor al 100%
        if (actividad.getAvance() < 100) {
            holder.btnProgress.setVisibility(View.VISIBLE);
        } else {
            holder.btnProgress.setVisibility(View.GONE);
        }

        // 3. Lógica de visibilidad: Botones Académicos [cite: 11, 40]
        // Usamos polimorfismo para verificar el tipo de objeto
        if (actividad instanceof Academico) {
            holder.llBtnAcademic.setVisibility(View.VISIBLE);
        } else {
            holder.llBtnAcademic.setVisibility(View.GONE);
        }

        // Aquí programarás los eventos de clic más adelante
        holder.btnDetails.setOnClickListener(v -> {
            Intent intent  = new Intent(v.getContext(), MostrarActividadActivity.class);

            // enviamos el objeto actividad
            intent.putExtra("ACTIVIDAD", actividad);

            // iniciar proxima pantalla
            v.getContext().startActivity(intent);
        });


    }

    @Override
    public int getItemCount() {
        return listaActividades.size();
    }

    /**
     * ViewHolder que mantiene las referencias a las vistas del XML.
     */
    public static class ActividadViewHolder extends RecyclerView.ViewHolder {
        TextView tvID, tvName, tvDate, tvPriority, tvProgress, tvType;
        Button btnDetails, btnProgress, btnDelete, btnPomodoro, btnDeepwork;
        LinearLayout llBtnAcademic;

        public ActividadViewHolder(@NonNull View itemView) {
            super(itemView);
            tvID = itemView.findViewById(R.id.tvID);
            tvName = itemView.findViewById(R.id.tvName);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            tvProgress = itemView.findViewById(R.id.tvProgress);
            tvType = itemView.findViewById(R.id.tvType);
            btnDetails = itemView.findViewById(R.id.btnDetails);
            btnProgress = itemView.findViewById(R.id.btnProgress);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnPomodoro = itemView.findViewById(R.id.btnPomodoro);
            btnDeepwork = itemView.findViewById(R.id.btnDeepwork);
            llBtnAcademic = itemView.findViewById(R.id.llBtnAcademic);
        }
    }
}