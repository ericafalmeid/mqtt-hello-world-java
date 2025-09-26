package com.adafruit.mqtt;

import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import javax.net.ssl.SSLSocketFactory;
import java.util.Scanner;

public class Publisher {

    private static final String BROKER_URL = "ssl://io.adafruit.com:8883";
    private static final String USERNAME   = "ericafalmeid";
    private static final String AIO_KEY    = System.getenv("AIO_KEY"); // defina via variável de ambiente
    private static final String TOPIC      = "ericafalmeid/feeds/hello-world";

    public static void main(String[] args) {
        if (AIO_KEY == null || AIO_KEY.isBlank()) {
            throw new IllegalStateException(
                    "AIO_KEY não definida. Configure a variável de ambiente AIO_KEY antes de executar.");
        }

        String clientId = "JavaPublisher-" + System.currentTimeMillis();

        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Digite a mensagem que deseja publicar: ");
            String inputMessage = scanner.nextLine();

            MqttClient client = new MqttClient(BROKER_URL, clientId, new MemoryPersistence());

            MqttConnectOptions opts = new MqttConnectOptions();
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

            System.out.println("Conectando ao broker MQTT: " + BROKER_URL);
            client.connect(opts);
            System.out.println("Conectado");

            MqttMessage message = new MqttMessage(inputMessage.getBytes());
            message.setQos(0);

            client.publish(TOPIC, message);
            System.out.println("Mensagem publicada no tópico: " + TOPIC);

            client.disconnect();
            System.out.println("Desconectado");
        } catch (MqttSecurityException se) {
            System.err.println("Falha de autenticação/TLS: " + se.getMessage());
            if (se.getCause() != null) System.err.println("Causa: " + se.getCause());
        } catch (MqttException e) {
            System.err.println("Erro MQTT (" + e.getReasonCode() + "): " + e.getMessage());
            if (e.getCause() != null) System.err.println("Causa: " + e.getCause());
            e.printStackTrace();
        }
    }
}
