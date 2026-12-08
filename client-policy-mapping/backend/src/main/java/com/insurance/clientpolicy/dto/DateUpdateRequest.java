package com.insurance.clientpolicy.dto;

/** Body for updating a mapping: only the dates can change. */
public record DateUpdateRequest(String startDate, String endDate) {
}
