package com.insurance.clientpolicy.model;

/** One client-policy assignment, joined with the client and policy type names for display. */
public record ClientPolicy(
        int mappingId,
        int clientId,
        String clientName,
        int policyTypeId,
        String policyTypeName,
        String startDate,
        String endDate) {
}
