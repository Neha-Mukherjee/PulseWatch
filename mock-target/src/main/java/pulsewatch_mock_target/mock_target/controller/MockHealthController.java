package pulsewatch_mock_target.mock_target.controller;



import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pulsewatch_mock_target.mock_target.MockMode;
import pulsewatch_mock_target.mock_target.service.MockHealthService;

import java.util.Map;

@RestController
public class MockHealthController {

    private final MockHealthService service;

    public MockHealthController(MockHealthService service) {
        this.service = service;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> checkHealth() {
        return service.checkHealth();
    }

    @GetMapping("/mode")
    public Map<String, String> getMode() {
        return Map.of("mode", service.getMode().name());
    }

    @PutMapping("/mode/{mode}")
    public Map<String, String> setMode(@PathVariable MockMode mode) {
        service.setMode(mode);

        return Map.of(
                "message", "Mode updated successfully",
                "mode", mode.name()
        );
    }
}