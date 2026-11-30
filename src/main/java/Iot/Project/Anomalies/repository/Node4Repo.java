package Iot.Project.Anomalies.repository;

import Iot.Project.Anomalies.model.Node1Entity;
import Iot.Project.Anomalies.model.Node4Entity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface Node4Repo extends JpaRepository<Node4Entity,Long> {
    //find node1 Row -> by run Id -> received at Desc or Asc better
    List<Node4Entity> findByRunIdOrderByReceivedAtAsc(String runId);
    //most recent 100
    List<Node4Entity> findTop100ByOrderByReceivedAtDesc();

}
