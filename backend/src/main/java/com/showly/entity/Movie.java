package com.showly.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "movie")
public class Movie {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String title;
    @Column(length = 2000)
    private String synopsis;
    private String language;
    private String genre;
    private Integer durationMin;
    private String certificate;
    private BigDecimal rating;
    private LocalDate releaseDate;
    private String posterTheme;

    protected Movie() {}
    public Movie(String title, String synopsis, String language, String genre, Integer durationMin,
                 String certificate, BigDecimal rating, LocalDate releaseDate, String posterTheme) {
        this.title = title; this.synopsis = synopsis; this.language = language; this.genre = genre;
        this.durationMin = durationMin; this.certificate = certificate; this.rating = rating;
        this.releaseDate = releaseDate; this.posterTheme = posterTheme;
    }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getSynopsis() { return synopsis; }
    public String getLanguage() { return language; }
    public String getGenre() { return genre; }
    public Integer getDurationMin() { return durationMin; }
    public String getCertificate() { return certificate; }
    public BigDecimal getRating() { return rating; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public String getPosterTheme() { return posterTheme; }
}
