package com.los.mvp.pan;

public record ApplicantNameMatchRequest(
        String applicationUuid, String applicationSource,
        String applicantName, String panName, String identityType, String applicantUuid
) {}
