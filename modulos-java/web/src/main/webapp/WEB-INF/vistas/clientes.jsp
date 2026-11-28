<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Clientes · RutaClara</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
  <%@ include file="encabezado.jspf" %>
  <main>
    <h1>Clientes</h1>
    <p class="subtitulo">Registro, consulta, actualización y eliminación con servlets, JSP y JDBC</p>

    <c:if test="${not empty mensaje}">
      <p class="mensaje ok" role="status"><c:out value="${mensaje}"/></p>
    </c:if>
    <c:if test="${not empty errores}">
      <div class="mensaje error" role="alert">
        <c:forEach var="error" items="${errores}"><div><c:out value="${error}"/></div></c:forEach>
      </div>
    </c:if>

    <section class="tarjeta">
      <h2>${empty cliente or cliente.id() == 0 ? 'Registrar cliente' : 'Actualizar cliente'}</h2>
      <%-- Formulario con metodo POST --%>
      <form method="post" action="${pageContext.request.contextPath}/clientes">
        <input type="hidden" name="ficha" value="${sessionScope.ficha}">
        <input type="hidden" name="id" value="${empty cliente ? 0 : cliente.id()}">
        <div class="campos">
          <div><label for="nombre">Nombre</label>
            <input id="nombre" name="nombre" maxlength="80" required value="<c:out value='${empty cliente ? "" : cliente.nombre()}'/>"></div>
          <div><label for="telefono">Teléfono (10 dígitos)</label>
            <input id="telefono" name="telefono" pattern="[0-9]{10}" required value="<c:out value='${empty cliente ? "" : cliente.telefono()}'/>"></div>
          <div><label for="correo">Correo (opcional)</label>
            <input id="correo" name="correo" type="email" maxlength="120" value="<c:out value='${empty cliente ? "" : cliente.correo()}'/>"></div>
          <label class="casilla ancho"><input type="checkbox" name="autoriza" required ${not empty cliente and cliente.autorizaDatos() ? 'checked' : ''}>
            Autoriza el tratamiento de datos personales (Ley 1581 de 2012)</label>
        </div>
        <div class="acciones">
          <button class="boton" type="submit">Guardar</button>
          <a class="boton secundario" href="${pageContext.request.contextPath}/clientes">Cancelar</a>
        </div>
      </form>
    </section>

    <section class="tarjeta">
      <h2>Listado</h2>
      <%-- Formulario de busqueda con metodo GET --%>
      <form method="get" action="${pageContext.request.contextPath}/clientes" class="filtros">
        <div><label for="buscar">Nombre o teléfono</label>
          <input id="buscar" name="buscar" type="search" value="<c:out value='${param.buscar}'/>"></div>
        <button class="boton" type="submit">Buscar</button>
      </form>
      <div class="tabla-envoltura">
        <table>
          <thead><tr><th>Id</th><th>Nombre</th><th>Teléfono</th><th>Correo</th><th>Acciones</th></tr></thead>
          <tbody>
            <c:forEach var="fila" items="${clientes}">
              <tr>
                <td>${fila.id()}</td>
                <td><c:out value="${fila.nombre()}"/></td>
                <td><c:out value="${fila.telefono()}"/></td>
                <td><c:out value="${empty fila.correo() ? '-' : fila.correo()}"/></td>
                <td class="acciones-fila">
                  <a class="boton secundario" href="${pageContext.request.contextPath}/clientes?editar=${fila.id()}">Editar</a>
                  <form method="post" action="${pageContext.request.contextPath}/clientes"
                        onsubmit="return confirm('¿Eliminar este cliente?')">
                    <input type="hidden" name="ficha" value="${sessionScope.ficha}">
                    <input type="hidden" name="id" value="${fila.id()}">
                    <button class="boton peligro" type="submit" name="accion" value="eliminar">Eliminar</button>
                  </form>
                </td>
              </tr>
            </c:forEach>
            <c:if test="${empty clientes}"><tr><td colspan="5">No hay clientes con ese criterio.</td></tr></c:if>
          </tbody>
        </table>
      </div>
    </section>
  </main>
</body>
</html>
