package com.credit.recommendations.main.controller;

import com.credit.recommendations.main.model.dto.controller.AppInfo;
import com.credit.recommendations.main.service.RecommendationService;
import com.credit.recommendations.main.service.UserInformationService;
import org.springframework.boot.info.BuildProperties;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ManagementController {
    private final BuildProperties buildProperties;
    private final RecommendationService recommendationService;
    private final UserInformationService userInformationService;

    public ManagementController(BuildProperties buildProperties
            , RecommendationService recommendationService
            , UserInformationService userInformationService
    ) {
        this.buildProperties = buildProperties;
        this.recommendationService = recommendationService;
        this.userInformationService = userInformationService;
    }

    @PostMapping("/management/clear-caches")
    public ResponseEntity<Void> clearAllCaches() {
        recommendationService.clearAllCaches();
        userInformationService.clearAllCaches();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/management/info")
    public ResponseEntity<AppInfo> getAppInfo() {
        return ResponseEntity.ok(new AppInfo(buildProperties.getArtifact(), buildProperties.getVersion()));
    }
}
