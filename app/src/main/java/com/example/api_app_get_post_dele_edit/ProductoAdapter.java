package com.example.api_app_get_post_dele_edit;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public class ProductoAdapter extends ArrayAdapter<Producto> {

    public ProductoAdapter(Context context, List<Producto> productos) {
        super(context, 0, productos);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_producto, parent, false);
        }

        Producto producto = getItem(position);

        TextView txtId = convertView.findViewById(R.id.txtId);
        TextView txtProducto = convertView.findViewById(R.id.txtProducto);
        TextView txtPrecio = convertView.findViewById(R.id.txtPrecio);
        TextView txtCategoria = convertView.findViewById(R.id.txtCategoria);

        if (producto != null) {
            txtId.setText("ID: " + producto.getIdProducto());
            txtProducto.setText(producto.getProducto());
            txtPrecio.setText("$" + String.format("%.2f", producto.getPrecio()));
            txtCategoria.setText(producto.getCategoria());
        }

        return convertView;
    }
}