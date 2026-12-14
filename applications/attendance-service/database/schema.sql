CREATE TABLE IF NOT EXISTS employees (
                                         id   VARCHAR(20)  PRIMARY KEY,
    name VARCHAR(100) NOT NULL
    );

CREATE TABLE IF NOT EXISTS clock_events (
                                            id       BIGSERIAL   PRIMARY KEY,
                                            employee VARCHAR(20) NOT NULL REFERENCES employees (id),
    building VARCHAR(20) NOT NULL,
    source   VARCHAR(50) NOT NULL,
    time     TIMESTAMP   NOT NULL,
    type     VARCHAR(3)  NOT NULL CHECK (type IN ('In', 'Out'))
    );

CREATE INDEX IF NOT EXISTS clock_events_by_employee_and_time ON clock_events (employee, time);

CREATE TABLE IF NOT EXISTS employee_schedules (
                                                  id           BIGSERIAL   PRIMARY KEY,
                                                  employee     VARCHAR(20) NOT NULL REFERENCES employees (id),
    schedule     JSONB       NOT NULL,
    period_start DATE        NOT NULL,
    period_end   DATE        NOT NULL CHECK (period_end >= period_start)
    );

CREATE TABLE IF NOT EXISTS justifications (
                                              id       BIGSERIAL    PRIMARY KEY,
                                              employee VARCHAR(20)  NOT NULL REFERENCES employees (id),
    date     DATE         NOT NULL,
    reason   VARCHAR(200) NOT NULL
    );