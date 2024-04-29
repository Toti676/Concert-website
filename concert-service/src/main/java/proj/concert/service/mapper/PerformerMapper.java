package proj.concert.service.mapper;

import proj.concert.common.dto.PerformerDTO;
import proj.concert.service.domain.Performer;

public class PerformerMapper {

    public static PerformerDTO toDTO(Performer performer) {
        if (performer == null) {
            return null;
        }
        PerformerDTO dto = new PerformerDTO();
        dto.setId(performer.getId());
        dto.setName(performer.getName());
        dto.setImageName(performer.getImageName());
        dto.setBlurb(performer.getBlurb());
        dto.setGenre(performer.getGenre());
        return dto;
    }

    public static Performer toDomainModel(PerformerDTO dto) {
        if (dto == null) {
            return null;
        }
        Performer performer = new Performer();
        performer.setId(dto.getId());
        performer.setName(dto.getName());
        performer.setImageName(dto.getImageName());
        performer.setBlurb(dto.getBlurb());
        performer.setGenre(dto.getGenre());
        return performer;
    }
}
