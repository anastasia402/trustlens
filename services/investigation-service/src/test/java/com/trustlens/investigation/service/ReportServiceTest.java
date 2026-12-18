package com.trustlens.investigation.service;

import com.trustlens.investigation.exception.ReportGenerationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;
import software.amazon.awssdk.services.lambda.model.InvokeResponse;
import software.amazon.awssdk.services.lambda.model.LambdaException;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private LambdaClient lambdaClient;

    private ReportService reportService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final Map<String, Object> investigation = Map.of(
        "id", "test-investigation",
        "riskScore", 100.0,
        "status", "DISMISSED"
    );

    @BeforeEach
    void setUp() {
        reportService = new ReportService(
            lambdaClient,
            objectMapper,
            "trustlens-report-generator"
        );
    }

    private InvokeResponse createResponse(
        String contentType,
        String encoding,
        String content
    ) {
        String payload = objectMapper.writeValueAsString(Map.of(
            "fileName", "investigation-test.pdf",
            "contentType", contentType,
            "encoding", encoding,
            "content", content
        ));

        return InvokeResponse.builder()
            .statusCode(200)
            .payload(SdkBytes.fromUtf8String(payload))
            .build();
    }

    @Test
    void shouldGeneratePdfSuccessfully() {
        byte[] expected = "%PDF-1.4 test"
            .getBytes(StandardCharsets.UTF_8);

        String encoded = Base64.getEncoder()
            .encodeToString(expected);

        when(lambdaClient.invoke(any(InvokeRequest.class)))
            .thenReturn(createResponse(
                "application/pdf", "base64", encoded
            ));

        byte[] result = reportService.generateReport(investigation);

        assertArrayEquals(expected, result);

        verify(lambdaClient).invoke(any(InvokeRequest.class));
    }

    @Test
    void shouldRejectLambdaFunctionError() {
        when(lambdaClient.invoke(any(InvokeRequest.class)))
            .thenReturn(InvokeResponse.builder()
                .statusCode(200)
                .functionError("Unhandled")
                .build());

        assertThrows(ReportGenerationException.class,
            () -> reportService.generateReport(investigation));
    }

    @Test
    void shouldRejectInvalidStatusCode() {
        when(lambdaClient.invoke(any(InvokeRequest.class)))
            .thenReturn(InvokeResponse.builder()
                .statusCode(500)
                .build());

        assertThrows(ReportGenerationException.class,
            () -> reportService.generateReport(investigation));
    }

    @Test
    void shouldRejectInvalidContentType() {
        when(lambdaClient.invoke(any(InvokeRequest.class)))
            .thenReturn(createResponse(
                "text/plain", "base64", "dGVzdA=="
            ));

        assertThrows(ReportGenerationException.class,
            () -> reportService.generateReport(investigation));
    }

    @Test
    void shouldRejectInvalidEncoding() {
        when(lambdaClient.invoke(any(InvokeRequest.class)))
            .thenReturn(createResponse(
                "application/pdf", "utf8", "test"
            ));

        assertThrows(ReportGenerationException.class,
            () -> reportService.generateReport(investigation));
    }

    @Test
    void shouldRejectInvalidBase64() {
        when(lambdaClient.invoke(any(InvokeRequest.class)))
            .thenReturn(createResponse(
                "application/pdf", "base64", "!!!"
            ));

        assertThrows(ReportGenerationException.class,
            () -> reportService.generateReport(investigation));
    }

    @Test
    void shouldRejectInvalidPdf() {
        String encoded = Base64.getEncoder()
            .encodeToString(
                "Not a PDF".getBytes(StandardCharsets.UTF_8)
            );

        when(lambdaClient.invoke(any(InvokeRequest.class)))
            .thenReturn(createResponse(
                "application/pdf", "base64", encoded
            ));

        assertThrows(ReportGenerationException.class,
            () -> reportService.generateReport(investigation));
    }

    @Test
    void shouldHandleAwsException() {
        when(lambdaClient.invoke(any(InvokeRequest.class)))
            .thenThrow(LambdaException.builder()
                .message("Access denied")
                .statusCode(403)
                .build());

        assertThrows(ReportGenerationException.class,
            () -> reportService.generateReport(investigation));
    }
}
