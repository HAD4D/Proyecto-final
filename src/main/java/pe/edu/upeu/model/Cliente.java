package pe.edu.upeu.model;

import lombok.Data;

@Data
public class Cliente {
    private int idCliente;
    private String documento;
    private String nombres;
    private String telefono;
    private String correo;
}