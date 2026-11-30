package Iot.Project.Anomalies.repository;

import Iot.Project.Anomalies.model.Node1Entity;
import Iot.Project.Anomalies.model.Node3Entity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface Node3Repo extends JpaRepository<Node3Entity,Long> {
    //find node1 Row -> by run Id -> received at Desc or Asc better
    List<Node3Entity> findByRunIdOrderByReceivedAtAsc(String runId);
    //most recent 100
    List<Node3Entity> findTop100ByOrderByReceivedAtDesc();

}
