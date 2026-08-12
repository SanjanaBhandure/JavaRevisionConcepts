package com.los.mvp.pan;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/pan")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class PanProfileController {

    private final PanProfileService panProfileService;

    @PostMapping(value = "/fetchPanProfileDetails", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PanApiResponse<PanProfileData>> fetchPanProfileDetails(
            @RequestBody PanProfileRequest request) {
        log.info("[PAN-CTRL] fetchPanProfileDetails applicationUuid={}", request.applicationUuid());
        PanApiResponse<PanProfileData> r = panProfileService.fetchPanProfileDetails(request);
        return ResponseEntity.status(r.code() >= 400 ? r.code() : 200).body(r);
    }

    @PostMapping(value = "/validateCfrCheck", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PanApiResponse<CfrData>> validateCfrCheck(
            @RequestBody ValidateCfrRequest request) {
        log.info("[PAN-CTRL] validateCfrCheck applicationUuid={}", request.applicationUuid());
        PanApiResponse<CfrData> r = panProfileService.validateCfrCheck(request);
        return ResponseEntity.status(r.code() >= 400 ? r.code() : 200).body(r);
    }

    @PostMapping(value = "/checkNameMatch", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PanApiResponse<NameMatchResultData>> checkNameMatch(
            @RequestBody ApplicantNameMatchRequest request) {
        log.info("[PAN-CTRL] checkNameMatch applicationUuid={}", request.applicationUuid());
        PanApiResponse<NameMatchResultData> r = panProfileService.checkNameMatch(request);
        return ResponseEntity.status(r.code() >= 400 ? r.code() : 200).body(r);
    }

    @PostMapping(value = "/checkPanAndAadhaarName", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PanApiResponse<PanAadhaarNameMatchData>> checkPanAndAadhaarName(
            @RequestBody PanAadhaarNameMatchRequest request) {
        log.info("[PAN-CTRL] checkPanAndAadhaarName applicationUuid={}", request.applicationUuid());
        PanApiResponse<PanAadhaarNameMatchData> r = panProfileService.checkPanAndAadhaarName(request);
        return ResponseEntity.status(r.code() >= 400 ? r.code() : 200).body(r);
    }
}
