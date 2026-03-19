package com.ahb.futblink;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ElegirJugadores extends RecyclerView.Adapter<ElegirJugadores.JugadorViewHolder> {

    private List<String> listaNombres;
    private List<String> listaIds; // Añadimos esta lista para los IDs

    // Actualizamos el constructor para que reciba ambas listas
    public ElegirJugadores(List<String> listaNombres, List<String> listaIds) {
        this.listaNombres = listaNombres;
        this.listaIds = listaIds;
    }

    @NonNull
    @Override
    public JugadorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_jugador, parent, false);
        return new JugadorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JugadorViewHolder holder, int position) {
        String nombre = listaNombres.get(position);
        String idJugador = listaIds.get(position); // Ahora sí funcionará

        holder.tvNombre.setText(nombre);

        // Al pulsar en un jugador de la lista, vamos a sus detalles
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), PantallaDetallesJugador.class);
            intent.putExtra("idJugador", idJugador); // Pasamos el UID a la siguiente pantalla
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return listaNombres.size();
    }

    public static class JugadorViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre;
        public JugadorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreJugadorLista);
        }
    }
}
