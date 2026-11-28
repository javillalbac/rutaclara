// Datos y funciones compartidas por varios componentes
export const ESTADOS = {
  REGISTRADO: 'Registrado',
  ASIGNADO: 'Asignado',
  EN_RUTA: 'En ruta',
  NOVEDAD: 'Con novedad',
  ENTREGADO: 'Entregado',
  DEVUELTO: 'Devuelto',
  CANCELADO: 'Cancelado',
};

/** Cambios de estado que se ofrecen como botón (la API vuelve a validarlos). */
export function accionesDisponibles(estado, rol) {
  const todas = {
    REGISTRADO: ['CANCELADO'],
    ASIGNADO: ['EN_RUTA', 'CANCELADO'],
    EN_RUTA: ['ENTREGADO'],
    NOVEDAD: ['EN_RUTA', 'DEVUELTO'],
  }[estado] ?? [];
  return rol === 'REPARTIDOR' ? todas.filter((e) => e !== 'CANCELADO') : todas;
}

export const pesos = (valor) =>
  new Intl.NumberFormat('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 }).format(valor ?? 0);

export const fecha = (texto) => (texto ? texto.replace('T', ' ').slice(0, 16) : '');
