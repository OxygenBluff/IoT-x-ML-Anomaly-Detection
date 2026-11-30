package Iot.Project.Anomalies.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "node2_gate", indexes = @Index(columnList = "receivedAt"))
@Getter
@Setter
public class Node2Entity extends BaseTelemetryClass {
    private Double dist1;
    private Boolean gate1Open;
    private Double dist2;
    private Boolean gate2Open;
}
