package com.example.api_app_get_post_dele_edit;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.StrictMode;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    ListView listView;
    ArrayList<Producto> listaproductos=new ArrayList<>();
    private final String apiUrl="https://fakestoreapi.com/products";
    EditText txtProducto, txtPrecio, txtCategoria, txtDescripcion;
    Button btnAgregar;
    ProductoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.listViewProductos);
        txtProducto = findViewById(R.id.txtProducto);
        txtPrecio = findViewById(R.id.txtPrecio);
        txtCategoria = findViewById(R.id.txtCategoria);
        txtDescripcion = findViewById(R.id.txtDescripcion);
        btnAgregar = findViewById(R.id.btnAgregar);

        // Permitir operaciones de red (solo para desarrollo - NO usar en producción)
        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().permitNetwork().build());

        cargarProductos();

        // Listener para agregar producto
        btnAgregar.setOnClickListener(v -> agregarProducto());

        // Listener para editar/eliminar al hacer clic en un item
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Producto producto = listaproductos.get(position);
            mostrarDialogoOpciones(producto, position);
        });


        
    }

    private void cargarProductos() {
        new Thread(() -> {
            try {
                URL url = new URL(apiUrl);
                HttpURLConnection con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("GET");
                con.setConnectTimeout(10000);
                con.setReadTimeout(10000);

                int responseCode = con.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(con.getInputStream()));
                    StringBuilder respuesta = new StringBuilder();
                    String linea;

                    while ((linea = reader.readLine()) != null) {
                        respuesta.append(linea);
                    }
                    reader.close();

                    // Parsear JSON
                    JSONArray array = new JSONArray(respuesta.toString());
                    listaproductos.clear();

                    for (int i = 0; i < array.length(); i++) {
                        JSONObject obj = array.getJSONObject(i);

                        Producto producto = new Producto();
                        producto.setIdProducto(obj.getInt("id"));
                        producto.setProducto(obj.getString("title"));
                        producto.setPrecio(obj.getDouble("price"));
                        producto.setCategoria(obj.getString("category"));
                        producto.setDescripcion(obj.optString("description", "Sin descripción"));

                        listaproductos.add(producto);
                    }

                    // Actualizar UI en el hilo principal
                    runOnUiThread(() -> {
                        adapter = new ProductoAdapter(MainActivity.this, listaproductos);
                        listView.setAdapter(adapter);
                        Toast.makeText(MainActivity.this,
                                "Cargados: " + listaproductos.size() + " productos",
                                Toast.LENGTH_SHORT).show();
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this,
                            "Error al cargar: " + responseCode, Toast.LENGTH_LONG).show());
                }
                con.disconnect();

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this,
                        "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                e.printStackTrace();
            }
        }).start();
    }

    // ==================== AGREGAR PRODUCTO (POST) ====================
    // En MainActivity.java

    private void agregarProducto() {
        String titulo = txtProducto.getText().toString().trim();
        String precioStr = txtPrecio.getText().toString().trim();
        String categoria = txtCategoria.getText().toString().trim();
        String descripcion = txtDescripcion.getText().toString().trim();

        if (titulo.isEmpty() || precioStr.isEmpty() || categoria.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                URL url = new URL(apiUrl);
                HttpURLConnection con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("POST");
                con.setRequestProperty("Content-Type", "application/json; utf-8");
                con.setRequestProperty("Accept", "application/json");
                con.setDoOutput(true);
                con.setConnectTimeout(10000);

                JSONObject nuevoProducto = new JSONObject();
                nuevoProducto.put("title", titulo);
                nuevoProducto.put("price", Double.parseDouble(precioStr));
                nuevoProducto.put("description", descripcion);
                nuevoProducto.put("category", categoria);
                nuevoProducto.put("image", "https://i.pravatar.cc/150");

                OutputStream os = con.getOutputStream();
                byte[] input = nuevoProducto.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
                os.close();

                int respuesta = con.getResponseCode();
                if (respuesta == HttpURLConnection.HTTP_OK || respuesta == HttpURLConnection.HTTP_CREATED) {
                    // Leer respuesta del servidor
                    BufferedReader br = new BufferedReader(
                            new InputStreamReader(con.getInputStream(), "utf-8"));
                    StringBuilder response = new StringBuilder();
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        response.append(responseLine.trim());
                    }

                    // Parsear la respuesta para obtener el ID generado
                    JSONObject jsonResponse = new JSONObject(response.toString());
                    int nuevoId = jsonResponse.getInt("id");

                    runOnUiThread(() -> {
                        // AGREGAR EL PRODUCTO LOCALMENTE A LA LISTA
                        Producto productoNuevo = new Producto();
                        productoNuevo.setIdProducto(nuevoId);
                        productoNuevo.setProducto(titulo);
                        productoNuevo.setPrecio(Double.parseDouble(precioStr));
                        productoNuevo.setCategoria(categoria);
                        productoNuevo.setDescripcion(descripcion);

                        // Agregar al inicio de la lista para que sea visible
                        listaproductos.add(0, productoNuevo);
                        adapter.notifyDataSetChanged();

                        Toast.makeText(MainActivity.this,
                                "✅ Producto agregado (ID: " + nuevoId + ")",
                                Toast.LENGTH_LONG).show();
                        limpiarCampos();

                        // Scroll al inicio para ver el nuevo producto
                        listView.smoothScrollToPosition(0);
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this,
                            "Error al agregar: " + respuesta, Toast.LENGTH_LONG).show());
                }
                con.disconnect();

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this,
                        "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                e.printStackTrace();
            }
        }).start();
    }


    // ==================== EDITAR PRODUCTO (PUT) ====================
    private void editarProducto(Producto producto, int position) {
        // Crear diálogo para editar
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_editar_producto, null);

        EditText editTitulo = dialogView.findViewById(R.id.editTitulo);
        EditText editPrecio = dialogView.findViewById(R.id.editPrecio);
        EditText editCategoria = dialogView.findViewById(R.id.editCategoria);
        EditText editDescripcion = dialogView.findViewById(R.id.editDescripcion);

        // Llenar con datos actuales
        editTitulo.setText(producto.getProducto());
        editPrecio.setText(String.valueOf(producto.getPrecio()));
        editCategoria.setText(producto.getCategoria());
        editDescripcion.setText(producto.getDescripcion());

        builder.setView(dialogView)
                .setTitle("Editar Producto")
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String nuevoTitulo = editTitulo.getText().toString().trim();
                    String nuevoPrecio = editPrecio.getText().toString().trim();
                    String nuevaCategoria = editCategoria.getText().toString().trim();
                    String nuevaDescripcion = editDescripcion.getText().toString().trim();

                    if (!nuevoTitulo.isEmpty() && !nuevoPrecio.isEmpty()) {
                        actualizarProductoAPI(producto.getIdProducto(),
                                nuevoTitulo, nuevoPrecio, nuevaCategoria,
                                nuevaDescripcion, position);
                    } else {
                        Toast.makeText(this, "Complete los campos obligatorios",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // En MainActivity.java

    private void actualizarProductoAPI(int idProducto, String titulo, String precio, String categoria, String descripcion, int position) {
        new Thread(() -> {
            try {
                URL url = new URL(apiUrl + "/" + idProducto);
                HttpURLConnection con = (HttpURLConnection) url.openConnection();
                // ... (el resto de la configuración PUT es correcta)
                con.setRequestMethod("PUT");
                con.setRequestProperty("Content-Type", "application/json; utf-8");
                con.setDoOutput(true);

                JSONObject productoActualizadoJson = new JSONObject();
                productoActualizadoJson.put("title", titulo);
                productoActualizadoJson.put("price", Double.parseDouble(precio));
                productoActualizadoJson.put("description", descripcion);
                productoActualizadoJson.put("category", categoria);

                OutputStream os = con.getOutputStream();
                byte[] input = productoActualizadoJson.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
                os.close();

                int respuesta = con.getResponseCode();
                if (respuesta == HttpURLConnection.HTTP_OK) {
                    // ★★★ INICIO DE LA CORRECCIÓN ★★★
                    // Creamos un objeto con los datos nuevos para actualizar la lista
                    Producto productoActualizado = new Producto();
                    productoActualizado.setIdProducto(idProducto); // Mantenemos el ID original
                    productoActualizado.setProducto(titulo);
                    productoActualizado.setPrecio(Double.parseDouble(precio));
                    productoActualizado.setDescripcion(descripcion);
                    productoActualizado.setCategoria(categoria);

                    runOnUiThread(() -> {
                        Toast.makeText(MainActivity.this, "Producto actualizado (simulado)", Toast.LENGTH_SHORT).show();

                        // Reemplazamos el objeto antiguo con el nuevo en la posición correcta
                        listaproductos.set(position, productoActualizado);
                        // Notificamos al adaptador del cambio
                        adapter.notifyDataSetChanged();
                        // Ya no llamamos a cargarProductos()
                    });
                    // ★★★ FIN DE LA CORRECCIÓN ★★★

                } else {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error al actualizar: " + respuesta, Toast.LENGTH_LONG).show());
                }
                con.disconnect();

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                e.printStackTrace();
            }
        }).start();
    }



    private void eliminarProducto(Producto producto, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar eliminación")
                .setMessage("¿Está seguro de eliminar: " + producto.getProducto() + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    eliminarProductoAPI(producto.getIdProducto(), position);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarProductoAPI(int idProducto, int position) {
        new Thread(() -> {
            try {
                URL url = new URL(apiUrl + "/" + idProducto);
                HttpURLConnection con = (HttpURLConnection) url.openConnection();
                con.setRequestMethod("DELETE");
                con.setConnectTimeout(10000);

                int respuesta = con.getResponseCode();
                if (respuesta == HttpURLConnection.HTTP_OK) {
                    runOnUiThread(() -> {
                        listaproductos.remove(position);
                        adapter.notifyDataSetChanged();
                        Toast.makeText(MainActivity.this,
                                "Producto eliminado correctamente",
                                Toast.LENGTH_SHORT).show();
                    });
                } else {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this,
                            "Error al eliminar: " + respuesta, Toast.LENGTH_LONG).show());
                }
                con.disconnect();

            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this,
                        "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                e.printStackTrace();
            }
        }).start();
    }


    private void mostrarDialogoOpciones(Producto producto, int position) {
        String[] opciones = {"Editar", "Eliminar"};

        new AlertDialog.Builder(this)
                .setTitle(producto.getProducto())
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) {
                        editarProducto(producto, position);
                    } else {
                        eliminarProducto(producto, position);
                    }
                })
                .show();
    }


    private void limpiarCampos() {
        txtProducto.setText("");
        txtPrecio.setText("");
        txtCategoria.setText("");
        txtDescripcion.setText("");
    }




}