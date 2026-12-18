package pulsewatch_mock_target.mock_target.service;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import pulsewatch_mock_target.mock_target.MockMode;

import java.util.Map;

@Service
public class MockHealthService {

    private volatile MockMode currentMode = MockMode.HEALTHY;

    public MockMode getMode() {
        return currentMode;
    }

    public void setMode(MockMode mode) {
        currentMode = mode;
    }

    public ResponseEntity<Map<String, String>> checkHealth() {

        try {
            return switch (currentMode) {

                case HEALTHY -> ResponseEntity.ok(
                        Map.of("status", "HEALTHY"));

                case SLOW -> {
                    Thread.sleep(3000);
                    yield ResponseEntity.ok(
                            Map.of("status", "SLOW"));
                }

                case FAILURE -> ResponseEntity
                        .status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of("status", "FAILURE"));

                case TIMEOUT -> {
                    Thread.sleep(10000);
                    yield ResponseEntity.ok(
                            Map.of("status", "TIMEOUT"));
                }
            };

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("status", "INTERRUPTED"));
        }
    }
}