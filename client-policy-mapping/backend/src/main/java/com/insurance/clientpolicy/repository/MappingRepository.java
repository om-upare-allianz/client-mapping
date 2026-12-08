package com.insurance.clientpolicy.repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import com.insurance.clientpolicy.model.ClientPolicy;

@Repository
public class MappingRepository {

    private static final String SELECT_JOINED = """
            SELECT m.mapping_id, m.client_id, c.full_name, m.policy_type_id, p.name,
                   m.start_date, m.end_date
            FROM client_policies m
            JOIN clients c ON c.client_id = m.client_id
            JOIN policy_types p ON p.policy_type_id = m.policy_type_id
            """;

    private static final RowMapper<ClientPolicy> MAPPER = (rs, rowNum) -> new ClientPolicy(
            rs.getInt("mapping_id"),
            rs.getInt("client_id"),
            rs.getString("full_name"),
            rs.getInt("policy_type_id"),
            rs.getString("name"),
            rs.getString("start_date"),
            rs.getString("end_date"));

    private final JdbcTemplate jdbc;

    public MappingRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<ClientPolicy> findAll() {
        return jdbc.query(SELECT_JOINED + " ORDER BY m.mapping_id", MAPPER);
    }

    public List<ClientPolicy> findByClient(int clientId) {
        return jdbc.query(SELECT_JOINED + " WHERE m.client_id = ? ORDER BY m.start_date, m.mapping_id",
                MAPPER, clientId);
    }

    public Optional<ClientPolicy> findById(int mappingId) {
        return jdbc.query(SELECT_JOINED + " WHERE m.mapping_id = ?", MAPPER, mappingId)
                .stream().findFirst();
    }

    /** Existing mappings for the same client and policy type, used to spot overlapping periods. */
    public List<ClientPolicy> findSameClientAndType(int clientId, int policyTypeId) {
        return jdbc.query(SELECT_JOINED + " WHERE m.client_id = ? AND m.policy_type_id = ?",
                MAPPER, clientId, policyTypeId);
    }

    /** Inserts a row and returns the auto-generated MappingID. */
    public int insert(int clientId, int policyTypeId, String startDate, String endDate) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO client_policies (client_id, policy_type_id, start_date, end_date) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, clientId);
            ps.setInt(2, policyTypeId);
            ps.setString(3, startDate);
            ps.setString(4, endDate);
            return ps;
        }, keys);

        Number key = keys.getKey();
        if (key == null) {
            throw new IllegalStateException("Database did not return a MappingID");
        }
        return key.intValue();
    }

    /** @return number of rows changed (0 when the MappingID does not exist) */
    public int updateDates(int mappingId, String startDate, String endDate) {
        return jdbc.update("UPDATE client_policies SET start_date = ?, end_date = ? WHERE mapping_id = ?",
                startDate, endDate, mappingId);
    }

    /** @return number of rows removed (0 when the MappingID does not exist) */
    public int delete(int mappingId) {
        return jdbc.update("DELETE FROM client_policies WHERE mapping_id = ?", mappingId);
    }
}
