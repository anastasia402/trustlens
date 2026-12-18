package com.trustlens.investigation.dto;

public record LambdaReportResponse(
    String fileName,
    String contentType,
    String encoding,
    String content
) {
}
