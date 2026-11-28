# Endpoints

## Servicio de autenticación (AA5-EV01) · http://localhost:8081
| Método | Ruta | Cuerpo | Respuestas |
|---|---|---|---|
| POST | `/api/registro` | `{"usuario":"ana","clave":"Clave-segura-1"}` | 201 registrado · 409 ya existe · 400 datos inválidos |
| POST | `/api/login` | `{"usuario":"ana","clave":"Clave-segura-1"}` | 200 "Autenticacion satisfactoria" · 401 "Error en la autenticacion" |

Reglas: usuario de 4 a 40 caracteres (letras, números, `.`, `_`, `-`); clave de 8 a 72. La clave se guarda con BCrypt.

## API del proyecto (AA5-EV03) · http://localhost:8080
Todas las rutas, salvo el ingreso y el seguimiento, requieren `Authorization: Bearer <token>`.
Roles: **A** administrador, **C** coordinador, **R** repartidor.

| Método | Ruta | Rol | Descripción | Códigos |
|---|---|---|---|---|
| POST | `/api/auth/login` | todos | Cuerpo `{"correo","clave"}`; entrega token (2 horas) | 200, 400, 401 |
| GET | `/api/auth/yo` | A C R | Usuario de la sesión | 200, 401 |
| POST | `/api/auth/logout` | A C R | Cierra la sesión | 204 |
| GET | `/api/catalogos` | A C R | Productos, repartidores y tipos de novedad | 200 |
| GET | `/api/clientes` | A C | Lista clientes | 200, 403 |
| GET | `/api/clientes/{id}` | A C | Consulta un cliente | 200, 404 |
| POST | `/api/clientes` | A C | `{"nombre","telefono","correo","autorizaDatos"}` | 201, 400, 409 |
| PUT | `/api/clientes/{id}` | A C | Actualiza (mismo cuerpo) | 200, 400, 404, 409 |
| DELETE | `/api/clientes/{id}` | A C | Elimina si no tiene pedidos | 204, 404, 409 |
| GET | `/api/pedidos?estado=` | A C R | Lista; el repartidor ve solo los suyos | 200 |
| GET | `/api/pedidos/{guia}` | A C R | Detalle e historial | 200, 403, 404 |
| POST | `/api/pedidos` | A C | `{"idCliente","direccion":{"departamento","municipio","barrio","detalle"},"formaPago":"CONTRAENTREGA o PAGADO","fechaPrometida","observaciones","items":[{"idProducto","cantidad"}]}` | 201, 400, 404, 409 |
| PUT | `/api/pedidos/{guia}` | A C | `{"fechaPrometida","observaciones"}` | 200, 400, 404, 409 |
| DELETE | `/api/pedidos/{guia}` | A C | Solo registrados o cancelados | 204, 404, 409 |
| PATCH | `/api/pedidos/{guia}/estado` | A C R | `{"estado","comentario"}` según el flujo | 200, 403, 409 |
| POST | `/api/pedidos/{guia}/asignacion` | A C | `{"idRepartidor"}` | 200, 404, 409 |
| GET | `/api/novedades` | A C R | Lista novedades | 200 |
| POST | `/api/novedades` | A C R | `{"guia","idTipo","descripcion"}` (pedido en ruta) | 201, 400, 403, 409 |
| PUT | `/api/novedades/{id}/solucion` | A C | `{"solucion"}` | 200, 404, 409 |
| GET | `/api/publico/seguimiento/{guia}` | público | Estados y fechas, sin datos personales | 200, 404 |

## Flujo de estados
REGISTRADO → ASIGNADO → EN_RUTA → ENTREGADO. Desde EN_RUTA puede pasar a NOVEDAD y de allí a EN_RUTA o DEVUELTO. Se puede CANCELAR antes de salir.

## Formato de error
`{"error":"mensaje","campos":{"campo":"motivo"}}`
