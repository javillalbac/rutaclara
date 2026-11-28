import { ESTADOS, fecha } from '../utilidades.js';

/** Etiqueta de estado: color y texto. */
export function EtiquetaEstado({ estado }) {
  return <span className={`estado ${estado}`}>{ESTADOS[estado]}</span>;
}

/** Mensaje de éxito o error anunciado a lectores de pantalla. */
export function Mensaje({ texto, tipo = 'error' }) {
  return <p className={`mensaje ${tipo}`} role="status">{texto}</p>;
}

/** Título de página con descripción. */
export function Titulo({ texto, detalle }) {
  return (
    <>
      <h1>{texto}</h1>
      <p className="subtitulo">{detalle}</p>
    </>
  );
}

/** Tabla genérica: recibe los encabezados y las filas ya construidas. */
export function Tabla({ columnas, vacia = 'No hay registros.', children }) {
  const sinFilas = !children || children.length === 0;
  return (
    <div className="tabla-envoltura">
      <table>
        <thead><tr>{columnas.map((c) => <th key={c} scope="col">{c}</th>)}</tr></thead>
        <tbody>{sinFilas ? <tr><td colSpan={columnas.length}>{vacia}</td></tr> : children}</tbody>
      </table>
    </div>
  );
}

/** Campo de formulario con su etiqueta. */
export function Campo({ etiqueta, nombre, children, ...atributos }) {
  return (
    <div>
      <label htmlFor={nombre}>{etiqueta}</label>
      {children ?? <input id={nombre} name={nombre} {...atributos} />}
    </div>
  );
}

/** Línea de tiempo con la trazabilidad de un pedido. */
export function LineaTiempo({ movimientos }) {
  return (
    <ol className="linea">
      {movimientos.map((m, i) => (
        <li key={`${m.fecha}-${i}`}>
          <time>{fecha(m.fecha)}</time>
          <strong>{ESTADOS[m.estado]}</strong>
          {m.comentario && ` — ${m.comentario}`}
          {m.usuario && <small> ({m.usuario})</small>}
        </li>
      ))}
    </ol>
  );
}
