package com.insurance.clientpolicy.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.insurance.clientpolicy.model.Client;
import com.insurance.clientpolicy.model.PolicyType;

/** Read-only access to the dummy clients and policy types we link against. */
@Repository
public class LookupRepository {

    private static final RowMapper<Client> CLIENT_MAPPER = (rs, rowNum) ->
            new Client(rs.getInt("client_id"), rs.getString("full_name"), rs.getString("email"));

    private static final RowMapper<PolicyType> POLICY_TYPE_MAPPER = (rs, rowNum) ->
            new PolicyType(rs.getInt("policy_type_id"), rs.getString("name"), rs.getString("category"));

    private final JdbcTemplate jdbc;

    public LookupRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Client> findAllClients() {
        return jdbc.query("SELECT client_id, full_name, email FROM clients ORDER BY client_id", CLIENT_MAPPER);
    }

    public Optional<Client> findClient(int clientId) {
        return jdbc.query("SELECT client_id, full_name, email FROM clients WHERE client_id = ?",
                CLIENT_MAPPER, clientId).stream().findFirst();
    }

    public List<PolicyType> findAllPolicyTypes() {
        return jdbc.query("SELECT policy_type_id, name, category FROM policy_types ORDER BY policy_type_id",
                POLICY_TYPE_MAPPER);
    }

    public Optional<PolicyType> findPolicyType(int policyTypeId) {
        return jdbc.query("SELECT policy_type_id, name, category FROM policy_types WHERE policy_type_id = ?",
                POLICY_TYPE_MAPPER, policyTypeId).stream().findFirst();
    }
}
