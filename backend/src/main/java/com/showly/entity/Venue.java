package com.showly.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "venue")
public class Venue {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "city_id")
    private City city;
    @Column(nullable = false)
    private String name;
    private String area;
    @Column(nullable = false)
    private String kind;

    protected Venue() {}
    public Venue(City city, String name, String area, String kind) {
        this.city = city; this.name = name; this.area = area; this.kind = kind;
    }
    public Long getId() { return id; }
    public City getCity() { return city; }
    public String getName() { return name; }
    public String getArea() { return area; }
    public String getKind() { return kind; }
}
