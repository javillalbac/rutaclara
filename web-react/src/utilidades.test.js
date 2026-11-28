import { describe, expect, it } from 'vitest';
import { mensajeDeError } from './api.js';
import { accionesDisponibles, fecha, pesos } from './utilidades.js';

describe('utilidades', () => {
  it('ofrece solo las acciones permitidas', () => {
    expect(accionesDisponibles('ASIGNADO', 'COORDINADOR')).toEqual(['EN_RUTA', 'CANCELADO']);
    expect(accionesDisponibles('ASIGNADO', 'REPARTIDOR')).toEqual(['EN_RUTA']);
    expect(accionesDisponibles('ENTREGADO', 'COORDINADOR')).toEqual([]);
  });

  it('da formato a valores y fechas', () => {
    expect(pesos(89900).replace(/\s/g, ' ')).toBe('$ 89.900');
    expect(fecha('2026-11-20T08:15:00')).toBe('2026-11-20 08:15');
    expect(fecha(null)).toBe('');
  });

  it('resume los errores de validación', () => {
    expect(mensajeDeError({ error: 'Datos invalidos', campos: { telefono: 'debe tener 10 digitos' } }, 400))
      .toBe('Datos invalidos. telefono: debe tener 10 digitos');
    expect(mensajeDeError(null, 500)).toBe('Error 500');
  });
});
