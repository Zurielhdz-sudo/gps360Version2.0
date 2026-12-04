
package uth.edu.mx.gps360version20.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import uth.edu.mx.gps360version20.R;
import uth.edu.mx.gps360version20.dto.Trayecto;

public class TrayectoAdapter extends RecyclerView.Adapter<TrayectoAdapter.TrayectoViewHolder> {

    public interface OnTrayectoClickListener {
        void onTrayecto(Trayecto trayecto);
    }

    public interface OnEliminarClickListener {
        void onEliminar(Trayecto trayecto);
    }

    private final List<Trayecto> trayectos;
    private final OnTrayectoClickListener listener;
    private final OnEliminarClickListener eliminarListener;

    public TrayectoAdapter(
            List<Trayecto> trayectos,
            OnTrayectoClickListener listener,
            OnEliminarClickListener eliminarListener) {

        this.trayectos = trayectos;
        this.listener = listener;
        this.eliminarListener = eliminarListener;
    }

    public static class TrayectoViewHolder extends RecyclerView.ViewHolder {

        TextView tvFechaHora;
        TextView tvTipoTransporte;
        TextView tvDistancia;
        TextView tvDuracion;
        TextView tvNombreTrayecto;
        Button btnEliminarTrayecto;

        public TrayectoViewHolder(@NonNull View itemView) {
            super(itemView);

            tvFechaHora = itemView.findViewById(R.id.tvFechaHora);
            tvTipoTransporte = itemView.findViewById(R.id.tvTipoTransporte);
            tvDistancia = itemView.findViewById(R.id.tvDistancia);
            tvDuracion = itemView.findViewById(R.id.tvDuracion);
            tvNombreTrayecto = itemView.findViewById(R.id.tvNombreTrayecto);
            btnEliminarTrayecto = itemView.findViewById(R.id.btnEliminarTrayecto);
        }
    }

    @NonNull
    @Override
    public TrayectoViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trayecto, parent, false);

        return new TrayectoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull TrayectoViewHolder holder, int position) {

        Trayecto trayecto = trayectos.get(position);

        // Nombre del trayecto
        String nombre = trayecto.getNombre();

        holder.tvNombreTrayecto.setText(
                nombre == null || nombre.trim().isEmpty()
                        ? "Trayecto sin nombre"
                        : nombre
        );

        // Fecha y hora
        holder.tvFechaHora.setText(
                formatearFecha(trayecto.getCreado_en())
        );

        // Tipo de transporte
        holder.tvTipoTransporte.setText("Trayecto GPS");

        // Distancia
        holder.tvDistancia.setText(
                String.format(
                        Locale.getDefault(),
                        "%.2f km",
                        trayecto.getDistancia_km()
                )
        );

        // Duración
        String duracion = trayecto.getDuracion();

        if (duracion == null || duracion.trim().isEmpty()) {
            holder.tvDuracion.setText("Duración no disponible");
        } else {
            holder.tvDuracion.setText(duracion);
        }

        // Abrir mapa al tocar la tarjeta
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTrayecto(trayecto);
            }
        });

        // Eliminar trayecto
        holder.btnEliminarTrayecto.setOnClickListener(v -> {
            if (eliminarListener != null) {
                eliminarListener.onEliminar(trayecto);
            }
        });
    }

    private String formatearFecha(String fechaOriginal) {

        if (fechaOriginal == null || fechaOriginal.trim().isEmpty()) {
            return "Fecha no disponible";
        }

        SimpleDateFormat formatoOriginal =
                new SimpleDateFormat(
                        "yyyy-MM-dd HH:mm:ss",
                        Locale.getDefault()
                );

        SimpleDateFormat formatoFinal =
                new SimpleDateFormat(
                        "dd/MM/yyyy · HH:mm",
                        Locale.getDefault()
                );

        try {
            Date fecha = formatoOriginal.parse(fechaOriginal);

            if (fecha != null) {
                return formatoFinal.format(fecha);
            }

        } catch (ParseException e) {
            return fechaOriginal;
        }

        return fechaOriginal;
    }

    @Override
    public int getItemCount() {
        return trayectos == null ? 0 : trayectos.size();
    }
}
