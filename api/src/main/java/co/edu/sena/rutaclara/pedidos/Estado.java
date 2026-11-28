package co.edu.sena.rutaclara.pedidos;

import java.util.Set;

/** Estados de un pedido y cambios permitidos entre ellos. El id coincide con la tabla estado. */
public enum Estado {
    REGISTRADO(1), ASIGNADO(2), EN_RUTA(3), NOVEDAD(4), ENTREGADO(5), DEVUELTO(6), CANCELADO(7);

    private final int id;

    Estado(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    /** Estados a los que se puede pasar desde el actual. */
    public Set<Estado> siguientes() {
        return switch (this) {
            case REGISTRADO -> Set.of(ASIGNADO, CANCELADO);
            case ASIGNADO -> Set.of(EN_RUTA, CANCELADO);
            case EN_RUTA -> Set.of(ENTREGADO, NOVEDAD);
            case NOVEDAD -> Set.of(EN_RUTA, DEVUELTO);
            case ENTREGADO, DEVUELTO, CANCELADO -> Set.of();
        };
    }

    public boolean puedePasarA(Estado destino) {
        return siguientes().contains(destino);
    }
}
