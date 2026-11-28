package co.edu.sena.rutaclara.clientes;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Cliente tal como se recibe y se entrega en la API. */
public record Cliente(
        Integer id,
        @NotBlank @Size(max = 80)
        @Pattern(regexp = "^[\\p{L} .'-]+$", message = "solo puede contener letras y espacios") String nombre,
        @NotBlank @Pattern(regexp = "^[0-9]{10}$", message = "debe tener 10 digitos") String telefono,
        @Email @Size(max = 120) String correo,
        @AssertTrue(message = "se requiere la autorizacion de datos personales") boolean autorizaDatos) { }
