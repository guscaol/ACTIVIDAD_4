public class Main {
    public static void main(String[] args) {
        String rutaArchivo = "addressbook.csv"; // Cambia la ruta si lo deseas
        AddressBook ab = new AddressBook();
        ab.runMenu(rutaArchivo);
    }
}