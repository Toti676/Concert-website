package proj.concert.service.services;

import proj.concert.common.dto.ConcertDTO;
import proj.concert.common.dto.ConcertSummaryDTO;
import proj.concert.service.domain.Concert;

import proj.concert.service.mapper.ConcertMapper;


import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.stream.Collectors;

@Path("/concerts")
public class ConcertResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response retrieveAllConcerts() {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            TypedQuery<Concert> query = em.createQuery("SELECT c FROM Concert c", Concert.class);
            List<Concert> concerts = query.getResultList();

            List<ConcertDTO> concertDTOs = concerts.stream()
                    .map(ConcertMapper::toDTO)
                    .collect(Collectors.toList());

            return Response.ok(concertDTOs).build();
        } finally {
            em.close();
        }
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getConcert(@PathParam("id") Long id) {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            em.getTransaction().begin();
            Concert concert = em.find(Concert.class, id);
            if (concert == null) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            ConcertDTO concertDTO = ConcertMapper.toDTO(concert);
            em.getTransaction().commit();
            return Response.ok(concertDTO).build();
        } finally {
            em.close();
        }
    }


}
