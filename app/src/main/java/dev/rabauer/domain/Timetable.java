package dev.rabauer.domain;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "timetable")
public class Timetable {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "timetable_seq")
    @SequenceGenerator(name = "timetable_seq", sequenceName = "timetable_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "train_id")
    private Train train;

    @OneToMany(mappedBy = "timetable", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("stopOrder ASC")
    private List<Stop> stops = new ArrayList<>();

    public Long getId() { return id; }
    public Train getTrain() { return train; }
    public void setTrain(Train train) { this.train = train; }
    public List<Stop> getStops() { return stops; }
}
