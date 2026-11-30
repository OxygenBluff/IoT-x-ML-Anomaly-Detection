package Iot.Project.Anomalies.config;

import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.messaging.MessageChannel;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectWriter;
import tools.jackson.databind.PropertyNamingStrategies;

@Configuration
public class MqttConfig {

    private static final String MQTT_BROKER =
            "tcp://broker.hivemq.com:1883"; //tcp is not encrypted tho !

    //Paho client object Bean
    //MqttClient iself is created by Spring integration
    //give the options

    @Bean
    public DefaultMqttPahoClientFactory mqttClientFactory() {

        DefaultMqttPahoClientFactory factory =
                new DefaultMqttPahoClientFactory();

        MqttConnectOptions options =
                new MqttConnectOptions();

        //BROKER ADDRESS
        options.setServerURIs(new String[]{
                MQTT_BROKER
        });

        //RECONNECT IF IT DROPS
        options.setAutomaticReconnect(true);

        //= NO backlog when connecting
        options.setCleanSession(true);

        factory.setConnectionOptions(options);

        return factory;
    }
    //Inbound adapter (also outbound) need this bean

    @Bean
    public MessageChannel mqttInputChannel() {
        return new DirectChannel();
    }
    //-> simplest cahnnel, no queue , but can lag with slower DB queries !!


    //SUBSRIBE to my nodes
    @Bean
    public MessageProducer mqttInbound(
            DefaultMqttPahoClientFactory mqttClientFactory) {

        MqttPahoMessageDrivenChannelAdapter adapter =
                new MqttPahoMessageDrivenChannelAdapter(
                        MQTT_BROKER,
                        "anomalies-backend",
                        mqttClientFactory,
                        "warehouse/NODE-01/telemetry",
                        "warehouse/NODE-02/telemetry",
                        "warehouse/NODE-03/telemetry",
                        "warehouse/NODE-04/telemetry"
                );

        adapter.setOutputChannel(mqttInputChannel());

        return adapter;
    }

}