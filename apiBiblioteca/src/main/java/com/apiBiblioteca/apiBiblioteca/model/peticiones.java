package com.apiBiblioteca.apiBiblioteca.model;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
@RestController
@RequestMapping("/api")
public class peticiones {

    private List<Libro> listaLibros = new ArrayList<>();
    public peticiones() {
        listaLibros.add(new Libro("L001", "978-3-16-148410-0", "Cien años de soledad", "Gabriel García Márquez", 1967, true));
        listaLibros.add(new Libro("L002", "978-0-452-28423-4", "1984", "George Orwell", 1949, false));
        listaLibros.add(new Libro("L003", "978-0-06-112008-4", "To Kill a Mockingbird", "Harper Lee", 1960, true));
        listaLibros.add(new Libro("L004", "978-0-7432-7356-5", "The Great Gatsby", "F. Scott Fitzgerald", 1925, true));
        listaLibros.add(new Libro("L005", "978-0-14-143951-8", "Pride and Prejudice", "Jane Austen", 1813, false));
    }

    // 1.	GET /libros
    @GetMapping("/libros")
    public ResponseEntity<List<Libro>> obtenerTodosLosLibros() {
        return ResponseEntity
                .status(HttpStatus.OK) // 200 OK
                .header("Content-Type", "application/json")
                .header("Cache-Control", "no-cache")
                .header("X-API-Version", "1.0")
                .header("X-Response-Time", LocalDateTime.now().toString())
                .body(listaLibros);
    }

    // 2.	GET /libros/{id}
    @GetMapping("/libros/{id}")
    public ResponseEntity<Libro> obtenerLibroPorId(@PathVariable String id) {
        Optional<Libro> libroEncontrado = listaLibros.stream()
                .filter(libro -> libro.getId().equals(id))
                .findFirst();

        if (libroEncontrado.isEmpty()) { // 404 NOT FOUND.
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        // 200 OK.
        return ResponseEntity
                .status(HttpStatus.OK)
                .header("Content-Type", "application/json")
                .header("Cache-Control", "no-cache")
                .header("X-API-Version", "1.0")
                .header("X-Response-Time", LocalDateTime.now().toString())
                .body(libroEncontrado.get());
    }

    // 3.	GET /libros/buscar?autor=...&anio=...
    @GetMapping("/libros/buscar")
    public ResponseEntity<List<Libro>> buscarLibros(
            @RequestParam String autor,
            @RequestParam(required = false) Integer anio) {

        List<Libro> resultado = new ArrayList<>();
        for (Libro libro : listaLibros) {
            if (libro.getAutor().equalsIgnoreCase(autor)) {
                resultado.add(libro);
            }
        }

        if (anio != null) {
            List<Libro> filtradoPorAnio = new ArrayList<>();
            for (Libro libro : resultado) {
                if (libro.getAnioPublicacion() == anio) {
                    filtradoPorAnio.add(libro);
                }
            }
            resultado = filtradoPorAnio;
        }

        if (resultado.isEmpty()) { // 404 NOT FOUND.
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        // 200 OK.
        return ResponseEntity.status(HttpStatus.OK).body(resultado);
    }

    // 4.	POST /libros
    @PostMapping("/libros")
    public ResponseEntity<Libro> crearLibroResponseEntity(@RequestBody Libro nuevoLibro) {
        if (nuevoLibro.getId() == null || nuevoLibro.getId().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        if (nuevoLibro.getTitulo() == null || nuevoLibro.getTitulo().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        for (Libro libro : listaLibros) {
            if (libro.getId().equals(nuevoLibro.getId())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).build();
            }
        }

        listaLibros.add(nuevoLibro);
        System.out.println("Libro creado");
        System.out.println("ID: " + nuevoLibro.getId());
        System.out.println("ISBN: " + nuevoLibro.getIsbn());
        System.out.println("Título: " + nuevoLibro.getTitulo());
        System.out.println("Autor: " + nuevoLibro.getAutor());
        System.out.println("Año: " + nuevoLibro.getAnioPublicacion());

        // 201 CREATED
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .header("Content-Type", "application/json")
                .header("Cache-Control", "no-cache")
                .header("X-App-Version", "1.0")
                .header("X-Response-Time", LocalDateTime.now().toString())
                .body(nuevoLibro);

    }

    @GetMapping("/pruebaResponseEntity")
    ResponseEntity<String> traerRespuesta() {
        return new ResponseEntity<>("Esta es una prueba exitosa", HttpStatus.OK);
    }

    @GetMapping("/libros/traerResponseEntity")
    public ResponseEntity<List<Libro>> traerLibrosResponseEntity() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .header("Content-Type", "application/json")
                .header("Cache-Control", "no-cache")
                .header("X-App-Version", "1.0")
                .header("X-Response-Time", LocalDateTime.now().toString())
                .body(listaLibros);
    }
}