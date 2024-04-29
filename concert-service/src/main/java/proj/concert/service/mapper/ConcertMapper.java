package proj.concert.service.mapper;

import proj.concert.common.dto.ConcertDTO;
import proj.concert.service.domain.Concert;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
public class ConcertMapper {

    public static ConcertDTO toDTO(Concert concert) {
        ConcertDTO dto = new ConcertDTO();
        dto.setId(concert.getId());
        dto.setTitle(concert.getTitle());
        dto.setImageName(concert.getImageName());
        dto.setBlurb(concert.getBlurb());
        dto.setDates(new ArrayList<>(concert.getDates()));
        dto.setPerformers(concert.getPerformers().stream()
                .map(PerformerMapper::toDTO)
                .collect(Collectors.toList()));
        return dto;
    }

    public static Concert toDomainModel(ConcertDTO dto) {
        Concert concert = new Concert();
        concert.setId(dto.getId());
        concert.setTitle(dto.getTitle());
        concert.setImageName(dto.getImageName());
        concert.setBlurb(dto.getBlurb());
        concert.setDates(new HashSet<>(dto.getDates()));
        concert.setPerformers(dto.getPerformers().stream()
                .map(PerformerMapper::toDomainModel)
                .collect(Collectors.toList()));
        return concert;
    }
}
