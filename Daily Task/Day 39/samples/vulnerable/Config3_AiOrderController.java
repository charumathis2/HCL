/*
 * ============================================================================
 * VULNERABLE SAMPLE #3 — DO NOT DEPLOY OR PLACE ON ACTIVE CLASSPATH
 * Simulated AI-generated Order controller for Day 39 Flaw Hunt.
 * Remediated version: src/main/java/com/hcl/day39/controller/HardenedOrderController.java
 * ============================================================================
 */
package samples.vulnerable;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/orders")
public class Config3_AiOrderController {

    private static final Logger log = LoggerFactory.getLogger(Config3_AiOrderController.class);
    private final Map<Long, Map<String, Object>> orders = new HashMap<>();

    // FLAW F3-3: No role check — any regular user can list EVERY user's orders!
    @GetMapping
    public List<Map<String, Object>> listAllOrders() {
        return new ArrayList<>(orders.values());
    }

    // FLAW F3-1: Missing ownership check (IDOR) — user B can read user A's order by guessing {id}!
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrder(@PathVariable Long id) {
        Map<String, Object> order = orders.get(id);
        if (order == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(order);
    }

    // FLAW F3-4: Mass assignment — accepts arbitrary Map including caller-controlled "owner" and "status"!
    @PostMapping
    public ResponseEntity<?> createOrder(
            @RequestBody Map<String, Object> body,
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        // FLAW F3-5: Logs raw Authorization header and unvalidated request body!
        log.info("Creating order body={} auth={}", body, authHeader);
        try {
            long id = orders.size() + 1L;
            body.put("id", id);
            orders.put(id, body);
            return ResponseEntity.ok(body);
        } catch (Exception ex) {
            // FLAW F3-6: Leaks internal exception message and stack trace to the HTTP caller!
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", ex.toString(), "stack", Arrays.toString(ex.getStackTrace())));
        }
    }

    // FLAW F3-2: Missing ownership check (IDOR) — any user can delete another user's order!
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOrder(@PathVariable Long id) {
        orders.remove(id);
        return ResponseEntity.noContent().build();
    }
}
