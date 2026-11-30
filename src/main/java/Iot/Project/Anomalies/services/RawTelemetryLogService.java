package Iot.Project.Anomalies.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class RawTelemetryLogService {
    //just to terminal, raw paylaods
    //Log -> SLF4J logger

    private static final Logger log = LoggerFactory.getLogger(RawTelemetryLogService.class);
    //why passs the Service class tho ?
    //->makes the logger show WHICH CLASS WROTE it

    public void logRawPayload(String nodeId, String topic, String payload) {
        log.info("Received | nodeId={} | topic={} | payload={}", nodeId, topic, payload);
    }
    //{} = the placeholders, get filled , ORDER MATTERS
}
