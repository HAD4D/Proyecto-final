package pe.edu.upeu.model;

import lombok.Data;

@Data
public class Producto {
    private int idProducto;
    private String nombre;
    private double precio;
    private int stock;
    private int idMarca;
    private int idCategoria;
}