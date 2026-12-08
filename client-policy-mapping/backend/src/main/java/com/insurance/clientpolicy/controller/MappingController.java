package com.insurance.clientpolicy.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.insurance.clientpolicy.dto.DateUpdateRequest;
import com.insurance.clientpolicy.dto.MappingRequest;
import com.insurance.clientpolicy.model.ClientPolicy;
import com.insurance.clientpolicy.service.MappingService;

@RestController
@RequestMapping("/api/mappings")
public class MappingController {

    private final MappingService service;

    public MappingController(MappingService service) {
        this.service = service;
    }

    /** All mappings, or only one client's when ?clientId= is given. */
    @GetMapping
    public List<ClientPolicy> list(@RequestParam(required = false) Integer clientId) {
        return service.list(clientId);
    }

    @GetMapping("/{mappingId}")
    public ClientPolicy get(@PathVariable int mappingId) {
        return service.get(mappingId);
    }

    @PostMapping
    public ResponseEntity<ClientPolicy> create(@RequestBody MappingRequest request) {
        ClientPolicy created = service.create(request);
        return ResponseEntity.created(URI.create("/api/mappings/" + created.mappingId())).body(created);
    }

    @PutMapping("/{mappingId}")
    public ClientPolicy updateDates(@PathVariable int mappingId, @RequestBody DateUpdateRequest request) {
        return service.updateDates(mappingId, request);
    }

    @DeleteMapping("/{mappingId}")
    public ResponseEntity<Void> delete(@PathVariable int mappingId) {
        service.delete(mappingId);
        return ResponseEntity.noContent().build();
    }
}
