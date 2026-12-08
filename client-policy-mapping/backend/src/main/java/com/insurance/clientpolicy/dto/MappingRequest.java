package com.insurance.clientpolicy.dto;

/** Body for creating a mapping. Everything is validated in the service so messages stay readable. */
public record MappingRequest(Integer clientId, Integer policyTypeId, String startDate, String endDate) {
}
