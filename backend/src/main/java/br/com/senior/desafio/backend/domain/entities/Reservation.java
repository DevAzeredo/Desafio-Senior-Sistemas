    package br.com.senior.desafio.backend.domain.entities;
    import lombok.Getter;
    import lombok.Setter;

    import java.math.BigDecimal;
    import java.time.LocalDateTime;
    import java.time.ZoneId;
    import java.time.ZonedDateTime;
    import java.util.List;

    @Getter
    @Setter
    public class Reservation {
        private Long id;
        private LocalDateTime plannedCheckinDate;
        private LocalDateTime plannedCheckoutDate;
        private ZonedDateTime actualCheckinDate;
        private ZonedDateTime actualCheckoutDate;
        private ReservationStatus status;
        private boolean withVehicle;
        private BigDecimal plannedTotalAmount;
        private BigDecimal actualTotalAmount;
        private List<Guest> guests;

        public void performCheckin(ZonedDateTime universalTime, ZoneId hotelZone) {
            if (this.status != ReservationStatus.PENDING) {
                throw new IllegalStateException("Check-in is only allowed for PENDING reservations.");
            }

            LocalDateTime hotelLocalTime = universalTime.withZoneSameInstant(hotelZone).toLocalDateTime();

            if (!hotelLocalTime.toLocalDate().isEqual(this.plannedCheckinDate.toLocalDate())) {
                throw new IllegalStateException("Check-in is only allowed on the planned date.");
            }

            if (hotelLocalTime.getHour() < 14) {
                throw new IllegalStateException("Check-in is only allowed after 2 PM (14:00).");
            }

            this.status = ReservationStatus.ACTIVE;
            this.actualCheckinDate = universalTime;
        }

        public void performCheckout(BigDecimal finalAmount, ZonedDateTime checkoutTime) {
            if (this.status != ReservationStatus.ACTIVE) {
                throw new IllegalStateException("Checkout is only allowed for ACTIVE reservations.");
            }
            this.status = ReservationStatus.COMPLETED;
            this.actualCheckoutDate = checkoutTime;
            this.actualTotalAmount = finalAmount;
        }

        public void cancel() {
            if (this.status != ReservationStatus.PENDING) {
                throw new IllegalStateException("Cancellation is only allowed for PENDING reservations. Current status: " + this.status);
            }
            this.status = ReservationStatus.CANCELLED;
        }
    }