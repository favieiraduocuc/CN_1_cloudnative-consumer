package cl.duoc.cloudnative.consumer.web;

import cl.duoc.cloudnative.consumer.messaging.EventStore;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/events")
public class EventsController {

    private final EventStore store;

    public EventsController(EventStore store) {
        this.store = store;
    }

    @GetMapping
    public List<Map<String, Object>> all() {
        return store.list();   // ✅ era all(), pero tu store tiene list()
    }

    @DeleteMapping
    public void clear() {
        store.clear();         // ✅ ahora existe
    }
}
