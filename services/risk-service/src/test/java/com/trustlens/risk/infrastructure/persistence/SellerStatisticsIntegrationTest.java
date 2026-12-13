package com.trustlens.risk.infrastructure.persistence;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SellerStatisticsIntegrationTest {

    private static final PostgreSQLContainer<?> postgres =
        new PostgreSQLContainer<>("postgres:16-alpine");

    @BeforeAll
    static void setUp() {
        postgres.start();

        Flyway.configure()
            .dataSource(
                postgres.getJdbcUrl(),
                postgres.getUsername(),
                postgres.getPassword()
            )
            .locations("classpath:db/migration")
            .load()
            .migrate();
    }

    @org.junit.jupiter.api.AfterAll
    static void tearDown() {
        postgres.stop();
    }

    @Test
    void shouldCalculateCorrectSellerStatistics()
        throws SQLException {

        UUID sellerId = UUID.randomUUID();

        try (Connection connection = connection()) {

            insertAssessment(connection, sellerId,
                "LISTING", "model-v1", 10, "LOW");

            insertAssessment(connection, sellerId,
                "LISTING", "model-v1", 30, "LOW");

            insertAssessment(connection, sellerId,
                "LISTING", "model-v1", 50, "MEDIUM");

            insertAssessment(connection, sellerId,
                "LISTING", "model-v1", 70, "HIGH");

            insertAssessment(connection, sellerId,
                "LISTING", "model-v1", 90, "HIGH");

            try (PreparedStatement statement =
                     connection.prepareStatement("""
                             SELECT *
                             FROM seller_statistics
                             WHERE seller_id = ?
                             """)) {

                statement.setObject(1, sellerId);

                try (ResultSet rs = statement.executeQuery()) {

                    assertTrue(rs.next());

                    assertEquals(5, rs.getLong("sample_size"));
                    assertEquals(50.0, rs.getDouble("mean_score"), 0.0001);
                    assertEquals(50.0, rs.getDouble("median_score"), 0.0001);

                    assertEquals(
                        31.6228,
                        rs.getDouble("standard_deviation"),
                        0.0001
                    );

                    assertEquals(1000.0, rs.getDouble("variance"), 0.0001);
                    assertEquals(10.0, rs.getDouble("min_score"), 0.0001);
                    assertEquals(90.0, rs.getDouble("max_score"), 0.0001);
                    assertEquals(86.0, rs.getDouble("percentile_95"), 0.0001);

                    assertEquals(2, rs.getLong("low_risk_count"));
                    assertEquals(1, rs.getLong("medium_risk_count"));
                    assertEquals(2, rs.getLong("high_risk_count"));

                    assertEquals(
                        0.4,
                        rs.getDouble("high_risk_proportion"),
                        0.0001
                    );

                    assertFalse(rs.next());
                }
            }
        }
    }

    @Test
    void shouldSeparateEntityTypesAndModelVersions()
        throws SQLException {

        UUID sellerId = UUID.randomUUID();

        try (Connection connection = connection()) {

            insertAssessment(connection, sellerId,
                "LISTING", "model-v1", 20, "LOW");

            insertAssessment(connection, sellerId,
                "LISTING", "model-v2", 80, "HIGH");

            insertAssessment(connection, sellerId,
                "REVIEW", "model-v1", 95, "HIGH");

            try (PreparedStatement statement =
                     connection.prepareStatement("""
                             SELECT COUNT(*)
                             FROM seller_statistics
                             WHERE seller_id = ?
                             """)) {

                statement.setObject(1, sellerId);

                try (ResultSet rs = statement.executeQuery()) {
                    assertTrue(rs.next());
                    assertEquals(3, rs.getLong(1));
                }
            }
        }
    }

    @Test
    void shouldReturnNullSampleVarianceForSingleObservation()
        throws SQLException {

        UUID sellerId = UUID.randomUUID();

        try (Connection connection = connection()) {

            insertAssessment(connection, sellerId,
                "LISTING", "model-v1", 50, "MEDIUM");

            try (PreparedStatement statement =
                     connection.prepareStatement("""
                             SELECT *
                             FROM seller_statistics
                             WHERE seller_id = ?
                             """)) {

                statement.setObject(1, sellerId);

                try (ResultSet rs = statement.executeQuery()) {

                    assertTrue(rs.next());

                    assertEquals(1, rs.getLong("sample_size"));

                    assertNull(rs.getObject("standard_deviation"));
                    assertNull(rs.getObject("variance"));
                }
            }
        }
    }

    private Connection connection() throws SQLException {
        return DriverManager.getConnection(
            postgres.getJdbcUrl(),
            postgres.getUsername(),
            postgres.getPassword()
        );
    }

    private void insertAssessment(
        Connection connection,
        UUID sellerId,
        String entityType,
        String modelVersion,
        double score,
        String riskLevel
    ) throws SQLException {

        UUID requestId = UUID.randomUUID();

        try (PreparedStatement statement =
                 connection.prepareStatement("""
                         INSERT INTO analysis_requests (
                             id,
                             entity_id,
                             seller_id,
                             entity_type,
                             status,
                             correlation_id,
                             completed_at
                         )
                         VALUES (?, ?, ?, ?, 'COMPLETED', ?, NOW())
                         """)) {

            statement.setObject(1, requestId);
            statement.setObject(2, UUID.randomUUID());
            statement.setObject(3, sellerId);
            statement.setString(4, entityType);
            statement.setObject(5, UUID.randomUUID());

            statement.executeUpdate();
        }

        try (PreparedStatement statement =
                 connection.prepareStatement("""
                         INSERT INTO risk_assessments (
                             id,
                             analysis_request_id,
                             risk_score,
                             risk_level,
                             details,
                             model_version,
                             scoring_method,
                             dataset_version,
                             statistical_metrics
                         )
                         VALUES (?, ?, ?, ?, ?, ?, ?, ?, '{}'::jsonb)
                         """)) {

            statement.setObject(1, UUID.randomUUID());
            statement.setObject(2, requestId);
            statement.setDouble(3, score);
            statement.setString(4, riskLevel);
            statement.setString(5, "Synthetic integration test");
            statement.setString(6, modelVersion);
            statement.setString(7, "TEST_SCORING_METHOD");
            statement.setString(8, "synthetic-test-dataset");

            statement.executeUpdate();
        }
    }
}
