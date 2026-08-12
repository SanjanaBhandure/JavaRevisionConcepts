package com.los.mvp.pan;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record NameMatchResultData(
        String applicationUuid, String applicantFullName, String matchedIdentityType,
        boolean isMatched, String matchPercentage, String applicantType, String applicantUuid
) {}
