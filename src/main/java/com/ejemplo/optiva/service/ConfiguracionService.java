package com.ejemplo.optiva.service;

import com.ejemplo.optiva.model.Configuracion;
import org.springframework.stereotype.Service;

@Service
public class ConfiguracionService {

    private Configuracion configuracion = new Configuracion();

    {
        // Valores por defecto
        configuracion.setNombreClinica("Óptica Vázquez");
        configuracion.setDireccion("Av. Aureliano Ramos Nº125 El Sol CD. Neza.");
        configuracion.setTelefono("55 8 36 86 73 0");
        configuracion.setEmail("contacto@opticavazquez.com");
        configuracion.setHorario("Lunes a Viernes de 9:00 a 19:00");
    }

    public Configuracion getConfiguracion() {
        return configuracion;
    }

    public void guardarConfiguracion(Configuracion config) {
        this.configuracion.setNombreClinica(config.getNombreClinica());
        this.configuracion.setDireccion(config.getDireccion());
        this.configuracion.setTelefono(config.getTelefono());
        this.configuracion.setEmail(config.getEmail());
        this.configuracion.setHorario(config.getHorario());
    }
}