package com.jezrael.cine.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "pelicula")
public class Pelicula {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 80)
    private String genero;

    // SMALLINT UNSIGNED (0..65535): se enlaza como INTEGER (setInt); como SMALLINT con signo (short) 32768 se desbordaría.
    // columnDefinition mantiene la validación contra el tipo real de cine.sql.
    @JdbcTypeCode(SqlTypes.INTEGER)
    @Column(name = "duracion_min", nullable = false, columnDefinition = "smallint unsigned")
    private Integer duracionMin;

    @Column(nullable = false, length = 1000)
    private String sinopsis;

    @Column(nullable = false)
    private boolean activa = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
    public Integer getDuracionMin() { return duracionMin; }
    public void setDuracionMin(Integer duracionMin) { this.duracionMin = duracionMin; }
    public String getSinopsis() { return sinopsis; }
    public void setSinopsis(String sinopsis) { this.sinopsis = sinopsis; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
}
