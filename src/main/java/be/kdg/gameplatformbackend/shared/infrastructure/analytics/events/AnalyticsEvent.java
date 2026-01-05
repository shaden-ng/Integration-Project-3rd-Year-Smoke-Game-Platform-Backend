package be.kdg.gameplatformbackend.shared.infrastructure.analytics.events;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Base interface for all analytics events.
 * 
 * All analytics events should implement this interface to ensure
 * consistent structure for processing by Logstash and Elasticsearch.
 */
public interface AnalyticsEvent {
    UUID eventId();
    String eventType();
    LocalDateTime timestamp();
    String source();
}