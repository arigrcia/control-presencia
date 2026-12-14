INSERT INTO employees (id, name) VALUES
                                     ('E001', 'Office Test Employee'),
                                     ('E002', 'Restaurant Test Employee'),
                                     ('E003', 'Hospital Shift Test Employee'),
                                     ('E004', 'Hospital On-Call Test Employee');

INSERT INTO employee_schedules (employee, schedule, period_start, period_end) VALUES
                                                                                  ('E001', '{"type":"Continuous","slot":{"start":"08:00","end":"15:00"},"workingDays":["MONDAY","TUESDAY","WEDNESDAY","THURSDAY","FRIDAY"]}', '2026-12-01', '2027-06-30'),
                                                                                  ('E002', '{"type":"Split","firstSlot":{"start":"10:00","end":"14:00"},"secondSlot":{"start":"19:00","end":"23:00"},"workingDays":["TUESDAY","WEDNESDAY","THURSDAY","FRIDAY","SATURDAY","SUNDAY"]}', '2026-12-01', '2027-06-30'),
                                                                                  ('E003', '{"type":"RotatingShift","cycleStart":"2026-12-01","cycle":[{"start":"07:00","end":"15:00"},{"start":"15:00","end":"23:00"},{"start":"23:00","end":"07:00"},null,null]}', '2026-12-01', '2027-06-30'),
                                                                                  ('E004', '{"type":"OnCall","start":"20:00","length":"PT12H","dutyDates":["2026-12-11","2026-12-18","2026-12-24","2026-12-31"]}', '2026-12-01', '2027-06-30');

INSERT INTO clock_events (employee, building, source, time, type) VALUES
                                                                      ('E001', 'B01', 'qr-reader-01', '2026-12-07 08:12', 'In'),
                                                                      ('E001', 'B01', 'qr-reader-01', '2026-12-07 15:00', 'Out'),
                                                                      ('E002', 'B02', 'qr-reader-02', '2026-12-08 10:00', 'In'),
                                                                      ('E002', 'B02', 'qr-reader-02', '2026-12-08 14:00', 'Out');

INSERT INTO justifications (employee, date, reason) VALUES
    ('E001', '2026-12-09', 'Medical appointment');