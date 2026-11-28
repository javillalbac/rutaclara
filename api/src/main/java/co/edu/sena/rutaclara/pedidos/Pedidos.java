package co.edu.sena.rutaclara.pedidos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Objetos de entrada y salida del modulo de pedidos. */
public final class Pedidos {

    private Pedidos() {
    }

    public record Direccion(
            @NotBlank @Size(max = 40) String departamento,
            @NotBlank @Size(max = 60) String municipio,
            @Size(max = 60) String barrio,
            @NotBlank @Size(max = 150) String detalle) { }

    public record Item(@NotNull @Positive Integer idProducto, @NotNull @Min(1) Integer cantidad) { }

    public record NuevoPedido(
            @NotNull @Positive Integer idCliente,
            @NotNull @Valid Direccion direccion,
            @NotNull @Pattern(regexp = "CONTRAENTREGA|PAGADO") String formaPago,
            @FutureOrPresent LocalDate fechaPrometida,
            @Size(max = 200) String observaciones,
            @NotEmpty @Size(max = 20) List<@Valid Item> items) { }

    /** Solo se pueden modificar la fecha prometida y las observaciones. */
    public record CambiosPedido(@FutureOrPresent LocalDate fechaPrometida, @Size(max = 200) String observaciones) { }

    public record CambioEstado(@NotNull Estado estado, @Size(max = 200) String comentario) { }

    public record Asignacion(@NotNull @Positive Integer idRepartidor) { }

    public record Resumen(String guia, String cliente, String municipio, Estado estado, String repartidor,
            Integer idRepartidor, String formaPago, BigDecimal valorTotal, LocalDate fechaPrometida) { }

    public record Movimiento(Estado estado, LocalDateTime fecha, String usuario, String comentario) { }

    public record Linea(String producto, int cantidad, BigDecimal precioUnitario) { }

    public record Detalle(Resumen resumen, String telefono, String direccion, String observaciones,
            List<Linea> items, List<Movimiento> historial) { }
}
