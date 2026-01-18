package com.grupo2.focusflow.controlador;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.grupo2.focusflow.ui.actividades.DeepworkActivity;
import com.grupo2.focusflow.ui.actividades.MostrarActividadActivity;
import com.grupo2.focusflow.ui.actividades.PomodoroActivity;
import com.grupo2.focusflow.R;
import com.grupo2.focusflow.ui.actividades.RegistrarAvanceActivity;
import com.grupo2.focusflow.modelo.gestoractividad.GestorActividades;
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


        // Asignar datos comunes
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


        // Lógica de visibilidad: Botón Avance
        // Solo visible si el avance es menor al 100%
        if (actividad.getAvance() < 100) {
            holder.btnProgress.setVisibility(View.VISIBLE);
        } else {
            holder.btnProgress.setVisibility(View.GONE);
        }

        // Lógica de visibilidad: Botones Académicos
        // Usamos polimorfismo para verificar el tipo de objeto
        if (actividad instanceof Academico && actividad.getAvance() < 100) {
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

        // configurar el botón de eliminar actividad para qeu salte una alerta si lo presionamos
        // Dentro de onBindViewHolder
        holder.btnDelete.setOnClickListener(v -> {
            // 1. OBTENER LA POSICIÓN REAL ACTUAL
            int currentPosition = holder.getBindingAdapterPosition();
            Context context = v.getContext();

            // 2. VALIDAR (Importante para evitar crashes si el usuario hace clics rápidos)
            if (currentPosition != RecyclerView.NO_POSITION) {
                Actividad act = listaActividades.get(currentPosition);

                View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_confirm, null);

                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setView(dialogView);

                final AlertDialog dialog = builder.create();
                dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_bg);


                TextView dialogMessage = dialogView.findViewById(R.id.dialog_message);
                Button btnYes = dialogView.findViewById(R.id.btn_dialog_yes);
                Button btnNo = dialogView.findViewById(R.id.btn_dialog_no);

                // personalizar mensaje
                String message = "¿Está seguro que desea eliminar la actividad\n" + act.getNombre() + "?";
                dialogMessage.setText(message);

                // Configurar botones
                btnYes.setOnClickListener(view -> {
                    int latestPos = holder.getBindingAdapterPosition();
                    if (latestPos != RecyclerView.NO_POSITION) {
                        // Lógica de eliminación que ya tenías (¡está perfecta!)
                        GestorActividades.getInstance(context).eliminarActividad(act, context);
                        listaActividades.remove(latestPos);
                        notifyItemRemoved(latestPos);
                        notifyItemRangeChanged(latestPos, listaActividades.size());
                    }
                    dialog.dismiss(); // Cerrar el diálogo
                });

                btnNo.setOnClickListener(view -> {
                    dialog.dismiss(); // Simplemente cerrar el diálogo
                });
                dialog.show();

            }
        });

        // configurar el boton de avance
        holder.btnProgress.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), RegistrarAvanceActivity.class);
            intent.putExtra("ACTIVIDAD", actividad);
            v.getContext().startActivity(intent);
        });

        // configurar el boton de Pomodoro
        holder.btnPomodoro.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), PomodoroActivity.class);
            intent.putExtra("ACTIVIDAD", actividad);
            v.getContext().startActivity(intent);
        });

        // configurar el boton de Deepwork
        holder.btnDeepwork.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), DeepworkActivity.class);
            intent.putExtra("ACTIVIDAD", actividad);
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