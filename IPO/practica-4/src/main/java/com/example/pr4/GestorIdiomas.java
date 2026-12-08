package com.example.pr4;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class GestorIdiomas {

    private static List<String> textos = new ArrayList<>();
    private static List<String> rutasImagenes = new ArrayList<>();
    private static String idiomaActual = "es";
    private static List<String> idiomasDisponibles = new ArrayList<>();

    public static void cargarIdiomasDisponibles() {
        idiomasDisponibles.clear();

        try (BufferedReader reader = new BufferedReader(
                new FileReader(new File("Idiomas.txt")))) {

            //Leer el número de idiomas disponibles
            String numeroIdiomasLinea = reader.readLine();
            if (numeroIdiomasLinea == null) throw new RuntimeException("Formato del archivo incorrecto: falta el número de idiomas.");
            int numeroIdiomas = Integer.parseInt(numeroIdiomasLinea.trim());

            //Leer los datos de cada idioma
            for (int i = 0; i < numeroIdiomas; i++) {
                //Leer el idioma actual
                String idioma = reader.readLine();
                if (idioma == null || idioma.trim().isEmpty()) throw new RuntimeException("Formato del archivo incorrecto: falta un idioma.");
                idiomasDisponibles.add(idioma.trim());

                //Leer el número de textos y avanzar esas líneas
                String numeroTextosLinea = reader.readLine();
                if (numeroTextosLinea == null) throw new RuntimeException("Formato del archivo incorrecto: faltan textos.");
                int numeroTextos = Integer.parseInt(numeroTextosLinea.trim());

                for (int j = 0; j < numeroTextos; j++) {
                    if (reader.readLine() == null) throw new RuntimeException("Formato del archivo incorrecto: faltan textos.");
                }

                //Leer el número de imágenes y avanzar esas líneas
                String numeroImagenesLinea = reader.readLine();
                if (numeroImagenesLinea == null) throw new RuntimeException("Formato del archivo incorrecto: faltan imágenes.");
                int numeroImagenes = Integer.parseInt(numeroImagenesLinea.trim());

                for (int j = 0; j < numeroImagenes; j++) {
                    if (reader.readLine() == null) throw new RuntimeException("Formato del archivo incorrecto: faltan imágenes.");
                }
            }

            if (idiomasDisponibles.isEmpty()) {
                throw new RuntimeException("No se encontraron idiomas disponibles en el archivo.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error al cargar los idiomas disponibles.", e);
        }
    }


    public static List<String> getIdiomasDisponibles() {
        if (idiomasDisponibles.isEmpty()) {
            cargarIdiomasDisponibles();
        }
        return idiomasDisponibles;
    }

    public static void cargarIdioma(String idioma) {
        textos.clear();
        rutasImagenes.clear();
        idiomaActual = idioma;

        try (BufferedReader reader = new BufferedReader(
                new FileReader(new File("Idiomas.txt")))) {

            String linea;
            boolean esIdiomaActual = false;

            while ((linea = reader.readLine()) != null) {
                if (linea.trim().equals(idioma)) {
                    esIdiomaActual = true;

                    //Leer textos
                    int numeroTextos = Integer.parseInt(reader.readLine().trim());
                    for (int i = 0; i < numeroTextos; i++) {
                        textos.add(reader.readLine().trim());
                    }

                    //Leer imágenes
                    int numeroImagenes = Integer.parseInt(reader.readLine().trim());
                    for (int i = 0; i < numeroImagenes; i++) {
                        rutasImagenes.add(reader.readLine().trim());
                    }

                    break;
                }
            }

            if (!esIdiomaActual) {
                throw new RuntimeException("Idioma no encontrado en el archivo.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error al cargar el idioma: " + idioma, e);
        }
    }

    public static String getTexto(int indice) {
        if (indice >= 0 && indice < textos.size()) {
            return textos.get(indice);
        }
        return "Texto no disponible";
    }

    public static String getRutaImagen(int indice) {
        if (indice >= 0 && indice < rutasImagenes.size()) {
            return rutasImagenes.get(indice);
        }
        return null;
    }

    public static String getIdiomaActual() {
        return idiomaActual;
    }
}
