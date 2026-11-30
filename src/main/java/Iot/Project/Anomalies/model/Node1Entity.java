package Iot.Project.Anomalies.model;


import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name="node1_env",indexes = @Index(columnList = "receivedAt"))
@Setter @Getter
public class Node1Entity extends BaseTelemetryClass {
    private Double temp1;
    private Double humidity1;
    private Double temp2;
    private Double humidity2;
    private Double tempDelta;
}


