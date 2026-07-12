package com.ejemplo.optiva.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import javax.persistence.*;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Paciente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String telefono;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaConsulta;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fechaNacimiento;
    private String motivoVisita;
    @DateTimeFormat(pattern = "HH:mm")
    private String horaConsulta;
    private String estado;

    // Padece (checks)
    private Boolean padeceDiabetes;
    private Boolean padecePresion;
    private String padeceFamiliar; // texto

    // Molestias oculares (checks)
    private Boolean molestiaLagrimeo;
    private Boolean molestiaArdor;
    private Boolean molestiaComezon;
    private Boolean molestiaLagana;

    // Molestia a la luz (checks)
    private Boolean molestiaLuzSolar;
    private Boolean molestiaLuzArtificial;

    // Ha usado (checks)
    private Boolean haUsadoAnteojos;
    private Boolean haUsadoLC;
    private String tipoLC;
    private String tiempoLectura;

    // Agudeza visual LEJOS
    private String agudezaLejosCC_OD;
    private String agudezaLejosCC_OI;
    private String agudezaLejosSC_OD;
    private String agudezaLejosSC_OI;

    // Amplitud de acomodación
    private String amplitudAcomodacion_OD;
    private String amplitudAcomodacion_OI;

    // Cover Test
    private String coverTestLejos;
    private String coverTestCerca;

    // Visión de colores
    private String visionColores;

    // Exploración de externos
    private String exploracionParpados;
    private String exploracionPestanas;
    private String exploracionConjuntiva;
    private String exploracionEsclera;
    private String exploracionCornea;
    private String exploracionPPC;
    private String exploracionMotilidad;
    private String exploracionPupilas;
    private String exploracionCamposVisuales;

    // Graduación anterior
    private String graduacionAnteriorOD; // OL. 53 20 140 (ejemplo)
    private String graduacionAnteriorOI;
    private String add;

    // Graduación en Lente de Contacto
    private String graduacionLC_OD_CR;
    private String graduacionLC_OD_Diam;
    private String graduacionLC_OD_Rx;
    private String graduacionLC_OI_CR;
    private String graduacionLC_OI_Diam;
    private String graduacionLC_OI_Rx;
    private String tipoLente;

    // Con estenopeico
    private String estenopeico_OD;
    private String estenopeico_OI;

    // Campos extra de la imagen
    private String prada;
    private String pradaOSVCB;
    private String dlp;
    private String progresivo;
    private String bibVente;
    private String alc1700;
    private String r21000;

    // Certificado
    private String certificadoCompetencia;
    private String folioConocer;
    private String firma;
}