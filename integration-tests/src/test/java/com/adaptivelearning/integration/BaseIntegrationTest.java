package com.adaptivelearning.integration;

import com.adaptivelearning.integration.config.IntegrationTestConfiguration;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.containers.KafkaContainer;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;

/**
 * Base class for integration tests with TestContainers setup
 */
@SpringBootTest(classes = IntegrationTestApplication.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("integration-test")
@ContextConfiguration(classes = IntegrationTestConfiguration.class)
@Testcontainers
public abstract class BaseIntegrationTest {

    protected static PostgreSQLContainer<?> postgres;
    protected static MongoDBContainer mongodb;
    protected static KafkaContainer kafka;
    protected static GenericContainer<?> redis;
    protected static GenericContainer<?> influxdb;

    @BeforeAll
    static void setupContainers() {
        // PostgreSQL
        postgres = new PostgreSQLContainer<>("postgres:15-alpine")
                .withDatabaseName("adaptive_learning_test")
                .withUsername("test")
                .withPassword("test")
                .withStartupTimeout(Duration.ofMinutes(2));
        postgres.start();

        // MongoDB
        mongodb = new MongoDBContainer("mongo:7.0")
                .withStartupTimeout(Duration.ofMinutes(2));
        mongodb.start();

        // Kafka
        kafka = new KafkaContainer(DockerImageName.parse("confluentinc/cp-kafka:7.4.0"))
                .withStartupTimeout(Duration.ofMinutes(2));
        kafka.start();

        // Redis
        redis = new GenericContainer<>("redis:7-alpine")
                .withExposedPorts(6379)
                .withStartupTimeout(Duration.ofMinutes(1));
        redis.start();

        // InfluxDB
        influxdb = new GenericContainer<>("influxdb:2.7-alpine")
                .withExposedPorts(8086)
                .withEnv("DOCKER_INFLUXDB_INIT_MODE", "setup")
                .withEnv("DOCKER_INFLUXDB_INIT_USERNAME", "test")
                .withEnv("DOCKER_INFLUXDB_INIT_PASSWORD", "test")
                .withEnv("DOCKER_INFLUXDB_INIT_ORG", "adaptive-learning-test")
                .withEnv("DOCKER_INFLUXDB_INIT_BUCKET", "behavioral-metrics-test")
                .withEnv("DOCKER_INFLUXDB_INIT_ADMIN_TOKEN", "test-token")
                .withStartupTimeout(Duration.ofMinutes(2));
        influxdb.start();

        // Set system properties for services to use
        System.setProperty("spring.datasource.url", postgres.getJdbcUrl());
        System.setProperty("spring.datasource.username", postgres.getUsername());
        System.setProperty("spring.datasource.password", postgres.getPassword());
        
        System.setProperty("spring.data.mongodb.uri", mongodb.getReplicaSetUrl());
        
        System.setProperty("spring.kafka.bootstrap-servers", kafka.getBootstrapServers());
        
        System.setProperty("spring.redis.host", redis.getHost());
        System.setProperty("spring.redis.port", redis.getMappedPort(6379).toString());
        
        System.setProperty("influxdb.url", "http://" + influxdb.getHost() + ":" + influxdb.getMappedPort(8086));
        System.setProperty("influxdb.token", "test-token");
        System.setProperty("influxdb.org", "adaptive-learning-test");
        System.setProperty("influxdb.bucket", "behavioral-metrics-test");
    }

    @BeforeEach
    void setUp() {
        // Common setup for each test
    }

    protected String getPostgresUrl() {
        return postgres.getJdbcUrl();
    }

    protected String getMongoUrl() {
        return mongodb.getReplicaSetUrl();
    }

    protected String getKafkaBootstrapServers() {
        return kafka.getBootstrapServers();
    }

    protected String getRedisUrl() {
        return redis.getHost() + ":" + redis.getMappedPort(6379);
    }

    protected String getInfluxDbUrl() {
        return "http://" + influxdb.getHost() + ":" + influxdb.getMappedPort(8086);
    }
}