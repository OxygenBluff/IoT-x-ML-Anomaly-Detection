package Iot.Project.Anomalies.model;


import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "node3_light", indexes = @Index(columnList = "receivedAt"))
@Getter @Setter
public class Node3Entity extends BaseTelemetryClass {
    private Integer ldr1;
    private Integer ldr2;
    private Integer ldr3;
    private Integer lightEvents;
    private Integer weakLightEvents;
    private Boolean flashAlert;
    private Boolean weakLightAlert;
}
