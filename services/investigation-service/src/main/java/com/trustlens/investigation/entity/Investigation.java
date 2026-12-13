package com.trustlens.investigation.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "investigations")
public class Investigation {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private UUID assessmentId;

    @Column(nullable = false)
    private UUID analysisRequestId;

    @Column(nullable = false)
    private UUID entityId;

    @Column(nullable = false)
    private UUID sellerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EntityType entityType;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal riskScore;

    @Column(nullable = false, length = 20)
    private String riskLevel;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String details;

    @Column(nullable = false, length = 100)
    private String scoringMethod;

    @Column(nullable = false, length = 100)
    private String modelVersion;

    @Column(nullable = false, length = 150)
    private String datasetVersion;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> statisticalMetrics;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private InvestigationStatus status;

    private UUID assignedAnalystId;

    @Column(columnDefinition = "TEXT")
    private String decisionReason;

    @Column(nullable = false)
    private UUID correlationId;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    private Instant resolvedAt;

    @Version
    private Long version;

    protected Investigation() {
    }

    public Investigation(
        UUID assessmentId,
        UUID analysisRequestId,
        UUID entityId,
        UUID sellerId,
        EntityType entityType,
        BigDecimal riskScore,
        String details,
        String scoringMethod,
        String modelVersion,
        String datasetVersion,
        Map<String, Object> statisticalMetrics,
        UUID correlationId
    ) {
        this.id = UUID.randomUUID();
        this.assessmentId = assessmentId;
        this.analysisRequestId = analysisRequestId;
        this.entityId = entityId;
        this.sellerId = sellerId;
        this.entityType = entityType;
        this.riskScore = riskScore;
        this.riskLevel = "HIGH";
        this.details = details;
        this.scoringMethod = scoringMethod;
        this.modelVersion = modelVersion;
        this.datasetVersion = datasetVersion;
        this.statisticalMetrics = new java.util.LinkedHashMap<>(statisticalMetrics);        this.correlationId = correlationId;
        this.status = InvestigationStatus.OPEN;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void assign(UUID analystId) {
        this.assignedAnalystId = analystId;
        this.status = InvestigationStatus.IN_PROGRESS;
        this.updatedAt = Instant.now();
    }

    public void resolve(
        InvestigationStatus decision,
        String reason
    ) {
        this.status = decision;
        this.decisionReason = reason;
        this.resolvedAt = Instant.now();
        this.updatedAt = this.resolvedAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getAssessmentId() {
        return assessmentId;
    }

    public void setAssessmentId(UUID assessmentId) {
        this.assessmentId = assessmentId;
    }

    public UUID getAnalysisRequestId() {
        return analysisRequestId;
    }

    public void setAnalysisRequestId(UUID analysisRequestId) {
        this.analysisRequestId = analysisRequestId;
    }

    public UUID getEntityId() {
        return entityId;
    }

    public void setEntityId(UUID entityId) {
        this.entityId = entityId;
    }

    public UUID getSellerId() {
        return sellerId;
    }

    public void setSellerId(UUID sellerId) {
        this.sellerId = sellerId;
    }

    public EntityType getEntityType() {
        return entityType;
    }

    public void setEntityType(EntityType entityType) {
        this.entityType = entityType;
    }

    public BigDecimal getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(BigDecimal riskScore) {
        this.riskScore = riskScore;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getScoringMethod() {
        return scoringMethod;
    }

    public void setScoringMethod(String scoringMethod) {
        this.scoringMethod = scoringMethod;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public void setModelVersion(String modelVersion) {
        this.modelVersion = modelVersion;
    }

    public String getDatasetVersion() {
        return datasetVersion;
    }

    public void setDatasetVersion(String datasetVersion) {
        this.datasetVersion = datasetVersion;
    }

    public Map<String, Object> getStatisticalMetrics() {
        return statisticalMetrics;
    }

    public void setStatisticalMetrics(Map<String, Object> statisticalMetrics) {
        this.statisticalMetrics = statisticalMetrics;
    }

    public InvestigationStatus getStatus() {
        return status;
    }

    public void setStatus(InvestigationStatus status) {
        this.status = status;
    }

    public UUID getAssignedAnalystId() {
        return assignedAnalystId;
    }

    public void setAssignedAnalystId(UUID assignedAnalystId) {
        this.assignedAnalystId = assignedAnalystId;
    }

    public String getDecisionReason() {
        return decisionReason;
    }

    public void setDecisionReason(String decisionReason) {
        this.decisionReason = decisionReason;
    }

    public UUID getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(UUID correlationId) {
        this.correlationId = correlationId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(Instant resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}
