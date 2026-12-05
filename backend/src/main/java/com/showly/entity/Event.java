package com.showly.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "event")
public class Event {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String title;
    private String category;
    private String artist;
    @Column(length = 2000)
    private String synopsis;
    private String language;
    private Integer durationMin;
    private String posterTheme;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "city_id")
    private City city;

    protected Event() {}
    public Event(String title, String category, String artist, String synopsis, String language,
                 Integer durationMin, String posterTheme, City city) {
        this.title = title; this.category = category; this.artist = artist; this.synopsis = synopsis;
        this.language = language; this.durationMin = durationMin; this.posterTheme = posterTheme; this.city = city;
    }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getArtist() { return artist; }
    public String getSynopsis() { return synopsis; }
    public String getLanguage() { return language; }
    public Integer getDurationMin() { return durationMin; }
    public String getPosterTheme() { return posterTheme; }
    public City getCity() { return city; }
}
