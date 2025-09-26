package com.adafruit.mqtt;

import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import javax.net.ssl.SSLSocketFactory;

public class Subscriber implements MqttCallbackExtended {

    private static final String BROKER_URL = "ssl://io.adafruit.com:8883";
    private static final String USERNAME   = "ericafalmeid";
    private static final String AIO_KEY    = System.getenv("AIO_KEY"); // defina via variável de ambiente
    private static final String TOPIC      = "ericafalmeid/feeds/hello-world";
    private static final int    QOS        = 0;

    private MqttClient client;
    private MqttConnectOptions opts;

    public Subscriber() {
        try {
            if (AIO_KEY == null || AIO_KEY.isBlank()) {
                throw new IllegalStateException(
                        "AIO_KEY não definida. Configure a variável de ambiente AIO_KEY antes de executar.");
            }

            String clientId = "JavaSubscriber-" + System.currentTimeMillis(); // único por execução
            client = new MqttClient(BROKER_URL, clientId, new MemoryPersistence());
            client.setCallback(this);

            opts = new MqttConnectOptions();
            opts.setCleanSession(true);
            opts.setUserName(USERNAME);
            opts.setPassword(AIO_KEY.toCharArray());
            opts.setMqttVersion(MqttConnectOptions.MQTT_VERSION_3_1_1);
            opts.setAutomaticReconnect(true);
            opts.setConnectionTimeout(30);
            opts.setKeepAliveInterval(25);

            if (BROKER_URL.startsWith("ssl://")) {
                opts.setSocketFactory((SSLSocketFactory) SSLSocketFactory.getDefault());
            }
        } catch (MqttException e) {
            System.err.println("Erro ao inicializar: " + e.getMessage());
            System.exit(1);
        }
    }

    public void start() {
        try {
            System.out.println("Conectando ao broker MQTT: " + BROKER_URL);
            client.connect(opts);
        } catch (MqttException e) {
            System.err.println("Erro ao conectar (" + e.getReasonCode() + "): " + e.getMessage());
            try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
            start();
        }
    }

    // Reassina SEMPRE que conecta/reconecta
    @Override
    public void connectComplete(boolean reconnect, String serverURI) {
        System.out.println((reconnect ? "Reconectado" : "Conectado") + " a: " + serverURI);
        try {
            System.out.println("Assinando tópico: " + TOPIC);
            client.subscribe(TOPIC, QOS);
        } catch (MqttException e) {
            System.err.println("Falha ao assinar (" + e.getReasonCode() + "): " + e.getMessage());
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        System.out.println("Conexão perdida: " + (cause != null ? cause.getMessage() : "desconhecida"));
        // automaticReconnect já está ON; não precisa reconectar manualmente
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) {
        System.out.println("-------------------------------------------------");
        System.out.println("Tópico: " + topic);
        System.out.println("Mensagem: " + new String(message.getPayload()));
        System.out.println("QoS: " + message.getQos());
        System.out.println("-------------------------------------------------");
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) { /* não usado */ }

    public static void main(String[] args) {
        new Subscriber().start();
    }
}
