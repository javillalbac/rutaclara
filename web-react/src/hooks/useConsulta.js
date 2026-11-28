import { useCallback, useEffect, useState } from 'react';
import { api } from '../api.js';

/** Hook propio: consulta una ruta de la API y permite recargarla. */
export default function useConsulta(ruta) {
  const [datos, setDatos] = useState(null);
  const [error, setError] = useState('');

  const recargar = useCallback(async () => {
    try {
      setDatos(await api(ruta));
      setError('');
    } catch (e) {
      setError(e.message);
    }
  }, [ruta]);

  useEffect(() => {
    setDatos(null);
    recargar();
  }, [recargar]);

  return { datos, error, recargar, setDatos };
}
