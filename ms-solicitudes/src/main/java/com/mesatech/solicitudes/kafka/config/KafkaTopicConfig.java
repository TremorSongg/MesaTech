package com.mesatech.solicitudes.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaTopicConfig {

    @Value("${app.kafka.topics.solicitudes-creadas}")
    private String topicSolicitudesCreadas;

    @Value("${app.kafka.topics.solicitudes-estado}")
    private String topicSolicitudesEstado;

    @Value("${app.kafka.topics.solicitudes-prioridad}")
    private String topicSolicitudesPrioridad;

    @Bean
    public NewTopic topicSolicitudesCreadas() {
        return TopicBuilder.name(topicSolicitudesCreadas)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic topicSolicitudesEstado() {
        return TopicBuilder.name(topicSolicitudesEstado)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic topicSolicitudesPrioridad() {
        return TopicBuilder.name(topicSolicitudesPrioridad)
                .partitions(3)
                .replicas(1)
                .build();
    }

    // 2 reintentos con 1 segundo de espera; errores de deserializacion no se reintentan
    @Bean
    public DefaultErrorHandler errorHandler() {
        return new DefaultErrorHandler(new FixedBackOff(1000L, 2L));
    }
}
