package proj.concert.service.domain;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import proj.concert.common.dto.SeatDTO;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "SEATS")
public class Seat{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY) // or another appropriate strategy
	@Column(name = "ID")
	private Long id;

	@Column(name = "SEAT_NUMBER")
	private String seatNumber;

	@ManyToOne
	@JoinColumn(name = "CONCERT_ID")
	private Concert concert;
	@Column(name = "IS_BOOKED")
	private boolean isBooked;
	private LocalDateTime date;
	private String label;
	private BigDecimal cost;


	public Seat(String label, boolean isBooked, LocalDateTime date, BigDecimal cost) {
		this.label = label;
		this.isBooked = isBooked;
		this.date = date;
		this.cost = cost;
	}	
	
	public Seat() {}

	// Getters
	public boolean isBooked() {
		return isBooked;
	}

	public LocalDateTime getDate() {
		return date;
	}

	public String getLabel() {
		return label;
	}

	public BigDecimal getCost() {
		return cost;
	}

	// Setters
	public void setIsBooked(boolean isBooked) {
		this.isBooked = isBooked;
	}

	public void setDate(LocalDateTime date) {
		this.date = date;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public void setCost(BigDecimal cost) {
		this.cost = cost;
	}

	// Override toString method to provide string representation of Seat
	@Override
	public String toString() {
		return label;
	}

	// Override equals method to compare Seat objects
	@Override
	public boolean equals(Object o) {
		if (this == o) return true;

		if (o == null || getClass() != o.getClass()) return false;

		Seat seat = (Seat) o;

		return new EqualsBuilder()
				.append(label, seat.label)
				.isEquals();
	}

	// Override hashCode method to generate hash codes for Seat objects
	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(label)
				.toHashCode();
	}
}
