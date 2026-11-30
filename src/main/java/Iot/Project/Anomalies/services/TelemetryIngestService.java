package Iot.Project.Anomalies.services;


import Iot.Project.Anomalies.model.*;
import Iot.Project.Anomalies.repository.Node1Repo;
import Iot.Project.Anomalies.repository.Node2Repo;
import Iot.Project.Anomalies.repository.Node3Repo;
import Iot.Project.Anomalies.repository.Node4Repo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.lang.runtime.ObjectMethods;
import java.time.Instant;

//MQTT payloads -> Label (the BEAN) -> SAVE TO JPA
@Slf4j
@Service
@RequiredArgsConstructor
public class TelemetryIngestService {
    //repos
    private final Node1Repo node1Repo;
    private final Node2Repo node2Repo;
    private final Node3Repo node3Repo;
    private final Node4Repo node4Repo;

    //mapping JSON
    private final ObjectMapper mapper;

    //BEAN
    private final RunContext context; //-> runId,attack, attackType
    //in the CONTROLLER we fix it !!!!


    private void label(BaseTelemetryClass e,String raw){
        //the fields.. live in the base class..
        //BTW one base class PER ROW .. so as mqtt messages come
        e.setReceivedAt(Instant.now());
        e.setRunId(context.getRunId());
        e.setAttack(context.isAttack());
        e.setAttackType(context.getAttackType());
        e.setRawPayLoad(raw);

        //same fields are bean BUT adds id, receviedAt,sequence, upTime, rawpayload
        //PYTHON READS THESE
        //alsooo jackson -> treeToValue creates it.. per message
    }

    //-1 to null values
    private Double nullIfNegative(Double value){
        return (value!=null && value <0)? null: value;
    }

    public void SavePayload(String payload){
        try{
            JsonNode root = mapper.readTree(payload);

            //which wokwi node is this ?
            int node = root.get("node").asInt();

            //REPOS
            switch(node) {
                case 1 ->{
                    Node1Entity n = mapper.treeToValue(root, Node1Entity.class);
                    label(n,payload);
                    node1Repo.save(n);
                }
                //NODE 2 has the -1 -> to null,
                case 2 -> {
                    Node2Entity n = mapper.treeToValue(root, Node2Entity.class);
                    n.setDist1(nullIfNegative(n.getDist1()));
                    n.setDist2(nullIfNegative(n.getDist2()));
                    label(n, payload);
                    node2Repo.save(n);
                }
                case 3 -> {
                    Node3Entity n = mapper.treeToValue(root, Node3Entity.class);
                    label(n, payload);
                    node3Repo.save(n);
                }
                //has -1
                case 4 -> {
                    Node4Entity n = mapper.treeToValue(root, Node4Entity.class);
                    n.setDist1Cm(nullIfNegative(n.getDist1Cm()));
                    n.setDist2Cm(nullIfNegative(n.getDist2Cm()));
                    n.setDist3Cm(nullIfNegative(n.getDist3Cm()));
                    label(n, payload);
                    node4Repo.save(n);
                }

                default -> log.warn("UNKNOWN NODE WAS RECEIVED: {}",payload);

            }

        }catch(Exception e){
            log.error("Error while saving payload:{}",payload,e);
        }
    }

}
