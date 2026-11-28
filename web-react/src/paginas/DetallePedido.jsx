import { useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { api } from '../api.js';
import useConsulta from '../hooks/useConsulta.js';
import { Campo, EtiquetaEstado, LineaTiempo, Mensaje, Titulo } from '../componentes/Comunes.jsx';
import FormularioNovedad from '../componentes/FormularioNovedad.jsx';
import { ESTADOS, accionesDisponibles, pesos } from '../utilidades.js';

/** Detalle de un pedido: datos, cambios de estado, asignación, novedades y trazabilidad. */
export default function DetallePedido({ rol }) {
  const { guia } = useParams();
  const { datos, error, setDatos, recargar } = useConsulta(`/pedidos/${encodeURIComponent(guia)}`);
  const catalogos = useConsulta('/catalogos');
  const [aviso, setAviso] = useState({ texto: '', tipo: 'ok' });
  const navegar = useNavigate();
  const coordina = rol !== 'REPARTIDOR';

  /** Ejecuta una acción de la API y muestra el resultado. */
  async function ejecutar(accion, exito) {
    try {
      const respuesta = await accion();
      if (respuesta?.resumen) setDatos(respuesta);
      setAviso({ texto: exito, tipo: 'ok' });
    } catch (e) {
      setAviso({ texto: e.message, tipo: 'error' });
    }
  }

  if (!datos) return <Mensaje texto={error || 'Cargando…'} />;
  const { resumen, items, historial } = datos;
  const ruta = `/pedidos/${resumen.guia}`;
  const puedeAsignar = coordina && ['REGISTRADO', 'ASIGNADO'].includes(resumen.estado);

  const asignar = (evento) => {
    evento.preventDefault();
    const idRepartidor = Number(new FormData(evento.target).get('idRepartidor'));
    ejecutar(() => api(`${ruta}/asignacion`, { method: 'POST', body: { idRepartidor } }), 'Repartidor asignado.');
  };

  const modificar = (evento) => {
    evento.preventDefault();
    const f = Object.fromEntries(new FormData(evento.target));
    ejecutar(() => api(ruta, { method: 'PUT', body: { fechaPrometida: f.fechaPrometida || null, observaciones: f.observaciones || null } }), 'Pedido actualizado.');
  };

  const eliminar = () => {
    if (window.confirm(`¿Eliminar el pedido ${resumen.guia}?`)) {
      ejecutar(async () => { await api(ruta, { method: 'DELETE' }); navegar('/pedidos'); }, '');
    }
  };

  return (
    <>
      <Titulo texto={`Pedido ${resumen.guia}`} detalle="Información e historial de estados" />
      <Mensaje texto={aviso.texto} tipo={aviso.tipo} />
      <div className="dos-columnas">
        <div>
          <section className="tarjeta">
            <h2><EtiquetaEstado estado={resumen.estado} /></h2>
            <table>
              <tbody>
                {[
                  ['Cliente', resumen.cliente],
                  ['Teléfono', datos.telefono],
                  ['Dirección', datos.direccion],
                  ['Productos', items.map((i) => `${i.producto} x${i.cantidad}`).join(', ')],
                  ['Valor', `${pesos(resumen.valorTotal)} · ${resumen.formaPago}`],
                  ['Repartidor', resumen.repartidor ?? 'Sin asignar'],
                  ['Fecha prometida', resumen.fechaPrometida ?? '—'],
                  ['Observaciones', datos.observaciones ?? '—'],
                ].map(([k, v]) => <tr key={k}><th scope="row">{k}</th><td>{v}</td></tr>)}
              </tbody>
            </table>
            <div className="acciones">
              {accionesDisponibles(resumen.estado, rol).map((estado) => (
                <button
                  key={estado}
                  type="button"
                  className={['CANCELADO', 'DEVUELTO'].includes(estado) ? 'boton peligro' : 'boton'}
                  onClick={() => ejecutar(() => api(`${ruta}/estado`, { method: 'PATCH', body: { estado } }), `Estado actualizado a ${ESTADOS[estado]}.`)}
                >
                  Marcar: {ESTADOS[estado]}
                </button>
              ))}
              {coordina && ['REGISTRADO', 'CANCELADO'].includes(resumen.estado) && (
                <button type="button" className="boton peligro" onClick={eliminar}>Eliminar pedido</button>
              )}
            </div>
          </section>

          {puedeAsignar && (
            <section className="tarjeta">
              <h2>Asignar repartidor</h2>
              <form onSubmit={asignar} className="filtros">
                <Campo etiqueta="Repartidor" nombre="idRepartidor">
                  <select id="idRepartidor" name="idRepartidor" required defaultValue="">
                    <option value="" disabled>Seleccione…</option>
                    {catalogos.datos?.repartidores.map((r) => <option key={r.id} value={r.id}>{r.nombre}</option>)}
                  </select>
                </Campo>
                <button className="boton" type="submit">Asignar</button>
              </form>
            </section>
          )}

          {resumen.estado === 'EN_RUTA' && (
            <FormularioNovedad
              guia={resumen.guia}
              tipos={catalogos.datos?.tiposNovedad ?? []}
              onRegistrada={() => { setAviso({ texto: 'Novedad registrada.', tipo: 'ok' }); recargar(); }}
            />
          )}

          {coordina && !['ENTREGADO', 'DEVUELTO', 'CANCELADO'].includes(resumen.estado) && (
            <section className="tarjeta">
              <h2>Modificar pedido</h2>
              <form onSubmit={modificar}>
                <div className="campos">
                  <Campo etiqueta="Fecha prometida" nombre="fechaPrometida" type="date" defaultValue={resumen.fechaPrometida ?? ''} />
                  <Campo etiqueta="Observaciones" nombre="observaciones" maxLength={200} defaultValue={datos.observaciones ?? ''} />
                </div>
                <div className="acciones"><button className="boton secundario" type="submit">Guardar cambios</button></div>
              </form>
            </section>
          )}
        </div>
        <aside className="tarjeta">
          <h2>Trazabilidad</h2>
          <LineaTiempo movimientos={historial} />
        </aside>
      </div>
    </>
  );
}
