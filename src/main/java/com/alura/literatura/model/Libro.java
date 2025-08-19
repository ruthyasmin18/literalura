package com.alura.literatura.model;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "libros")
public class Libro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String  titulo;
    @ManyToOne
    @JoinColumn(name = "id_autor")
    private Autor autor;
    private List<String> idiomas;
    private Double numeroDeDescargas;

    public Libro(){}

    public Libro(DatosLibro libroDatos) {
        this.titulo = libroDatos.titulo();
        this.numeroDeDescargas = libroDatos.numeroDescargas();

        if(!libroDatos.idiomas().isEmpty()) {
            this.idiomas = libroDatos.idiomas();
        }

    }

    @Override
    public String toString() {
        return "titulo= " + titulo + '\'' +
                ", autores= " + autor +
                ", idioma= " + idiomas + '\'' +
                ", numeroDeDescargas=" + numeroDeDescargas + '\'';
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Autor getAutor() {
        return autor;
    }

    public void setAutor(Autor autor) {
        this.autor = autor;
    }

    public List<String> getIdiomas() {
        return idiomas;
    }

    public void setIdioma(List<String> idioma) {
        this.idiomas = idioma;
    }

    public Double getNumeroDeDescargas() {
        return numeroDeDescargas;
    }

    public void setNumeroDeDescargas(Double numeroDeDescargas) {
        this.numeroDeDescargas = numeroDeDescargas;
    }


}
