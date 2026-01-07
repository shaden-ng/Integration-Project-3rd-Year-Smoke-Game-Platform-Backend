package be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.analytics.config;

import be.kdg.gameplatformbackend.shared.infrastructure.RabbitMQ.config.RabbitMQTopology;
import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ topology configuration for Platform Analytics events.
 * 
 * All analytics events are published to a dedicated queue that Logstash consumes.
 * This keeps analytics traffic separate from operational event traffic.
 * 
 * Flow: Backend Services → RabbitMQ → Logstash → Elasticsearch → Kibana
 */
@Configuration
public class AnalyticsRabbitMQTopology {

    // Queue where all analytics events are collected
    public static final String ANALYTICS_QUEUE = "platform.analytics.events";
    
    // Routing keys for different event categories
    public static final String ANALYTICS_ROUTING_KEY_PREFIX = "analytics.";
    
    // User events
    public static final String USER_REGISTERED_ROUTING_KEY = "analytics.user.registered";
    public static final String USER_SESSION_STARTED_ROUTING_KEY = "analytics.user.session_started";
    public static final String USER_SESSION_ENDED_ROUTING_KEY = "analytics.user.session_ended";
    
    // Purchase events
    public static final String PURCHASE_COMPLETED_ROUTING_KEY = "analytics.purchase.completed";
    public static final String SHOP_VISITED_ROUTING_KEY = "analytics.shop.visited";
    
    // Lobby events
    public static final String LOBBY_CREATED_ROUTING_KEY = "analytics.lobby.created";
    public static final String LOBBY_PLAYER_JOINED_ROUTING_KEY = "analytics.lobby.player_joined";
    
    // Game events (for analytics - supplements existing game events)
    public static final String GAME_STARTED_ANALYTICS_ROUTING_KEY = "analytics.game.started";
    public static final String GAME_FINISHED_ANALYTICS_ROUTING_KEY = "analytics.game.finished";
    
    // Achievement events
    public static final String ACHIEVEMENT_UNLOCKED_ROUTING_KEY = "analytics.achievement.unlocked";
    
    // Friendship events
    public static final String FRIENDSHIP_REQUESTED_ROUTING_KEY = "analytics.friendship.requested";
    public static final String FRIENDSHIP_ACCEPTED_ROUTING_KEY = "analytics.friendship.accepted";

    /**
     * Durable queue for analytics events.
     * Logstash will consume from this queue.
     */
    @Bean
    Queue analyticsEventsQueue() {
        return QueueBuilder.durable(ANALYTICS_QUEUE)
                .withArgument("x-message-ttl", 604800000) // 7 days TTL
                .build();
    }

    /**
     * Bind analytics queue to main exchange with wildcard routing.
     * All messages with routing key starting with "analytics." will be routed here.
     */
    @Bean
    Binding bindAnalyticsEvents(Queue analyticsEventsQueue, TopicExchange gamePlatformExchange) {
        return BindingBuilder.bind(analyticsEventsQueue)
                .to(gamePlatformExchange)
                .with("analytics.#");
    }
}
