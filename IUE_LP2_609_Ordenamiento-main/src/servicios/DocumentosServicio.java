package servicios;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import modelos.Documento;
import modelos.RangoBusqueda;

public class DocumentosServicio {

    
    // Esto es crucial para que los algoritmos puedan reordenar los elementos usando '.set()'.
    private static List<Documento> documentos = new ArrayList<>();
    private static String[] encabezados = new String[] { "#", "Primer Apellido", "Segundo Apellido", "Nombres",
            "Documento" };

    public static String[] getEncabezados() {
        return encabezados;
    }

    public static void cargar(String nombreArchivo) {
        try {
            try (var lineas = Files.lines(Paths.get(nombreArchivo))) {
                documentos = lineas
                        .skip(1)
                        .map(linea -> linea.split(";"))
                        .map(partes -> new Documento(partes[0], partes[1], partes[2], partes[3]))
                        .collect(Collectors.toList());
            }

        } catch (Exception e) {
            e.printStackTrace(); 
            documentos = new ArrayList<>();
        }
    }

    public static void mostrar(JTable tbl) {
         
        var datos = documentos.stream()
                .map(documento -> new String[] {
                        String.valueOf(documentos.indexOf(documento) + 1),
                        documento.getApellido1(),
                        documento.getApellido2(),
                        documento.getNombre(),
                        documento.getDocumento()
                })
                .toArray(String[][]::new);

        var dtm = new DefaultTableModel(datos, encabezados);
        tbl.setModel(dtm);
    }

    /******** Ordenamiento *******/

    private static boolean esMayor(Documento d1, Documento d2, int criterio) {
        if (criterio == 0) { // primero por el Nombre Completo y luego por el Tipo de Documento
            return d1.getNombreCompleto().compareTo(d2.getNombreCompleto()) > 0 ||
                    (d1.getNombreCompleto().equals(d2.getNombreCompleto())
                            && d1.getDocumento().compareTo(d2.getDocumento()) > 0);

        }
        // primero por el Tipo de Documento y luego por el Nombre Completo
        return d1.getDocumento().compareTo(d2.getDocumento()) > 0 ||
                (d1.getDocumento().equals(d2.getDocumento())
                        && d1.getNombreCompleto().compareTo(d2.getNombreCompleto()) > 0);
    }

    private static void intercambiar(int i, int j) {
        if (0 <= i && i < documentos.size() && 0 <= j && j < documentos.size()) {
            var aux = documentos.get(i);
            documentos.set(i, documentos.get(j));
            documentos.set(j, aux);
        }
    }

    // Algoritmo 1: Burbuja 
    public static void ordenarBurbuja(int criterio) {
        for (int i = 0; i < documentos.size() - 1; i++) {
            for (int j = i + 1; j < documentos.size(); j++) {
                if (esMayor(documentos.get(i), documentos.get(j), criterio)) {
                    intercambiar(i, j);
                }
            }
        }
    }

    // Algoritmo 2: QuickSort / Rápido 
    private static int getPivote(int inicio, int fin, int criterio) {
        int pivote = inicio;
        var documentoPivote = documentos.get(pivote);
        for (int i = inicio + 1; i <= fin; i++) {
            if (esMayor(documentoPivote, documentos.get(i), criterio)) {
                pivote++;
                if (i != pivote)
                    intercambiar(i, pivote);
            }
        }
        if (inicio != pivote)
            intercambiar(inicio, pivote);
        return pivote;
    }

    private static void ordenarRapido(int inicio, int fin, int criterio) {
        if (inicio >= fin) {
            return;
        } else {
            var pivote = getPivote(inicio, fin, criterio);
            ordenarRapido(inicio, pivote - 1, criterio);
            ordenarRapido(pivote + 1, fin, criterio);
        }
    }

    public static void ordenarRapido(int criterio) {
        ordenarRapido(0, documentos.size() - 1, criterio);
    }

    // Algoritmo 3: Inserción 
    public static void ordenarInsercion(int criterio) {
        int n = documentos.size();
        for (int i = 1; i < n; i++) {
            int j = i;
            while (j > 0 && esMayor(documentos.get(j - 1), documentos.get(j), criterio)) {
                intercambiar(j - 1, j);
                j--;
            }
        }
    }

    // Algoritmo 4: Selección 
    public static void ordenarSeleccion(int criterio) {
        int n = documentos.size();
        for (int i = 0; i < n - 1; i++) {
            int indiceMinimo = i;
            for (int j = i + 1; j < n; j++) {
                if (esMayor(documentos.get(indiceMinimo), documentos.get(j), criterio)) {
                    indiceMinimo = j;
                }
            }
            if (indiceMinimo != i) {
                intercambiar(i, indiceMinimo);
            }
        }
    }

    // Algoritmo 5: Mezcla / MergeSort 
    private static void mezclar(int inicio, int mitad, int fin, int criterio) {
        java.util.List<Documento> izquierda = new java.util.ArrayList<>(documentos.subList(inicio, mitad + 1));
        java.util.List<Documento> derecha = new java.util.ArrayList<>(documentos.subList(mitad + 1, fin + 1));

        int i = 0, j = 0;
        int k = inicio;

        while (i < izquierda.size() && j < derecha.size()) {
            if (esMayor(izquierda.get(i), derecha.get(j), criterio)) {
                documentos.set(k, derecha.get(j));
                j++;
            } else {
                documentos.set(k, izquierda.get(i));
                i++;
            }
            k++;
        }

        while (i < izquierda.size()) {
            documentos.set(k, izquierda.get(i));
            i++;
            k++;
        }

        while (j < derecha.size()) {
            documentos.set(k, derecha.get(j));
            j++;
            k++;
        }
    }

    private static void ordenarMezcla(int inicio, int fin, int criterio) {
        if (inicio < fin) {
            int mitad = inicio + (fin - inicio) / 2;
            ordenarMezcla(inicio, mitad, criterio);
            ordenarMezcla(mitad + 1, fin, criterio);
            mezclar(inicio, mitad, fin, criterio);
        }
    }

    public static void ordenarMezcla(int criterio) {
        if (documentos.size() > 1) {
            ordenarMezcla(0, documentos.size() - 1, criterio);
        }
    }

    /******** Busqueda *******/

    private static String ajustarDatoBusqueda(String dato) {
        return dato.trim()
                .toLowerCase()
                .replace("á", "a")
                .replace("é", "e")
                .replace("í", "i")
                .replace("ó", "o")
                .replace("ú", "u")
                .replace("ü", "u");
    }

    private static int busquedaBinariaPorNombreCompleto(String dato, int inicio, int fin) {
        if (inicio > fin)
            return -1;

        var mitad = (inicio + fin) / 2;
        var datoAComparar = ajustarDatoBusqueda(documentos.get(mitad).getNombreCompleto());

        if (datoAComparar.startsWith(dato))
            return mitad;

        if (datoAComparar.compareTo(dato) > 0)
            return busquedaBinariaPorNombreCompleto(dato, inicio, mitad - 1);

        return busquedaBinariaPorNombreCompleto(dato, mitad + 1, fin);
    }

    public static RangoBusqueda busquedaBinariaPorNombreCompleto(String dato) {
        dato = ajustarDatoBusqueda(dato);
        var posicion = busquedaBinariaPorNombreCompleto(dato, 0, documentos.size() - 1);

        if (posicion == -1)
            return null;

        var inicio = posicion;
        while (inicio > 0) {
            var datoAComparar = ajustarDatoBusqueda(documentos.get(inicio - 1).getNombreCompleto());
            if (!datoAComparar.startsWith(dato))
                break;
            inicio--;
        }
        
        var fin = posicion;
        while (fin < documentos.size() - 1) { 
            var datoAComparar = ajustarDatoBusqueda(documentos.get(fin + 1).getNombreCompleto());
            if (!datoAComparar.startsWith(dato))
                break;
            fin++;
        }

        return new RangoBusqueda(inicio, fin);
    }
}