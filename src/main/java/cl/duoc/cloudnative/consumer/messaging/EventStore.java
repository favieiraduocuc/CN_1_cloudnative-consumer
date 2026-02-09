package cl.duoc.cloudnative.consumer.messaging;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

@Component
public class EventStore {

    private final ConcurrentLinkedQueue<Map<String, Object>> events = new ConcurrentLinkedQueue<>();

    public void add(Map<String, Object> event) {
        event.putIfAbsent("receivedAt", Instant.now().toString());
        events.add(event);

        while (events.size() > 200) {
            events.poll();
        }
    }

    public List<Map<String, Object>> list() {
        return List.copyOf(events);
    }

    public void clear() {
        events.clear();
    }
}
