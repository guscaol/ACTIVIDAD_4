import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class AddressBook {

    // Mapa: número (llave) -> nombre (valor)
    private Map<String, String> contacts = new HashMap<>();

    // Carga contactos desde un archivo CSV (numero,nombre por línea, sin encabezado)
    public void load(String filePath) {
        Path path = Paths.get(filePath);
        contacts.clear(); // opcional

        if (!Files.exists(path)) {
            System.out.println("No existe el archivo, se iniciará una agenda vacía.");
            return;
        }

        try (BufferedReader br = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int count = 0;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                // Formato esperado: numero,nombre
                String[] parts = line.split(",", 2); // solo en la primera coma
                if (parts.length < 2) {
                    System.out.println("Línea ignorada (formato inválido): " + line);
                    continue;
                }
                String number = parts[0].trim();
                String name = parts[1].trim();
                if (!number.isEmpty() && !name.isEmpty()) {
                    contacts.put(number, name);
                    count++;
                }
            }
            System.out.println("Se cargaron " + count + " contactos.");
        } catch (IOException e) {
            System.out.println("Error al leer el archivo: " + e.getMessage());
        }
    }

    // Guarda contactos al archivo CSV (numero,nombre por línea)
    public void save(String filePath) {
        Path path = Paths.get(filePath);
        try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (Map.Entry<String, String> e : contacts.entrySet()) {
                // Nota: si el nombre contiene comas, se requeriría comillado; aquí se asume sin comas.
                bw.write(e.getKey() + "," + e.getValue());
                bw.newLine();
            }
            System.out.println("Cambios guardados correctamente.");
        } catch (IOException e) {
            System.out.println("Error al escribir el archivo: " + e.getMessage());
        }
    }

    // Muestra los contactos en el formato solicitado
    public void list() {
        System.out.println("Contactos:");
        if (contacts.isEmpty()) {
            System.out.println("(sin contactos)");
            return;
        }
        for (Map.Entry<String, String> e : contacts.entrySet()) {
            System.out.println(e.getKey() + " : " + e.getValue());
        }
    }

    // Crea un contacto (si ya existe el número, no lo sobreescribe)
    public void create(String number, String name) {
        if (number == null || number.isBlank() || name == null || name.isBlank()) {
            System.out.println("Número y nombre son obligatorios.");
            return;
        }
        if (contacts.containsKey(number)) {
            System.out.println("El número ya existe en la agenda. No se creó el contacto.");
            return;
        }
        contacts.put(number.trim(), name.trim());
        System.out.println("Contacto creado: " + number + " : " + name);
    }

    // Elimina un contacto por número
    public void delete(String number) {
        if (number == null || number.isBlank()) {
            System.out.println("Debes indicar un número.");
            return;
        }
        String removed = contacts.remove(number.trim());
        if (removed == null) {
            System.out.println("No se encontró el número en la agenda.");
        } else {
            System.out.println("Contacto eliminado: " + number + " : " + removed);
        }
    }

    // Menú interactivo con list, create, delete (y utilidades save/load/exit)
    public void runMenu(String filePath) {
        Scanner sc = new Scanner(System.in);

        // Intentar cargar al inicio
        load(filePath);

        boolean salir = false;
        while (!salir) {
            System.out.println("\n--- AddressBook ---");
            System.out.println("1) list   - Mostrar contactos");
            System.out.println("2) create - Crear contacto");
            System.out.println("3) delete - Borrar contacto");
            System.out.println("4) save   - Guardar cambios");
            System.out.println("5) load   - Cargar desde archivo");
            System.out.println("6) exit   - Salir");
            System.out.print("Selecciona una opción: ");

            String opt = sc.nextLine().trim();

            switch (opt) {
                case "1":
                case "list":
                    list();
                    break;
                case "2":
                case "create":
                    System.out.print("Nombre: ");
                    String name = sc.nextLine();
                    System.out.print("Número: ");
                    String number = sc.nextLine();
                    create(number, name);
                    break;
                case "3":
                case "delete":
                    System.out.print("Número a eliminar: ");
                    String toDelete = sc.nextLine();
                    delete(toDelete);
                    break;
                case "4":
                case "save":
                    save(filePath);
                    break;
                case "5":
                case "load":
                    load(filePath);
                    break;
                case "6":
                case "exit":
                    // Guardar antes de salir (opcional)
                    save(filePath);
                    salir = true;
                    System.out.println("¡Hasta luego!");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
        sc.close();
    }
}
