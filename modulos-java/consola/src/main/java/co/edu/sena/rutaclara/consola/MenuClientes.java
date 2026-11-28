package co.edu.sena.rutaclara.consola;

import co.edu.sena.rutaclara.datos.ClienteDao;
import co.edu.sena.rutaclara.datos.DatosException;
import co.edu.sena.rutaclara.modelo.Cliente;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

/** Aplicacion de consola del modulo de clientes (conexion a la base de datos con JDBC). */
public class MenuClientes {

    private final ClienteDao dao = new ClienteDao();
    private final Scanner entrada = new Scanner(System.in, StandardCharsets.UTF_8);
    private final PrintStream salida = new PrintStream(System.out, true, StandardCharsets.UTF_8);

    public static void main(String[] args) {
        new MenuClientes().ejecutar();
    }

    private void ejecutar() {
        while (true) {
            salida.println("\n=== RutaClara - Clientes ===");
            salida.println("1. Registrar  2. Consultar  3. Actualizar  4. Eliminar  0. Salir");
            String opcion = leer("Opcion");
            try {
                switch (opcion) {
                    case "1" -> registrar();
                    case "2" -> consultar();
                    case "3" -> actualizar();
                    case "4" -> eliminar();
                    case "0" -> {
                        salida.println("Hasta luego.");
                        return;
                    }
                    default -> salida.println("Opcion no valida.");
                }
            } catch (DatosException e) {
                salida.println("Error: " + e.getMessage());
            }
        }
    }

    private void registrar() throws DatosException {
        Cliente cliente = pedirDatos(0);
        if (esValido(cliente)) {
            salida.println("Cliente guardado con id " + dao.insertar(cliente));
        }
    }

    private void consultar() throws DatosException {
        List<Cliente> clientes = dao.buscar(leer("Nombre o telefono (Enter para todos)"));
        salida.printf("%-5s %-28s %-12s %s%n", "ID", "NOMBRE", "TELEFONO", "CORREO");
        for (Cliente c : clientes) {
            salida.printf("%-5d %-28s %-12s %s%n", c.id(), c.nombre(), c.telefono(),
                    c.correo() == null ? "-" : c.correo());
        }
        salida.println(clientes.size() + " cliente(s).");
    }

    private void actualizar() throws DatosException {
        int id = leerNumero("Id del cliente a actualizar");
        if (dao.consultar(id).isEmpty()) {
            salida.println("No existe un cliente con ese id.");
            return;
        }
        Cliente cliente = pedirDatos(id);
        if (esValido(cliente) && dao.actualizar(cliente)) {
            salida.println("Cliente actualizado.");
        }
    }

    private void eliminar() throws DatosException {
        int id = leerNumero("Id del cliente a eliminar");
        if (!leer("Confirma la eliminacion (s/n)").equalsIgnoreCase("s")) {
            salida.println("Operacion cancelada.");
            return;
        }
        salida.println(dao.eliminar(id) ? "Cliente eliminado." : "No existe un cliente con ese id.");
    }

    private Cliente pedirDatos(int id) {
        return new Cliente(id, leer("Nombre"), leer("Telefono (10 digitos)"), leer("Correo (opcional)"),
                leer("Autoriza el tratamiento de datos (s/n)").equalsIgnoreCase("s"));
    }

    private boolean esValido(Cliente cliente) {
        cliente.validar().forEach(error -> salida.println("- " + error));
        return cliente.validar().isEmpty();
    }

    private String leer(String mensaje) {
        salida.print(mensaje + ": ");
        // Si se cierra la entrada, el programa termina sin error
        return entrada.hasNextLine() ? entrada.nextLine().trim() : "0";
    }

    private int leerNumero(String mensaje) {
        try {
            return Integer.parseInt(leer(mensaje));
        } catch (NumberFormatException e) {
            salida.println("Debe escribir un numero.");
            return -1;
        }
    }
}
