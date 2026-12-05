package com.showly.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "seat")
public class Seat {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "screen_id")
    private Screen screen;
    @Column(name = "row_label", nullable = false)
    private String rowLabel;
    @Column(name = "seat_no", nullable = false)
    private Integer seatNo;
    @Column(nullable = false)
    private String category;
    @Column(nullable = false)
    private Integer pricePaise;

    protected Seat() {}
    public Seat(Screen screen, String rowLabel, Integer seatNo, String category, Integer pricePaise) {
        this.screen = screen; this.rowLabel = rowLabel; this.seatNo = seatNo;
        this.category = category; this.pricePaise = pricePaise;
    }
    public Long getId() { return id; }
    public Screen getScreen() { return screen; }
    public String getRowLabel() { return rowLabel; }
    public Integer getSeatNo() { return seatNo; }
    public String getCategory() { return category; }
    public Integer getPricePaise() { return pricePaise; }
}
