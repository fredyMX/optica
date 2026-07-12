package com.ejemplo.optiva.model;

import lombok.Data;
import javax.persistence.*;
import java.util.List;

@Data
@Entity
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password; // encriptada con BCrypt

    @Column(nullable = false)
    private String rol = "CLIENTE"; // ADMIN o CLIENTE

    private String nombre;
    private String email;
    private String telefono;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Cita> citas;
}