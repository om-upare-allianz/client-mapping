package com.insurance.clientpolicy.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.insurance.clientpolicy.model.Client;
import com.insurance.clientpolicy.model.PolicyType;
import com.insurance.clientpolicy.repository.LookupRepository;

@RestController
@RequestMapping("/api")
public class LookupController {

    private final LookupRepository lookups;

    public LookupController(LookupRepository lookups) {
        this.lookups = lookups;
    }

    @GetMapping("/clients")
    public List<Client> clients() {
        return lookups.findAllClients();
    }

    @GetMapping("/policy-types")
    public List<PolicyType> policyTypes() {
        return lookups.findAllPolicyTypes();
    }
}
