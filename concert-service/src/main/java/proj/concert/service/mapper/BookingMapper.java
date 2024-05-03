package proj.concert.service.mapper;

import proj.concert.common.dto.BookingDTO;
import proj.concert.common.dto.SeatDTO;
import proj.concert.service.domain.Booking;
import java.util.stream.Collectors;

public class BookingMapper {

    public static BookingDTO toDTO(Booking booking) {
        BookingDTO dto = new BookingDTO();
        dto.setConcertId(booking.getConcert().getId());
        dto.setDate(booking.getDate());
        dto.setSeats(booking.getSeats().stream()
                .map(SeatMapper::toDTO)
                .collect(Collectors.toList()));
        return dto;
    }


    public static Booking toDomainModel(BookingDTO dto) {
        Booking booking = new Booking();

        booking.setDate(dto.getDate());
        booking.setSeats(dto.getSeats().stream()
                .map(SeatMapper::toDomainModel)
                .collect(Collectors.toList()));
        return booking;
    }
}
