import { useState } from 'react';
import { Link, NavLink } from 'react-router-dom';

/** Encabezado con el menú, que cambia según el rol y se pliega en el celular. */
export default function Barra({ sesion, onSalir }) {
  const [abierta, setAbierta] = useState(false);
  const rol = sesion?.usuario.rol;
  const enlaces = [
    sesion && ['/pedidos', rol === 'REPARTIDOR' ? 'Mis entregas' : 'Pedidos'],
    sesion && rol !== 'REPARTIDOR' && ['/pedidos/nuevo', 'Nuevo pedido'],
    sesion && rol !== 'REPARTIDOR' && ['/clientes', 'Clientes'],
    sesion && ['/novedades', 'Novedades'],
    ['/seguimiento', 'Seguimiento'],
  ].filter(Boolean);

  return (
    <header className={abierta ? 'barra abierta' : 'barra'}>
      <Link className="marca" to="/">Ruta<span>Clara</span></Link>
      <button type="button" className="boton-menu" aria-expanded={abierta} onClick={() => setAbierta(!abierta)}>
        ☰ Menú
      </button>
      <nav aria-label="Principal">
        <ul className="menu">
          {enlaces.map(([ruta, texto]) => (
            <li key={ruta}><NavLink to={ruta} end onClick={() => setAbierta(false)}>{texto}</NavLink></li>
          ))}
        </ul>
      </nav>
      <div className="usuario">
        {sesion ? (
          <>
            <span>{sesion.usuario.nombre}</span>
            <button type="button" className="boton secundario" onClick={onSalir}>Salir</button>
          </>
        ) : (
          <Link className="boton secundario" to="/ingreso">Ingresar</Link>
        )}
      </div>
    </header>
  );
}
