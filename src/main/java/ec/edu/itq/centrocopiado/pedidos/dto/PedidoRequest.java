package ec.edu.itq.centrocopiado.pedidos.dto;

import java.time.LocalDate;

import ec.edu.itq.centrocopiado.pedidos.modelo.EstadoPedido;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para crear y editar. No trae el total a propósito:
 * lo calcula el Service para que nadie pueda enviar un precio falso.
 */
public record PedidoRequest(
        @NotBlank(message = "El código es obligatorio")
        @Pattern(regexp = "^(IMP-[0-9]{4})?$", message = "El código debe tener el formato IMP-0001")
        String codigo,

        @NotBlank(message = "El nombre del cliente es obligatorio")
        @Size(max = 100, message = "El nombre del cliente no puede pasar de 100 caracteres")
        String clienteNombre,

        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser de al menos 1")
        @Max(value = 5000, message = "La cantidad no puede pasar de 5000")
        Integer cantidad,

        @NotNull(message = "La fecha del pedido es obligatoria")
        @PastOrPresent(message = "La fecha del pedido no puede ser futura")
        LocalDate fechaPedido,

        @NotNull(message = "El estado es obligatorio")
        EstadoPedido estado,

        @NotNull(message = "El tipo de trabajo es obligatorio")
        Long tipoTrabajoId) {
}
