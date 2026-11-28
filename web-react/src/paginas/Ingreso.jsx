import { useState } from 'react';
import { api } from '../api.js';
import { Campo, Mensaje, Titulo } from '../componentes/Comunes.jsx';

/** Formulario de inicio de sesión. */
export default function Ingreso({ onIngreso }) {
  const [error, setError] = useState('');
  const [enviando, setEnviando] = useState(false);

  async function enviar(evento) {
    evento.preventDefault();
    setEnviando(true);
    try {
      const datos = Object.fromEntries(new FormData(evento.target));
      onIngreso(await api('/auth/login', { method: 'POST', body: datos }));
    } catch (e) {
      setError(e.message);
      setEnviando(false);
    }
  }

  return (
    <section className="tarjeta angosta">
      <Titulo texto="Iniciar sesión" detalle="Trazabilidad de entregas de última milla" />
      <form onSubmit={enviar}>
        <div className="campos">
          <Campo etiqueta="Correo" nombre="correo" type="email" required autoComplete="username" />
          <Campo etiqueta="Contraseña" nombre="clave" type="password" required autoComplete="current-password" />
        </div>
        <div className="acciones">
          <button className="boton" type="submit" disabled={enviando}>Ingresar</button>
        </div>
      </form>
      <Mensaje texto={error} />
    </section>
  );
}
