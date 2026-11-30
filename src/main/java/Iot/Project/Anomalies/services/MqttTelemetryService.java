package Iot.Project.Anomalies.services;

import Iot.Project.Anomalies.repository.Node1Repo;
import Iot.Project.Anomalies.repository.Node2Repo;
import Iot.Project.Anomalies.repository.Node3Repo;
import Iot.Project.Anomalies.repository.Node4Repo;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;
import Iot.Project.Anomalies.services.RawTelemetryLogService;
@Service
@Slf4j
@RequiredArgsConstructor
public class MqttTelemetryService {

    private final RawTelemetryLogService rawTelemetryLogService;

    private final TelemetryIngestService ingestService;




    //ServiceActivator = spring integration one ( Messaging framework !!)
    //-> Message = Envelope (JSON payload + headers)
    //->Channel = mqttInputChannel where messages are put
    //->Endpoint = something that PRODUCES OR CONSUMES messages (mqttInput, but i want consume)


    //@ServiceActivtor = declare a consumer endpoint !!
    //= CONNECTING a method to a channel phew
    @ServiceActivator(inputChannel = "mqttInputChannel")
    public void handleMessage(Message<String> message) {
        //hmm spring integration puts the message..
        //HIVEmq -> raw bytes -> PAHO gets it -> ADAPTER builds the message
        //then InputChannel -> then handdleMessage here wow

        String payload = message.getPayload();

        //topic INSIDE headers get -> get
        String topic = message.getHeaders()
                .get("mqtt_receivedTopic", String.class);

        String nodeId = topic != null
                ? topic.split("/")[1]
                : "UNKNOWN";

        rawTelemetryLogService.logRawPayload(
                nodeId,
                topic,
                payload
        );
        ingestService.SavePayload(payload);
    }
}