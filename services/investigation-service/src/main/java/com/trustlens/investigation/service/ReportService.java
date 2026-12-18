package com.trustlens.investigation.service;

import com.trustlens.investigation.dto.LambdaReportResponse;
import com.trustlens.investigation.exception.ReportGenerationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.lambda.model.InvocationType;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;
import software.amazon.awssdk.services.lambda.model.InvokeResponse;
import tools.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Base64;
import java.util.Map;

@Service
public class ReportService {

    private final LambdaClient lambdaClient;
    private final ObjectMapper objectMapper;
    private final String functionName;
    private static final Logger log =
        LoggerFactory.getLogger(ReportService.class);

    public ReportService(
        LambdaClient lambdaClient,
        ObjectMapper objectMapper,
        @Value("${trustlens.aws.lambda.function-name}")
        String functionName
    ) {
        this.lambdaClient = lambdaClient;
        this.objectMapper = objectMapper;
        this.functionName = functionName;
    }

    public byte[] generateReport(Object investigation) {

        try {
            String payload = objectMapper.writeValueAsString(
                Map.of("investigation", investigation)
            );

            InvokeRequest request = InvokeRequest.builder()
                .functionName(functionName)
                .invocationType(InvocationType.REQUEST_RESPONSE)
                .payload(SdkBytes.fromUtf8String(payload))
                .build();

            InvokeResponse response = lambdaClient.invoke(request);

            if (response.statusCode() != 200
                || response.functionError() != null) {
                throw new ReportGenerationException(
                    "Lambda report generation failed"
                );
            }

            LambdaReportResponse report = objectMapper.readValue(
                response.payload().asUtf8String(),
                LambdaReportResponse.class
            );

            if (!"application/pdf".equals(report.contentType())
                || !"base64".equals(report.encoding())
                || report.content() == null) {
                throw new ReportGenerationException(
                    "Invalid report response"
                );
            }

            byte[] pdf = Base64.getDecoder()
                .decode(report.content());

            if (pdf.length < 5
                || pdf[0] != '%'
                || pdf[1] != 'P'
                || pdf[2] != 'D'
                || pdf[3] != 'F'
                || pdf[4] != '-') {
                throw new ReportGenerationException(
                    "Invalid PDF document"
                );
            }

            return pdf;

        } catch (ReportGenerationException e) {
            log.error("Report generation failed", e);
            throw e;

        } catch (SdkException e) {
            log.error("AWS Lambda invocation failed", e);

            throw new ReportGenerationException(
                "AWS Lambda invocation failed", e
            );

        } catch (Exception e) {
            log.error("Failed to process Lambda response", e);

            throw new ReportGenerationException(
                "Failed to process investigation report", e
            );
        }
    }
}
