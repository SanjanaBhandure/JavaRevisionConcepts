package com.los.mvp.pan;

public record PanAadhaarNameMatchRequest(
        String applicationUuid, String applicationSource,
        String isValidationRequired, String applicantType, String applicantUuid,
        String panName, String aadhaarName
) {}
