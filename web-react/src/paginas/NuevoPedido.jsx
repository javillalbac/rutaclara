import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api.js';
import useConsulta from '../hooks/useConsulta.js';
import { Campo, Mensaje, Titulo } from '../componentes/Comunes.jsx';
import { pesos } from '../utilidades.js';

/** Registro de un pedido para un cliente existente. */
export default function NuevoPedido() {
  const clientes = useConsulta('/clientes');
  const catalogos = useConsulta('/catalogos');
  const [error, setError] = useState('');
  const navegar = useNavigate();
  const hoy = new Date().toLocaleDateString('en-CA'); // formato AAAA-MM-DD en hora local

  async function guardar(evento) {
    evento.preventDefault();
    const f = Object.fromEntries(new FormData(evento.target));
    try {
      const creado = await api('/pedidos', {
        method: 'POST',
        body: {
          idCliente: Number(f.idCliente),
          direccion: { departamento: f.departamento, municipio: f.municipio, barrio: f.barrio || null, detalle: f.detalle },
          formaPago: f.formaPago,
          fechaPrometida: f.fechaPrometida || null,
          observaciones: f.observaciones || null,
          items: [{ idProducto: Number(f.idProducto), cantidad: Number(f.cantidad) }],
        },
      });
      navegar(`/pedidos/${creado.resumen.guia}`);
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <>
      <Titulo texto="Nuevo pedido" detalle="Los campos marcados con * son obligatorios" />
      <Mensaje texto={error || clientes.error || catalogos.error} />
      <section className="tarjeta">
        <form onSubmit={guardar}>
          <div className="campos">
            <Campo etiqueta="Cliente *" nombre="idCliente">
              <select id="idCliente" name="idCliente" required defaultValue="">
                <option value="" disabled>Seleccione…</option>
                {clientes.datos?.map((c) => <option key={c.id} value={c.id}>{c.nombre} · {c.telefono}</option>)}
              </select>
            </Campo>
            <Campo etiqueta="Departamento *" nombre="departamento" required maxLength={40} />
            <Campo etiqueta="Municipio *" nombre="municipio" required maxLength={60} />
            <Campo etiqueta="Barrio" nombre="barrio" maxLength={60} />
            <Campo etiqueta="Dirección *" nombre="detalle" required maxLength={150} />
            <Campo etiqueta="Producto *" nombre="idProducto">
              <select id="idProducto" name="idProducto" required defaultValue="">
                <option value="" disabled>Seleccione…</option>
                {catalogos.datos?.productos.map((p) => <option key={p.id} value={p.id}>{p.nombre} · {pesos(p.precio)}</option>)}
              </select>
            </Campo>
            <Campo etiqueta="Cantidad *" nombre="cantidad" type="number" min={1} max={100} defaultValue={1} required />
            <Campo etiqueta="Forma de pago *" nombre="formaPago">
              <select id="formaPago" name="formaPago">
                <option value="CONTRAENTREGA">Contraentrega</option>
                <option value="PAGADO">Pagado</option>
              </select>
            </Campo>
            <Campo etiqueta="Fecha prometida" nombre="fechaPrometida" type="date" min={hoy} />
            <Campo etiqueta="Observaciones" nombre="observaciones" maxLength={200} />
          </div>
          <div className="acciones">
            <button className="boton" type="submit">Guardar pedido</button>
            <button className="boton secundario" type="reset">Limpiar</button>
          </div>
        </form>
      </section>
    </>
  );
}
