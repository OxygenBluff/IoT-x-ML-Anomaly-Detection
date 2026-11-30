package Iot.Project.Anomalies.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "node4_package", indexes = @Index(columnList = "receivedAt"))
@Getter
@Setter
public class Node4Entity extends BaseTelemetryClass {
    //PROBLEM! Distance is -1 when HC reading is NULL  TODO map to null here
    private Double dist1Cm;
    private Double dist2Cm;
    private Double dist3Cm;
    private Boolean packageDetected;
    private Boolean hc1Passed;
    private Boolean hc2Passed;
    private Boolean hc3Passed;
}
