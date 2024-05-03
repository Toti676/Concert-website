package proj.concert.service.mapper;

import proj.concert.common.dto.SeatDTO;
import proj.concert.service.domain.Seat;

import java.math.BigDecimal;

/**
 * Mapper class to convert between Seat domain object and SeatDTO.
 */
public class SeatMapper {


    public static SeatDTO toDTO(Seat seat) {
        if (seat == null) {
            return null;
        }
        return new SeatDTO(seat.getLabel(), seat.getCost());
    }


    public static Seat toDomainModel(SeatDTO dto) {
        if (dto == null) {
            return null;
        }
        Seat seat = new Seat();
        seat.setLabel(dto.getLabel());
        seat.setCost(dto.getPrice());
        return seat;
    }
}
