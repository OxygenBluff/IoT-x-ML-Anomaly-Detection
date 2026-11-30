package Iot.Project.Anomalies.model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

//this class has NO TABLE -> just shared stuff that gets copied to every actual JPA table

//it also has.. LABELS ?
//-> the labels of when the new row ARRIVES.. frozen copy
//the BEAN has the static stuff only
@MappedSuperclass
@Getter @Setter
public class BaseTelemetryClass {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //Server Clock, for uptime, apparently a client Clock can be manipulated !
    @Column(nullable = false)
    private Instant receivedAt;

    private Long sequence;
    private Long uptimeMs;

    //attack type -> false in training, just in case
    @Column(length=64)
    private String runId;

    @Column(nullable=false)
    private boolean attack = false;

    @Column(length=32)
    private String attackType;

    @Column(columnDefinition = "TEXT")
    private String rawPayLoad; //JUST IN CASE

}
