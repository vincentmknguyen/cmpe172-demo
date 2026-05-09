package com.tutoring.scheduling.repository;

import com.tutoring.scheduling.model.AvailabilitySlot;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AvailabilitySlotRepository {

    private final JdbcTemplate jdbcTemplate;

    public AvailabilitySlotRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Conditional UPDATE — only flips status to BOOKED if it's still AVAILABLE.
    // Returns 1 if the slot was successfully claimed, 0 if it was already taken.
    public int markBooked(Long slotId) {
        return jdbcTemplate.update(
            "UPDATE availability_slots SET status = 'BOOKED' WHERE id = ? AND status = 'AVAILABLE'",
            slotId
        );
    }

    public void markAvailable(Long slotId) {
        jdbcTemplate.update(
            "UPDATE availability_slots SET status = 'AVAILABLE' WHERE id = ?",
            slotId
        );
    }

    public Optional<AvailabilitySlot> findById(Long id) {
        String sql = "SELECT * FROM availability_slots WHERE id = ?";
        List<AvailabilitySlot> results = jdbcTemplate.query(sql, (rs, rowNum) -> {
            AvailabilitySlot slot = new AvailabilitySlot();
            slot.setId(rs.getLong("id"));
            slot.setTutorId(rs.getLong("tutor_id"));
            slot.setStartTime(rs.getString("start_time"));
            slot.setEndTime(rs.getString("end_time"));
            slot.setStatus(rs.getString("status"));
            slot.setMinNoticeHrs(rs.getInt("min_notice_hrs"));
            return slot;
        }, id);
        return results.stream().findFirst();
    }
}
