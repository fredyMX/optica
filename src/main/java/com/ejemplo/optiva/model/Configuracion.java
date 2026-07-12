package com.ejemplo.optiva.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Configuracion {
    private String nombreClinica;
    private String direccion;
    private String telefono;
    private String email;
    private String horario;
}