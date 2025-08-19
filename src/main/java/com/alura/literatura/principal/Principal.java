package com.alura.literatura.principal;

import com.alura.literatura.model.Autor;
import com.alura.literatura.model.Datos;
import com.alura.literatura.model.DatosLibro;
import com.alura.literatura.model.Libro;
import com.alura.literatura.repository.AutorRepository;
import com.alura.literatura.repository.LibroRepository;
import com.alura.literatura.service.ConsumoAPI;
import com.alura.literatura.service.ConvierteDatos;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Principal {
    private Scanner teclado = new Scanner(System.in);
    private ConsumoAPI consumoApi = new ConsumoAPI();
    private ConvierteDatos conversor = new ConvierteDatos();
    private final String URL_BASE = "https://gutendex.com/books/";
    private LibroRepository libroRepository;
    private AutorRepository autorRepository;

    public Principal(LibroRepository libroRepository, AutorRepository autorRepository) {
        this.autorRepository = autorRepository;
        this.libroRepository = libroRepository;
    }

    public void MostrarMenu() {
        int opc = -1;
        while (opc != 6) {
            System.out.println("-------------------------");
            System.out.println("""
                    Elija una opción por medio de su número:
                    1. Buscar libro por título
                    2. Listar libros registrados
                    3. Listar autores registrados
                    4. Listar autores vivos en un determinado año
                    5. Listar libros por idioma
                    6. Salir""");

            opc = teclado.nextInt();
            teclado.nextLine();

            switch (opc) {
                case 1 -> buscarLibroPorTitulo();
                case 2 -> mostrarLibrosRegistrados();
                case 3 -> mostrarAutoresRegistrados();
                case 4 -> mostrarAutoresVivos();
                case 5 -> mostrarLibrosPorIdioma();
                case 6 -> System.out.println("Saliendo del programa...");
                default -> System.out.println("Elija una opción válida.");
            }
        }
    }

    private Datos getDatosLibros() {
        System.out.println("Escribe el nombre del libro que deseas buscar:");
        String nombreLibro = teclado.nextLine();
        String json = consumoApi.obtenerDatos(URL_BASE + "?search=" + nombreLibro.replace(" ", "+"));
        Datos datos = conversor.convierteDatos(json, Datos.class);

        if (datos.resultados().isEmpty() || datos.resultados().get(0).titulo() == null) {
            System.out.println("Libro no encontrado en la API.");
            return null;
        }
        return datos;
    }

    private void buscarLibroPorTitulo() {
        Datos datos = getDatosLibros();
        if (datos != null) {
            DatosLibro datosLibro = datos.resultados().get(0);

            // Validar si ya existe el libro por título
            if (libroRepository.findByTituloContainingIgnoreCase(datosLibro.titulo()).isPresent()) {
                System.out.println("El libro ya se encuentra registrado.");
                return;
            }

            Autor autor = null;

            // Si el libro tiene autor, verificar si ya existe en base de datos
            if (!datosLibro.autor().isEmpty()) {
                String nombreAutor = datosLibro.autor().get(0).nombre();
                Optional<Autor> autorExistente = autorRepository.findByNombreContainingIgnoreCase(nombreAutor);

                if (autorExistente.isPresent()) {
                    autor = autorExistente.get();
                } else {
                    autor = new Autor(datosLibro.autor().get(0));
                    autorRepository.save(autor);
                }
            }

            // Crear y guardar el libro
            Libro libro = new Libro(datosLibro);
            libro.setAutor(autor); // Asignar el autor ya persistido

            libroRepository.save(libro);
            System.out.println("Libro nuevo agregado: " + libro.getTitulo());
        }
    }


    private void mostrarLibrosPorIdioma() {
        int seleccion = -1;
        while (seleccion != 0) {
            System.out.println("""
                    Ingresa el idioma a buscar:

                    1. Español
                    2. Inglés
                    3. Francés
                    0. Salir de la búsqueda""");

            seleccion = teclado.nextInt();
            teclado.nextLine();

            String idiomaABuscar = switch (seleccion) {
                case 1 -> "es";
                case 2 -> "en";
                case 3 -> "fr";
                case 0 -> {
                    System.out.println("Saliendo...");
                    yield null;
                }
                default -> {
                    System.out.println("Opción inválida.");
                    yield null;
                }
            };

            if (idiomaABuscar == null) continue;

            List<Libro> libros = libroRepository.buscarPorIdioma(idiomaABuscar);

            if (libros.isEmpty()) {
                System.out.println("¡No hay libros registrados en ese idioma!");
            } else {
                System.out.println("Lista de libros en idioma: " + idiomaABuscar);
                for (Libro libro : libros) {
                    System.out.println("\n----------------------------------------");
                    System.out.println("Libro:      " + libro.getTitulo());
                    System.out.println("Autor:      " + libro.getAutor().getNombre());
                    System.out.println("Idioma:     " + String.join(", ", libro.getIdiomas()));
                    System.out.println("Descargas:  " + libro.getNumeroDeDescargas());
                    System.out.println("----------------------------------------");
                }
            }
        }
    }

    private void mostrarAutoresVivos() {
        System.out.println("Ingrese el año que desea buscar:");
        int fecha = teclado.nextInt();
        teclado.nextLine();

        List<Autor> autores = autorRepository.findForYear(fecha);

        if (autores.isEmpty()) {
            System.out.println("¡No hay autores registrados para ese año!");
        } else {
            System.out.println("Lista de autores vivos en el año " + fecha + ":");
            for (Autor autor : autores) {
                System.out.println("\n----------------------------------------");
                System.out.println("Nombre:        " + autor.getNombre());
                System.out.println("Nacimiento:    " + (autor.getFechaDeNacimiento() != null ? autor.getFechaDeNacimiento() : "Desconocido"));
                System.out.println("Fallecimiento: " + (autor.getFechaDeFallecimiento() != null ? autor.getFechaDeFallecimiento() : "Desconocido"));
                System.out.println("Libros:");
                for (Libro libro : autor.getLibros()) {
                    System.out.println("  - " + libro.getTitulo());
                }
            }
        }
    }

    private void mostrarAutoresRegistrados() {
        List<Autor> autores = autorRepository.findAll();

        if (autores.isEmpty()) {
            System.out.println("¡No hay autores registrados!");
        } else {
            System.out.println("Lista de autores registrados:");
            for (Autor autor : autores) {
                System.out.println("\n----------------------------------------");
                System.out.println("Nombre:        " + autor.getNombre());
                System.out.println("Nacimiento:    " + (autor.getFechaDeNacimiento() != null ? autor.getFechaDeNacimiento() : "Desconocido"));
                System.out.println("Fallecimiento: " + (autor.getFechaDeFallecimiento() != null ? autor.getFechaDeFallecimiento() : "Desconocido"));
                System.out.println("Libros:");
                for (Libro libro : autor.getLibros()) {
                    System.out.println("  - " + libro.getTitulo());
                }
            }
        }
    }

    private void mostrarLibrosRegistrados() {
        List<Libro> libros = libroRepository.findAll();

        if (libros.isEmpty()) {
            System.out.println("No hay libros registrados.");
        } else {
            System.out.println("Lista de libros registrados:");
            for (Libro libro : libros) {
                System.out.println("\n----------------------------------------");
                System.out.println("Título:     " + libro.getTitulo());
                System.out.println("Autor:      " + libro.getAutor().getNombre());
                System.out.println("Idioma:     " + String.join(", ", libro.getIdiomas()));
                System.out.println("Descargas:  " + libro.getNumeroDeDescargas());
                System.out.println("----------------------------------------");
            }
        }
    }
}
