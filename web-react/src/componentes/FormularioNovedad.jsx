import { useState } from 'react';
import { api } from '../api.js';
import { Campo, Mensaje } from './Comunes.jsx';

/** Formulario controlado para reportar una novedad de un pedido en ruta. */
export default function FormularioNovedad({ guia, tipos, onRegistrada }) {
  const [descripcion, setDescripcion] = useState('');
  const [error, setError] = useState('');

  async function enviar(evento) {
    evento.preventDefault();
    const idTipo = Number(new FormData(evento.target).get('idTipo'));
    try {
      await api('/novedades', { method: 'POST', body: { guia, idTipo, descripcion } });
      onRegistrada();
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <section className="tarjeta">
      <h2>Reportar novedad</h2>
      <form onSubmit={enviar}>
        <div className="campos">
          <Campo etiqueta="Tipo de novedad" nombre="idTipo">
            <select id="idTipo" name="idTipo" required defaultValue="">
              <option value="" disabled>Seleccione…</option>
              {tipos.map((t) => <option key={t.id} value={t.id}>{t.nombre}</option>)}
            </select>
          </Campo>
          <Campo etiqueta={`¿Qué ocurrió? (${descripcion.length}/250)`} nombre="descripcion">
            <textarea id="descripcion" rows={3} minLength={10} maxLength={250} required value={descripcion} onChange={(e) => setDescripcion(e.target.value)} />
          </Campo>
        </div>
        <div className="acciones"><button className="boton" type="submit">Registrar novedad</button></div>
      </form>
      <Mensaje texto={error} />
    </section>
  );
}
