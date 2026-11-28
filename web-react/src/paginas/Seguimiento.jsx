import { useState } from 'react';
import { api } from '../api.js';
import { Campo, LineaTiempo, Mensaje, Titulo } from '../componentes/Comunes.jsx';

/** Consulta pública por número de guía; no muestra datos personales. */
export default function Seguimiento() {
  const [resultado, setResultado] = useState(null);
  const [error, setError] = useState('');

  async function consultar(evento) {
    evento.preventDefault();
    const guia = new FormData(evento.target).get('guia').trim().toUpperCase();
    try {
      setResultado({ guia, movimientos: await api(`/publico/seguimiento/${encodeURIComponent(guia)}`) });
      setError('');
    } catch (e) {
      setResultado(null);
      setError(e.message);
    }
  }

  return (
    <>
      <Titulo texto="Consulta tu envío" detalle="Escribe el número de guía" />
      <section className="tarjeta">
        <form onSubmit={consultar} className="filtros">
          <Campo etiqueta="Número de guía" nombre="guia" placeholder="UM-000002" required pattern="[Uu][Mm]-[0-9]{6}" title="Formato: UM-000000" />
          <button className="boton" type="submit">Consultar</button>
        </form>
        <Mensaje texto={error} />
      </section>
      {resultado && (
        <section className="tarjeta">
          <h2>{resultado.guia}</h2>
          <LineaTiempo movimientos={resultado.movimientos} />
        </section>
      )}
    </>
  );
}
