import { useCallback, useEffect, useState } from 'react';
import { Navigate, Route, Routes, useNavigate } from 'react-router-dom';
import { api, leerSesion, guardarSesion } from './api.js';
import Barra from './componentes/Barra.jsx';
import Ingreso from './paginas/Ingreso.jsx';
import Pedidos from './paginas/Pedidos.jsx';
import NuevoPedido from './paginas/NuevoPedido.jsx';
import DetallePedido from './paginas/DetallePedido.jsx';
import Clientes from './paginas/Clientes.jsx';
import Novedades from './paginas/Novedades.jsx';
import Seguimiento from './paginas/Seguimiento.jsx';

/** Componente raíz: maneja la sesión y define las rutas según el rol. */
export default function App() {
  const [sesion, setSesion] = useState(leerSesion);
  const navegar = useNavigate();

  const cerrar = useCallback(() => {
    guardarSesion(null);
    setSesion(null);
    navegar('/ingreso');
  }, [navegar]);

  // Si la API responde 401 (sesión vencida) se vuelve al ingreso
  useEffect(() => {
    window.addEventListener('sesion-vencida', cerrar);
    return () => window.removeEventListener('sesion-vencida', cerrar);
  }, [cerrar]);

  const ingresar = (nueva) => {
    guardarSesion(nueva);
    setSesion(nueva);
    navegar('/pedidos');
  };

  const salir = async () => {
    await api('/auth/logout', { method: 'POST' }).catch(() => {});
    cerrar();
  };

  const coordina = sesion && sesion.usuario.rol !== 'REPARTIDOR';
  /** Muestra la página solo si se cumple la condición. */
  const privada = (pagina, permitido = Boolean(sesion)) =>
    permitido ? pagina : <Navigate to={sesion ? '/pedidos' : '/ingreso'} replace />;

  return (
    <>
      <Barra sesion={sesion} onSalir={salir} />
      <main>
        <Routes>
          <Route path="/ingreso" element={<Ingreso onIngreso={ingresar} />} />
          <Route path="/seguimiento" element={<Seguimiento />} />
          <Route path="/pedidos" element={privada(<Pedidos rol={sesion?.usuario.rol} />)} />
          <Route path="/pedidos/nuevo" element={privada(<NuevoPedido />, coordina)} />
          <Route path="/pedidos/:guia" element={privada(<DetallePedido rol={sesion?.usuario.rol} />)} />
          <Route path="/clientes" element={privada(<Clientes />, coordina)} />
          <Route path="/novedades" element={privada(<Novedades rol={sesion?.usuario.rol} />)} />
          <Route path="*" element={<Navigate to={sesion ? '/pedidos' : '/ingreso'} replace />} />
        </Routes>
      </main>
    </>
  );
}
