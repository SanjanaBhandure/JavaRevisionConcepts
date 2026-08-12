package com.los.mvp.pan;

public record PanProfileRequest(
        String applicationUuid, String applicationSource,
        String panNumber, String aadhaarNumber, String usernameOrMobileNumber
) {}
