package cl.back.filler.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("rabbit")
public class RabbitMQConfig {

    // Exchanges (Direct y Topic según rúbrica)
    public static final String EXCHANGE_NAME = "app.direct.exchange";
    public static final String TOPIC_EXCHANGE_NAME = "app.topic.exchange";
    public static final String DLQ_EXCHANGE = "app.dlq.exchange";

    // Cola 1: Ordenes / Reacciones
    public static final String QUEUE_NAME = "orders.queue";
    public static final String ROUTING_KEY = "orders.key";
    public static final String DLQ_QUEUE = "orders.dlq.queue";
    public static final String DLQ_ROUTING_KEY = "orders.dlq.key";

    // Cola 2: Notificaciones (Match / Likes)
    public static final String NOTIF_QUEUE = "notificaciones.queue";
    public static final String NOTIF_TOPIC_KEY = "filler.notificacion.#";
    public static final String NOTIF_DLQ_QUEUE = "notificaciones.dlq.queue";
    public static final String NOTIF_DLQ_KEY = "notificaciones.dlq.key";

    // Cola 3: Auditoría de eventos
    public static final String AUDIT_QUEUE = "auditoria.queue";
    public static final String AUDIT_TOPIC_KEY = "filler.auditoria.*";
    public static final String AUDIT_DLQ_QUEUE = "auditoria.dlq.queue";
    public static final String AUDIT_DLQ_KEY = "auditoria.dlq.key";

    // --- EXCHANGES ---
    @Bean
    public DirectExchange appExchange() {
        return new DirectExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    public TopicExchange topicExchange() {
        return new TopicExchange(TOPIC_EXCHANGE_NAME, true, false);
    }

    @Bean
    public DirectExchange dlqExchange() {
        return new DirectExchange(DLQ_EXCHANGE, true, false);
    }

    // --- DLQs (3 colas de dlq) ---
    @Bean
    public Queue dlqQueue() {
        return QueueBuilder.durable(DLQ_QUEUE).build();
    }

    @Bean
    public Queue notifDlqQueue() {
        return QueueBuilder.durable(NOTIF_DLQ_QUEUE).build();
    }

    @Bean
    public Queue auditDlqQueue() {
        return QueueBuilder.durable(AUDIT_DLQ_QUEUE).build();
    }

    @Bean
    public Binding dlqBinding() {
        return BindingBuilder.bind(dlqQueue()).to(dlqExchange()).with(DLQ_ROUTING_KEY);
    }

    @Bean
    public Binding notifDlqBinding() {
        return BindingBuilder.bind(notifDlqQueue()).to(dlqExchange()).with(NOTIF_DLQ_KEY);
    }

    @Bean
    public Binding auditDlqBinding() {
        return BindingBuilder.bind(auditDlqQueue()).to(dlqExchange()).with(AUDIT_DLQ_KEY);
    }

    // --- COLAS PRINCIPALES (3 colas funcionales con su respectiva DLQ) ---
    @Bean
    public Queue mainQueue() {
        return QueueBuilder.durable(QUEUE_NAME)
                .withArgument("x-dead-letter-exchange", DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public Queue notifQueue() {
        return QueueBuilder.durable(NOTIF_QUEUE)
                .withArgument("x-dead-letter-exchange", DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", NOTIF_DLQ_KEY)
                .build();
    }

    @Bean
    public Queue auditQueue() {
        return QueueBuilder.durable(AUDIT_QUEUE)
                .withArgument("x-dead-letter-exchange", DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", AUDIT_DLQ_KEY)
                .build();
    }

    // --- BINDINGS ---
    @Bean
    public Binding mainBinding() {
        return BindingBuilder.bind(mainQueue()).to(appExchange()).with(ROUTING_KEY);
    }

    @Bean
    public Binding notifBinding() {
        return BindingBuilder.bind(notifQueue()).to(topicExchange()).with(NOTIF_TOPIC_KEY);
    }

    @Bean
    public Binding auditBinding() {
        return BindingBuilder.bind(auditQueue()).to(topicExchange()).with(AUDIT_TOPIC_KEY);
    }
}