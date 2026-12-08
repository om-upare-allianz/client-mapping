package com.insurance.clientpolicy.service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.insurance.clientpolicy.dto.DateUpdateRequest;
import com.insurance.clientpolicy.dto.MappingRequest;
import com.insurance.clientpolicy.exception.ApiException;
import com.insurance.clientpolicy.model.Client;
import com.insurance.clientpolicy.model.ClientPolicy;
import com.insurance.clientpolicy.model.PolicyType;
import com.insurance.clientpolicy.repository.LookupRepository;
import com.insurance.clientpolicy.repository.MappingRepository;

@Service
public class MappingService {

    private static final Pattern DATE_SHAPE = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");

    private final MappingRepository mappings;
    private final LookupRepository lookups;

    public MappingService(MappingRepository mappings, LookupRepository lookups) {
        this.mappings = mappings;
        this.lookups = lookups;
    }

    // ---------- Read ----------

    public List<ClientPolicy> list(Integer clientId) {
        if (clientId == null) {
            return mappings.findAll();
        }
        // A client with no policies is fine (empty list); a client that does not exist is not.
        if (lookups.findClient(clientId).isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Client " + clientId + " does not exist.");
        }
        return mappings.findByClient(clientId);
    }

    public ClientPolicy get(int mappingId) {
        return mappings.findById(mappingId).orElseThrow(() -> notFound(mappingId));
    }

    // ---------- Create ----------

    public ClientPolicy create(MappingRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();

        Client client = null;
        if (request.clientId() == null) {
            errors.put("clientId", "ClientID is required.");
        } else {
            client = lookups.findClient(request.clientId()).orElse(null);
            if (client == null) {
                errors.put("clientId", "Client " + request.clientId() + " does not exist.");
            }
        }

        PolicyType policyType = null;
        if (request.policyTypeId() == null) {
            errors.put("policyTypeId", "PolicyTypeID is required.");
        } else {
            policyType = lookups.findPolicyType(request.policyTypeId()).orElse(null);
            if (policyType == null) {
                errors.put("policyTypeId", "Policy type " + request.policyTypeId() + " does not exist.");
            }
        }

        LocalDate start = parseDate("startDate", "StartDate", request.startDate(), errors);
        LocalDate end = parseDate("endDate", "EndDate", request.endDate(), errors);
        checkOrder(start, end, errors);
        failIfAny(errors);

        checkOverlap(client, policyType, start, end, null);

        int newId = mappings.insert(client.clientId(), policyType.policyTypeId(), start.toString(), end.toString());
        return get(newId);
    }

    // ---------- Update ----------

    public ClientPolicy updateDates(int mappingId, DateUpdateRequest request) {
        ClientPolicy existing = get(mappingId);

        Map<String, String> errors = new LinkedHashMap<>();
        LocalDate start = parseDate("startDate", "StartDate", request.startDate(), errors);
        LocalDate end = parseDate("endDate", "EndDate", request.endDate(), errors);
        checkOrder(start, end, errors);
        failIfAny(errors);

        Client client = lookups.findClient(existing.clientId()).orElseThrow();
        PolicyType policyType = lookups.findPolicyType(existing.policyTypeId()).orElseThrow();
        checkOverlap(client, policyType, start, end, mappingId);

        mappings.updateDates(mappingId, start.toString(), end.toString());
        return get(mappingId);
    }

    // ---------- Delete ----------

    public void delete(int mappingId) {
        int removed = mappings.delete(mappingId);
        if (removed == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND,
                    "Mapping #" + mappingId + " was not found. It may already have been removed.");
        }
    }

    // ---------- Validation helpers ----------

    private LocalDate parseDate(String field, String label, String raw, Map<String, String> errors) {
        if (raw == null || raw.isBlank()) {
            errors.put(field, label + " is required.");
            return null;
        }
        String value = raw.trim();
        if (!DATE_SHAPE.matcher(value).matches()) {
            errors.put(field, label + " must use the format YYYY-MM-DD.");
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ex) {
            errors.put(field, label + " is not a real calendar date.");
            return null;
        }
    }

    private void checkOrder(LocalDate start, LocalDate end, Map<String, String> errors) {
        if (start != null && end != null && !end.isAfter(start)) {
            errors.put("endDate", "EndDate must be after StartDate.");
        }
    }

    private void failIfAny(Map<String, String> errors) {
        if (!errors.isEmpty()) {
            String firstMessage = errors.values().iterator().next();
            throw new ApiException(HttpStatus.BAD_REQUEST, firstMessage, errors);
        }
    }

    /**
     * Blocks the same client holding the same policy type over overlapping dates.
     * A renewal that starts the day the old period ends is allowed.
     */
    private void checkOverlap(Client client, PolicyType type, LocalDate start, LocalDate end, Integer ignoreMappingId) {
        for (ClientPolicy other : mappings.findSameClientAndType(client.clientId(), type.policyTypeId())) {
            if (ignoreMappingId != null && other.mappingId() == ignoreMappingId) {
                continue;
            }
            LocalDate otherStart = LocalDate.parse(other.startDate());
            LocalDate otherEnd = LocalDate.parse(other.endDate());
            boolean overlaps = start.isBefore(otherEnd) && otherStart.isBefore(end);
            if (overlaps) {
                throw new ApiException(HttpStatus.CONFLICT,
                        client.fullName() + " already holds " + type.name() + " from " + other.startDate()
                                + " to " + other.endDate() + " (mapping #" + other.mappingId()
                                + "), which overlaps these dates.");
            }
        }
    }

    private ApiException notFound(int mappingId) {
        return new ApiException(HttpStatus.NOT_FOUND, "Mapping #" + mappingId + " was not found.");
    }
}
