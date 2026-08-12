package com.los.mvp.pan;

public record ValidateCfrRequest(
        String applicationUuid, String applicationSource,
        String panNumber, String requestFor, String selectedModule
) {}
