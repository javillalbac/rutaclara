package co.edu.sena.rutaclara;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import co.edu.sena.rutaclara.comun.ErrorNegocio;
import co.edu.sena.rutaclara.pedidos.Estado;
import co.edu.sena.rutaclara.seguridad.ServicioSesiones;
import co.edu.sena.rutaclara.seguridad.Sesion;
import org.junit.jupiter.api.Test;

/** Pruebas unitarias (no necesitan base de datos) de los modulos de pedidos y seguridad. */
class EstadoTest {

    @Test
    void soloPermiteLosCambiosDelFlujo() {
        assertThat(Estado.REGISTRADO.puedePasarA(Estado.ASIGNADO)).isTrue();
        assertThat(Estado.REGISTRADO.puedePasarA(Estado.ENTREGADO)).isFalse();
        assertThat(Estado.EN_RUTA.siguientes()).containsExactlyInAnyOrder(Estado.ENTREGADO, Estado.NOVEDAD);
    }

    @Test
    void losEstadosFinalesNoCambian() {
        for (Estado estado : new Estado[] {Estado.ENTREGADO, Estado.DEVUELTO, Estado.CANCELADO}) {
            assertThat(estado.siguientes()).isEmpty();
        }
    }

    @Test
    void losIdentificadoresCoincidenConElCatalogo() {
        assertThat(Estado.values()).extracting(Estado::getId).containsExactly(1, 2, 3, 4, 5, 6, 7);
    }

    @Test
    void lasSesionesSeCreanSeCierranYVencen() {
        var sesion = new Sesion(1, "Demo", "COORDINADOR");
        var servicio = new ServicioSesiones(1);
        String token = servicio.crear(sesion);
        assertThat(servicio.buscar(token)).contains(sesion);
        servicio.cerrar(token);
        assertThat(servicio.buscar(token)).isEmpty();
        var vencidas = new ServicioSesiones(0);
        assertThat(vencidas.buscar(vencidas.crear(sesion))).isEmpty();
    }

    @Test
    void elRolLimitaLasOperaciones() {
        var repartidor = new Sesion(3, "Demo", "REPARTIDOR");
        assertThat(repartidor.esRepartidor()).isTrue();
        assertThatThrownBy(() -> repartidor.exigirRol("COORDINADOR")).isInstanceOf(ErrorNegocio.class);
        repartidor.exigirRol("REPARTIDOR");
    }
}
