package com.tutoring.scheduling.repository;

import com.tutoring.scheduling.model.Appointment;
import com.tutoring.scheduling.model.AvailabilitySlotView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class AppointmentRepository {

    private final JdbcTemplate jdbcTemplate;

    public AppointmentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Returns a joined view (slot + tutor name + subject) for the appointments page
    // so the template doesn't need a second query for the tutor name.
    public List<AvailabilitySlotView> findAvailableSlotsWithTutor() {
        String sql = """
            SELECT s.id AS slot_id, s.tutor_id, u.name AS tutor_name,
                   t.subject, s.start_time, s.end_time, s.status
            FROM availability_slots s
            JOIN tutors t ON s.tutor_id = t.id
            JOIN users u ON t.user_id = u.id
            WHERE s.status = 'AVAILABLE'
            ORDER BY s.start_time, u.name
            """;
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            AvailabilitySlotView view = new AvailabilitySlotView();
            view.setSlotId(rs.getLong("slot_id"));
            view.setTutorId(rs.getLong("tutor_id"));
            view.setTutorName(rs.getString("tutor_name"));
            view.setSubject(rs.getString("subject"));
            view.setStartTime(rs.getString("start_time"));
            view.setEndTime(rs.getString("end_time"));
            view.setStatus(rs.getString("status"));
            return view;
        });
    }

    public Long insert(Appointment a) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO appointments (slot_id, student_id, tutor_id, notes, status, created_at) " +
                "VALUES (?, ?, ?, ?, 'CONFIRMED', datetime('now'))",
                Statement.RETURN_GENERATED_KEYS
            );
            ps.setLong(1, a.getSlotId());
            ps.setLong(2, a.getStudentId());
            ps.setLong(3, a.getTutorId());
            ps.setString(4, a.getNotes());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public Optional<Appointment> findById(Long id) {
        String sql = "SELECT * FROM appointments WHERE id = ?";
        List<Appointment> results = jdbcTemplate.query(sql, (rs, rowNum) -> {
            Appointment a = new Appointment();
            a.setId(rs.getLong("id"));
            a.setSlotId(rs.getLong("slot_id"));
            a.setStudentId(rs.getLong("student_id"));
            a.setTutorId(rs.getLong("tutor_id"));
            a.setNotes(rs.getString("notes"));
            a.setStatus(rs.getString("status"));
            a.setCreatedAt(rs.getString("created_at"));
            return a;
        }, id);
        return results.stream().findFirst();
    }

    public void cancel(Long id) {
        jdbcTemplate.update("UPDATE appointments SET status = 'CANCELLED' WHERE id = ?", id);
    }
}
