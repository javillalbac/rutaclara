import { useState } from 'react';
import { api } from '../api.js';
import useConsulta from '../hooks/useConsulta.js';
import { Campo, Mensaje, Tabla, Titulo } from '../componentes/Comunes.jsx';

const VACIO = { nombre: '', telefono: '', correo: '', autorizaDatos: false };

/** Mantenimiento de clientes: insertar, consultar, actualizar y eliminar. */
export default function Clientes() {
  const { datos, error, recargar } = useConsulta('/clientes');
  const [formulario, setFormulario] = useState(VACIO);
  const [aviso, setAviso] = useState({ texto: '', tipo: 'ok' });

  const cambiar = (evento) => {
    const { name, value, type, checked } = evento.target;
    setFormulario({ ...formulario, [name]: type === 'checkbox' ? checked : value });
  };

  async function ejecutar(accion, exito) {
    try {
      await accion();
      setAviso({ texto: exito, tipo: 'ok' });
      setFormulario(VACIO);
      await recargar();
    } catch (e) {
      setAviso({ texto: e.message, tipo: 'error' });
    }
  }

  const guardar = (evento) => {
    evento.preventDefault();
    const { id } = formulario;
    ejecutar(
      () => api(id ? `/clientes/${id}` : '/clientes', {
        method: id ? 'PUT' : 'POST',
        body: { ...formulario, correo: formulario.correo || null },
      }),
      id ? 'Cliente actualizado.' : 'Cliente registrado.',
    );
  };

  const eliminar = (cliente) => {
    if (window.confirm(`¿Eliminar a ${cliente.nombre}?`)) {
      ejecutar(() => api(`/clientes/${cliente.id}`, { method: 'DELETE' }), 'Cliente eliminado.');
    }
  };

  return (
    <>
      <Titulo texto="Clientes" detalle="Destinatarios de los pedidos" />
      <Mensaje texto={aviso.texto || error} tipo={aviso.texto ? aviso.tipo : 'error'} />
      <section className="tarjeta">
        <h2>{formulario.id ? 'Actualizar cliente' : 'Registrar cliente'}</h2>
        <form onSubmit={guardar}>
          <div className="campos">
            <Campo etiqueta="Nombre" nombre="nombre" required maxLength={80} value={formulario.nombre} onChange={cambiar} />
            <Campo etiqueta="Teléfono (10 dígitos)" nombre="telefono" required pattern="[0-9]{10}" value={formulario.telefono} onChange={cambiar} />
            <Campo etiqueta="Correo (opcional)" nombre="correo" type="email" maxLength={120} value={formulario.correo ?? ''} onChange={cambiar} />
            <label className="casilla ancho">
              <input type="checkbox" name="autorizaDatos" required checked={formulario.autorizaDatos} onChange={cambiar} />
              Autoriza el tratamiento de datos personales (Ley 1581 de 2012)
            </label>
          </div>
          <div className="acciones">
            <button className="boton" type="submit">Guardar</button>
            <button className="boton secundario" type="button" onClick={() => setFormulario(VACIO)}>Cancelar</button>
          </div>
        </form>
      </section>
      <section className="tarjeta">
        <Tabla columnas={['Nombre', 'Teléfono', 'Correo', 'Acciones']} vacia={datos ? undefined : 'Cargando…'}>
          {(datos ?? []).map((c) => (
            <tr key={c.id}>
              <td>{c.nombre}</td>
              <td>{c.telefono}</td>
              <td>{c.correo ?? '—'}</td>
              <td className="acciones-fila">
                <button type="button" className="boton secundario" onClick={() => setFormulario(c)}>Editar</button>
                <button type="button" className="boton peligro" onClick={() => eliminar(c)}>Eliminar</button>
              </td>
            </tr>
          ))}
        </Tabla>
      </section>
    </>
  );
}
