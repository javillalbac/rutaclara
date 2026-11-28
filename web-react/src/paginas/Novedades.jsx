import { useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../api.js';
import useConsulta from '../hooks/useConsulta.js';
import { Mensaje, Tabla, Titulo } from '../componentes/Comunes.jsx';
import { fecha } from '../utilidades.js';

/** Historial de novedades; el coordinador puede registrar la solución. */
export default function Novedades({ rol }) {
  const { datos, error, recargar } = useConsulta('/novedades');
  const [aviso, setAviso] = useState({ texto: '', tipo: 'ok' });

  async function solucionar(novedad) {
    const solucion = window.prompt(`¿Cómo se solucionó la novedad del pedido ${novedad.guia}?`);
    if (solucion === null) return;
    try {
      await api(`/novedades/${novedad.id}/solucion`, { method: 'PUT', body: { solucion } });
      setAviso({ texto: 'Novedad solucionada.', tipo: 'ok' });
      await recargar();
    } catch (e) {
      setAviso({ texto: e.message, tipo: 'error' });
    }
  }

  return (
    <>
      <Titulo texto="Novedades" detalle="Incidentes reportados durante las entregas" />
      <Mensaje texto={aviso.texto || error} tipo={aviso.texto ? aviso.tipo : 'error'} />
      <section className="tarjeta">
        <Tabla columnas={['Guía', 'Tipo', 'Descripción', 'Fecha', 'Solución']} vacia={datos ? 'No hay novedades.' : 'Cargando…'}>
          {(datos ?? []).map((n) => (
            <tr key={n.id}>
              <td><Link to={`/pedidos/${n.guia}`}>{n.guia}</Link></td>
              <td>{n.tipo}</td>
              <td>{n.descripcion}</td>
              <td>{fecha(n.fechaReporte)}</td>
              <td>
                {n.solucion ?? (rol === 'REPARTIDOR' ? 'Pendiente' : (
                  <button type="button" className="boton secundario" onClick={() => solucionar(n)}>Solucionar</button>
                ))}
              </td>
            </tr>
          ))}
        </Tabla>
      </section>
    </>
  );
}
