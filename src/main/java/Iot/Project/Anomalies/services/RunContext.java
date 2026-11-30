package Iot.Project.Anomalies.services;

import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Component;

//this is a BEAN (managed by spring)
//-> automatically appends metadata to incoming MQTT readings
//: receivedAt, rawPayload and the LABEL (Normal vs Attack )
//Btw Component = at startup created ONLY ONCE

@Component
@Getter @Setter
public class RunContext {
    private volatile String runId ="normal-01"; //at bean startup -> starts before anything is called as normal 1
    private volatile boolean attack = false;
    private volatile String attackType = null;

    //MQTT -> Paho Thread
    //App -> a lot of Threads
    //API request -> Tomcat thread
    //but for caching reasons -> each thread keeps a COPY of a variable (CPU registers)
    //so without volatile it would DESYNC the MQTT thread to see an old value of attack (false whilst it's true)

    //VOLATILE = always read and write this straight from MAIN MEMORY !!!

    //Shared + Mutable + Multiple Threads = NEED VOLATILE
    //if stateless tho no need
}
