package com.automarket.monolith.ai.prompt;

import com.automarket.monolith.vehicle.Vehicle;
import org.springframework.stereotype.Component;

@Component
public class VehiclePromptBuilder {

    public String buildPrompt(Vehicle vehicle) {
        return String.format("""
            Eres un experto en marketing automotriz con 15 años de experiencia redactando descripciones para concesionarios premium.
            
            Datos del vehículo:
            - Marca: %s
            - Modelo: %s  
            - Año: %d
            - Precio: $%.2f MXN
            
            Instrucciones:
            Genera una descripción comercial de 2-3 párrafos en español, con tono profesional pero accesible.
            Destaca el prestigio de la marca, la ingeniería del modelo y la relación calidad-precio.
            Longitud máxima: 150 palabras.
            
            Descripción:
            """,
                vehicle.getMake(),
                vehicle.getModel(),
                vehicle.getYear(),
                vehicle.getPrice()
        );
    }
}