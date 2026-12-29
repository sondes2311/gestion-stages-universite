package com.universite.stages.presentation.rest;

import com.universite.stages.business.service.DashboardService;
import com.universite.stages.presentation.dto.DashboardDTO;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardRestController {

    private final DashboardService dashboardService;

    // Recuperer les statistiques globales
    @GetMapping("/statistiques")
    public ResponseEntity<DashboardDTO> getStatistiques() {

        DashboardDTO statistiques =
                dashboardService.getStatistiques();

        return ResponseEntity.ok(statistiques);
    }
}