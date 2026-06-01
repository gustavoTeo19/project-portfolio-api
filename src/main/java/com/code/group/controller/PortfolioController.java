package com.code.group.controller;

import com.code.group.dto.response.PortfolioReportResponse;
import com.code.group.service.PortfolioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portfolio")
@RequiredArgsConstructor
@Tag(name = "Portfólio", description = "Relatório de portfólio de projetos")
@SecurityRequirement(name = "basicAuth")
public class PortfolioController {

    private final PortfolioService portfolioService;

    @GetMapping("/report")
    @Operation(summary = "Gerar relatório resumido do portfólio")
    public ResponseEntity<PortfolioReportResponse> generateReport() {
        return ResponseEntity.ok(portfolioService.generateReport());
    }
}