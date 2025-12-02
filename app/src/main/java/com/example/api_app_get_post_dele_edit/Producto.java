package com.example.api_app_get_post_dele_edit;

public class Producto {
    private int idProducto;
    private String producto;
    private double precio;
    private String categoria;
    private String descripcion;
    private String imagen;

    public Producto() {
    }

    public Producto(int idProducto, String producto, double precio,
                    String categoria, String descripcion) {
        this.idProducto = idProducto;
        this.producto = producto;
        this.precio = precio;
        this.categoria = categoria;
        this.descripcion = descripcion;
    }

    // Getters y Setters
    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public String getProducto() {
        return producto;
    }

    public void setProducto(String producto) {
        this.producto = producto;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }
}