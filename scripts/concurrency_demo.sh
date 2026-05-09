#!/bin/bash
# Concurrency demo: two simultaneous booking attempts on the same slot.
# Run this while the app is running (mvn spring-boot:run).
# Expected: one succeeds (HTTP 200 with confirmation), one fails (HTTP 200 with error).

echo "=== Concurrency Demo: Double-Booking Prevention ==="
echo "Sending two simultaneous booking requests for slot 2..."
echo ""

# Background both requests
curl -s -o /tmp/booking_a.html -w "Request A: HTTP %{http_code}\n" \
  -X POST http://localhost:8080/appointments/book \
  -d "slotId=2&tutorName=Alice+Johnson&startTime=2026-05-10+10:00" &
PID_A=$!

curl -s -o /tmp/booking_b.html -w "Request B: HTTP %{http_code}\n" \
  -X POST http://localhost:8080/appointments/book \
  -d "slotId=2&tutorName=Alice+Johnson&startTime=2026-05-10+10:00" &
PID_B=$!

wait $PID_A
wait $PID_B

echo ""
echo "--- Request A result ---"
if grep -q "Booking Confirmed" /tmp/booking_a.html; then
  echo "SUCCESS: Booking confirmed"
  grep -oP 'Confirmation #.*?</span>' /tmp/booking_a.html
else
  echo "BLOCKED: Slot was already taken"
fi

echo ""
echo "--- Request B result ---"
if grep -q "Booking Confirmed" /tmp/booking_b.html; then
  echo "SUCCESS: Booking confirmed"
  grep -oP 'Confirmation #.*?</span>' /tmp/booking_b.html
else
  echo "BLOCKED: Slot was already taken"
fi

echo ""
echo "--- Database state ---"
sqlite3 tutorschedule.db "SELECT id, slot_id, status FROM appointments;"
sqlite3 tutorschedule.db "SELECT id, status FROM availability_slots WHERE id = 2;"
