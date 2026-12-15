package cl.jorgelazo.sistemapagos.shared.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String EXCHANGE_PAGOS = "pagos.exchange";
    public static final String QUEUE_NOTIFICACIONES = "pagos.notificaciones.queue";
    public static final String ROUTING_KEY_PAGO_APROBADO = "pago.aprobado";

    @Bean
    public TopicExchange pagosExchange() {
        return new TopicExchange(EXCHANGE_PAGOS);
    }

    @Bean
    public Queue notificacionesQueue() {
        return QueueBuilder.durable(QUEUE_NOTIFICACIONES).build();
    }

    @Bean
    public Binding bindingNotificaciones(Queue notificacionesQueue, TopicExchange pagosExchange) {
        return BindingBuilder.bind(notificacionesQueue)
                .to(pagosExchange)
                .with(ROUTING_KEY_PAGO_APROBADO);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
