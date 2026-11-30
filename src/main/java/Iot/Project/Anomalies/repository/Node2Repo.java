package Iot.Project.Anomalies.repository;

import Iot.Project.Anomalies.model.Node1Entity;
import Iot.Project.Anomalies.model.Node2Entity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface Node2Repo extends JpaRepository<Node2Entity,Long> {
    //find node1 Row -> by run Id -> received at Desc or Asc better
    List<Node2Entity> findByRunIdOrderByReceivedAtAsc(String runId);
    //most recent 100
    List<Node2Entity> findTop100ByOrderByReceivedAtDesc();
}


