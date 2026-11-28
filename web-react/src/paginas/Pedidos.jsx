import { useState } from 'react';
import { Link } from 'react-router-dom';
import useConsulta from '../hooks/useConsulta.js';
import { EtiquetaEstado, Mensaje, Tabla, Titulo } from '../componentes/Comunes.jsx';
import { ESTADOS, pesos } from '../utilidades.js';

/** Listado de pedidos con búsqueda, filtro por estado e indicadores. */
export default function Pedidos({ rol }) {
  const { datos, error } = useConsulta('/pedidos');
  const [texto, setTexto] = useState('');
  const [estado, setEstado] = useState('');
  const pedidos = datos ?? [];
  const visibles = pedidos.filter(
    (p) => (!estado || p.estado === estado)
      && `${p.guia} ${p.cliente} ${p.municipio}`.toLowerCase().includes(texto.trim().toLowerCase()),
  );
  const contar = (...estados) => pedidos.filter((p) => estados.includes(p.estado)).length;

  return (
    <>
      <Titulo
        texto={rol === 'REPARTIDOR' ? 'Mis entregas' : 'Pedidos'}
        detalle="Estado de cada envío en un solo lugar"
      />
      <Mensaje texto={error} />
      <section className="rejilla" aria-label="Indicadores">
        {[
          ['Total', pedidos.length],
          ['En camino', contar('ASIGNADO', 'EN_RUTA')],
          ['Con novedad', contar('NOVEDAD')],
          ['Entregados', contar('ENTREGADO')],
        ].map(([nombre, valor]) => (
          <article key={nombre} className="tarjeta indicador"><strong>{valor}</strong><span>{nombre}</span></article>
        ))}
      </section>
      <section className="tarjeta">
        <div className="filtros">
          <div>
            <label htmlFor="buscar">Buscar por guía, cliente o municipio</label>
            <input id="buscar" type="search" value={texto} onChange={(e) => setTexto(e.target.value)} />
          </div>
          <div>
            <label htmlFor="estado">Estado</label>
            <select id="estado" value={estado} onChange={(e) => setEstado(e.target.value)}>
              <option value="">Todos</option>
              {Object.entries(ESTADOS).map(([codigo, nombre]) => <option key={codigo} value={codigo}>{nombre}</option>)}
            </select>
          </div>
        </div>
        <Tabla
          columnas={['Guía', 'Cliente', 'Municipio', 'Valor', 'Repartidor', 'Estado']}
          vacia={datos ? 'No hay pedidos con ese criterio.' : 'Cargando…'}
        >
          {visibles.map((p) => (
            <tr key={p.guia}>
              <td><Link to={`/pedidos/${p.guia}`}>{p.guia}</Link></td>
              <td>{p.cliente}</td>
              <td>{p.municipio}</td>
              <td>{pesos(p.valorTotal)}</td>
              <td>{p.repartidor ?? 'Sin asignar'}</td>
              <td><EtiquetaEstado estado={p.estado} /></td>
            </tr>
          ))}
        </Tabla>
      </section>
    </>
  );
}
