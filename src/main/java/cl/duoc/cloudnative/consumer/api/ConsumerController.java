package cl.duoc.cloudnative.consumer.api;

import cl.duoc.cloudnative.consumer.messaging.EventStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/consumer")
public class ConsumerController {

    private final EventStore store;

    public ConsumerController(EventStore store) {
        this.store = store;
    }

    @GetMapping("/events")
    public ResponseEntity<List<Map<String, Object>>> events() {
        return ResponseEntity.ok(store.list());
    }

    @DeleteMapping("/events")
    public ResponseEntity<Void> clear() {
        store.clear();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/healthz")
    public ResponseEntity<Map<String, String>> healthz() {
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
