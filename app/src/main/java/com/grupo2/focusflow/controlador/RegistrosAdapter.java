package com.grupo2.focusflow.controlador;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;


import com.grupo2.focusflow.R;
import com.grupo2.focusflow.modelo.hidratacion.Registro;

import java.util.ArrayList;
import java.util.List;

public class RegistrosAdapter extends RecyclerView.Adapter<RegistrosAdapter.VH> {

    private final List<Registro> data = new ArrayList<>();

    /**
     * Listener para cuando el usuario toca un registro.
     * Lo usamos para abrir un diálogo y (si confirma) eliminarlo.
     */
    public interface OnRegistroClickListener {
        void onRegistroClick(Registro registro);
    }

    private OnRegistroClickListener listener;

    /**
     * Permite que la Activity (MainActivity) reciba el evento de click.
     */
    public void setOnRegistroClickListener(OnRegistroClickListener listener) {
        this.listener = listener;
    }

    // Actualiza toda la lista (lo usaremos al volver de RegistroActivity y al abrir la app)
    public void setData(List<Registro> nuevos) {
        data.clear();
        if (nuevos != null) data.addAll(nuevos);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_registro, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Registro r = data.get(position);

        // Usamos el formato EXACTO definido en el modelo:
        // "250 ml - 10:30 AM"
        holder.tvItem.setText(r.getTextoParaLista());

        // CLICK: al tocar un registro, notificamos a la Activity
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onRegistroClick(r);
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvItem;

        VH(@NonNull View itemView) {
            super(itemView);
            tvItem = itemView.findViewById(R.id.tvItemRegistro);
        }
    }
}
