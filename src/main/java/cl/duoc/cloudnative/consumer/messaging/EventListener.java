package cl.duoc.cloudnative.consumer.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class EventListener {

    private static final Logger log = LoggerFactory.getLogger(EventListener.class);
    private final EventStore store;

    public EventListener(EventStore store) {
        this.store = store;
    }

    @RabbitListener(queues = "${cloudnative.rabbit.queue}")
    public void onMessage(Map<String, Object> event) {
        log.info("✅ CONSUMER RECIBIÓ EVENTO desde RabbitMQ");
        log.info("📩 Evento recibido: {}", event);

        // ✅ Trigger de prueba para DLQ
        Object forceError = event.get("forceError");
        if (forceError instanceof Boolean b && b) {
            log.error("💥 forceError=true -> Lanzando excepción para probar DLQ");
            throw new IllegalStateException("DLQ test: mensaje rechazado intencionalmente");
        }

        store.add(event);
        log.info("🧠 Guardado en memoria. Total eventos: {}", store.list().size());
    }
}
