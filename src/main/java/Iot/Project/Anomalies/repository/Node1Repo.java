package Iot.Project.Anomalies.repository;

import Iot.Project.Anomalies.model.Node1Entity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

public interface Node1Repo extends JpaRepository<Node1Entity,Long> {
    //find node1 Row -> by run Id -> received at Desc or Asc better
    List<Node1Entity> findByRunIdOrderByReceivedAtAsc(String runId);
    //most recent 100
    List<Node1Entity> findTop100ByOrderByReceivedAtDesc();

}
