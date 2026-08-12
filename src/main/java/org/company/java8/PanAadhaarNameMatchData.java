package com.los.mvp.pan;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PanAadhaarNameMatchData(
        String applicationUuid, String applicantUuid, String applicantName,
        String identityType, String identityName, String matchedIdentityType,
        Boolean isValid, Boolean isMatched, String matchPercentage, String matchFound
) {}
