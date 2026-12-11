package com.trustlens.marketplace;

import com.trustlens.marketplace.application.dto.CreateSellerCommand;
import com.trustlens.marketplace.application.dto.CreateListingCommand;
import com.trustlens.marketplace.application.dto.CreateReviewCommand;
import com.trustlens.marketplace.application.service.SellerService;
import com.trustlens.marketplace.application.service.ListingService;
import com.trustlens.marketplace.application.service.ReviewService;
import com.trustlens.marketplace.domain.exception.DuplicateResourceException;
import com.trustlens.marketplace.infrastructure.adapter.out.messaging.KafkaOutboxRelay;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "trustlens.outbox.scheduling-enabled=false"
})
@Import(TestcontainersConfiguration.class)
class MarketplaceIntegrationTest {

    @Autowired
    private SellerService sellerService;

    @Autowired
    private ListingService listingService;

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private KafkaOutboxRelay outboxRelay;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @DynamicPropertySource
    static void configureProperties(
        DynamicPropertyRegistry registry
    ) {
        registry.add(
            "trustlens.security.jwt.public-key-path",
            () -> TestJwtKeys.PUBLIC_KEY_PATH.toString()
        );
    }

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("""
            TRUNCATE TABLE
                outbox_events, reviews, listings, sellers
            """);
    }

    @Test
    void shouldPersistSellerAndOutboxEvent() {

        var seller = sellerService.create(
            new CreateSellerCommand(
                "seller-integration-001",
                "Integration Seller"
            )
        );

        assertNotNull(seller.id());

        assertEquals(1, count("sellers"));
        assertEquals(1, count("outbox_events"));

        String eventType = jdbcTemplate.queryForObject(
            "SELECT event_type FROM outbox_events",
            String.class
        );

        assertEquals("SellerCreated", eventType);
    }

    @Test
    void shouldPublishPendingEventToKafka() {

        sellerService.create(
            new CreateSellerCommand(
                "seller-integration-002",
                "Kafka Seller"
            )
        );

        outboxRelay.publishPendingEvents();

        Long published = jdbcTemplate.queryForObject(
            """
            SELECT COUNT(*)
            FROM outbox_events
            WHERE published_at IS NOT NULL
            """,
            Long.class
        );

        assertEquals(1L, published);
    }

    @Test
    void shouldRollbackSellerAndOutboxTogether() {

        transactionTemplate.executeWithoutResult(status -> {

            sellerService.create(
                new CreateSellerCommand(
                    "seller-rollback-001",
                    "Rollback Seller"
                )
            );

            status.setRollbackOnly();
        });

        assertEquals(0, count("sellers"));
        assertEquals(0, count("outbox_events"));
    }

    @Test
    void shouldNotCreateEventForDuplicateSeller() {

        var command = new CreateSellerCommand(
            "seller-duplicate-001",
            "Duplicate Seller"
        );

        sellerService.create(command);

        assertThrows(
            DuplicateResourceException.class,
            () -> sellerService.create(command)
        );

        assertEquals(1, count("sellers"));
        assertEquals(1, count("outbox_events"));
    }

    @Test
    void shouldPersistListingAndReviewEvents() {

        var seller = sellerService.create(
            new CreateSellerCommand(
                "seller-flow-001",
                "Flow Seller"
            )
        );

        var listing = listingService.create(
            new CreateListingCommand(
                "listing-flow-001",
                seller.id(),
                "Smartphone",
                "Test description",
                "Electronics",
                "Apple",
                new BigDecimal("150.00"),
                "USD",
                (short) 1,
                true
            )
        );

        reviewService.create(
            new CreateReviewCommand(
                "review-flow-001",
                seller.id(),
                listing.id(),
                "reviewer-flow-001",
                (short) 5,
                "Excellent product"
            )
        );

        assertEquals(1, count("sellers"));
        assertEquals(1, count("listings"));
        assertEquals(1, count("reviews"));
        assertEquals(3, count("outbox_events"));

        outboxRelay.publishPendingEvents();

        Long published = jdbcTemplate.queryForObject(
            """
            SELECT COUNT(*)
            FROM outbox_events
            WHERE published_at IS NOT NULL
            """,
            Long.class
        );

        assertEquals(3L, published);
    }

    private long count(String table) {
        return jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM " + table,
            Long.class
        );
    }
}
