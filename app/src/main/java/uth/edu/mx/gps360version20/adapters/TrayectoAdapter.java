
package uth.edu.mx.gps360version20.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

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

    private final List<Trayecto> trayectos;
    private final OnTrayectoClickListener listener;

    public TrayectoAdapter(
            List<Trayecto> trayectos,
            OnTrayectoClickListener listener) {

        this.trayectos = trayectos;
        this.listener = listener;
    }

    static class TrayectoViewHolder extends RecyclerView.ViewHolder {

        TextView tvNombre;
        TextView tvDetalle;

        TrayectoViewHolder(@NonNull View itemView) {
            super(itemView);

            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvDetalle = itemView.findViewById(R.id.tvDetalle);
        }
    }

    @NonNull
    @Override
    public TrayectoViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trayecto, parent, false);

        return new TrayectoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(
            @NonNull TrayectoViewHolder holder,
            int position) {

        Trayecto t = trayectos.get(position);

        holder.tvNombre.setText(t.getNombre());

        String fecha = "Fecha no disponible";

        if (t.getFecha_creacion() != null
                && !t.getFecha_creacion().isEmpty()) {

            try {
                SimpleDateFormat entrada =
                        new SimpleDateFormat(
                                "yyyy-MM-dd HH:mm:ss",
                                Locale.getDefault()
                        );

                SimpleDateFormat salida =
                        new SimpleDateFormat(
                                "dd/MM/yyyy HH:mm",
                                Locale.getDefault()
                        );

                Date fechaConvertida =
                        entrada.parse(t.getFecha_creacion());

                if (fechaConvertida != null) {
                    fecha = salida.format(fechaConvertida);
                }

            } catch (ParseException e) {
                fecha = t.getFecha_creacion();
            }
        }

        holder.tvDetalle.setText(
                "Fecha de captura: " + fecha +
                        "\nPuntos registrados: " + t.getPuntos()
        );

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTrayecto(t);
            }
        });
    }

    @Override
    public int getItemCount() {
        return trayectos != null ? trayectos.size() : 0;
    }
}
