
CREATE TABLE guests (
                        id BIGSERIAL PRIMARY KEY,
                        name VARCHAR(255) NOT NULL,
                        document VARCHAR(255) NOT NULL UNIQUE,
                        phone VARCHAR(255) NOT NULL
);

CREATE TABLE reservations (
                              id BIGSERIAL PRIMARY KEY,
                              planned_checkin_date TIMESTAMP NOT NULL,
                              planned_checkout_date TIMESTAMP NOT NULL,
                              actual_checkin_date TIMESTAMP,
                              actual_checkout_date TIMESTAMP,
                              status VARCHAR(50) NOT NULL,
                              with_vehicle BOOLEAN NOT NULL,
                              planned_total_amount DECIMAL(10, 2),
                              actual_total_amount DECIMAL(10, 2)
);

CREATE TABLE reservation_guest (
                                   reservation_id BIGINT NOT NULL,
                                   guest_id BIGINT NOT NULL,
                                   PRIMARY KEY (reservation_id, guest_id),

                                   CONSTRAINT fk_reservation
                                       FOREIGN KEY (reservation_id)
                                           REFERENCES reservations (id)
                                           ON DELETE CASCADE,

                                   CONSTRAINT fk_guest
                                       FOREIGN KEY (guest_id)
                                           REFERENCES guests (id)
                                           ON DELETE CASCADE
);