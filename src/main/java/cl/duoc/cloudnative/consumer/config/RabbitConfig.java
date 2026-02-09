package cl.duoc.cloudnative.consumer.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    @Value("${cloudnative.rabbit.exchange}")
    private String exchange;

    @Value("${cloudnative.rabbit.queue}")
    private String queue;

    @Value("${cloudnative.rabbit.routing-key}")
    private String routingKey;

    // ✅ DLQ settings
    @Value("${cloudnative.rabbit.dlx}")
    private String dlx;

    @Value("${cloudnative.rabbit.dlq}")
    private String dlq;

    @Value("${cloudnative.rabbit.dlq-routing-key}")
    private String dlqRoutingKey;

    // ✅ Exchange principal
    @Bean
    public TopicExchange cloudnativeExchange() {
        return new TopicExchange(exchange, true, false);
    }

    // ✅ Dead Letter Exchange
    @Bean
    public TopicExchange deadLetterExchange() {
        return new TopicExchange(dlx, true, false);
    }

    // ✅ Cola principal con argumentos DLQ
    @Bean
    public Queue cloudnativeQueue() {
        return QueueBuilder.durable(queue)
                .withArgument("x-dead-letter-exchange", dlx)
                .withArgument("x-dead-letter-routing-key", dlqRoutingKey)
                .build();
    }

    // ✅ DLQ
    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(dlq).build();
    }

    // ✅ Binding principal
    @Bean
    public Binding cloudnativeBinding(TopicExchange cloudnativeExchange, Queue cloudnativeQueue) {
        return BindingBuilder.bind(cloudnativeQueue).to(cloudnativeExchange).with(routingKey);
    }

    // ✅ Binding DLQ (DLX → DLQ)
    @Bean
    public Binding deadLetterBinding(TopicExchange deadLetterExchange, Queue deadLetterQueue) {
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with(dlqRoutingKey);
    }

    // ✅ Converter JSON
    @Bean
    public MessageConverter jacksonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // ✅ Listener Factory: requeue=false para que se vaya a DLQ al fallar
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            MessageConverter jacksonMessageConverter
    ) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jacksonMessageConverter);

        // CLAVE: si el listener lanza excepción → se rechaza y cae en DLQ
        factory.setDefaultRequeueRejected(false);

        return factory;
    }
}
