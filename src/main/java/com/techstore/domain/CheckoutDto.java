package com.techstore.domain;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CheckoutDto {

    // Datos de envío
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios")
    private String apellidos;

    @NotBlank(message = "El teléfono es obligatorio")
    private String telefono;

    @NotBlank(message = "El correo electrónico es obligatorio")
    private String correo;

    @NotBlank(message = "La provincia es obligatoria")
    private String provincia;

    @NotBlank(message = "El cantón es obligatorio")
    private String canton;

    private String distrito;

    @NotBlank(message = "La dirección exacta es obligatoria")
    private String direccionExacta;

    private String codigoPostal;
    private String notas;

    // Datos de pago
    private String metodoPago = "TARJETA"; // "TARJETA" o "TRANSFERENCIA"

    // Datos de tarjeta
    private String numeroTarjeta;
    private String nombreTitular;
    private String expiracion;
    private String cvv;

    // Datos de transferencia o SINPE
    private String numeroComprobante;
}