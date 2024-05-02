//package proj.concert.service.services;
//
//import proj.concert.common.dto.ConcertDTO;
//import proj.concert.service.domain.Concert;
//import proj.concert.service.mapper.ConcertMapper;
//
//import javax.persistence.EntityManager;
//import javax.ws.rs.*;
//import javax.ws.rs.core.MediaType;
//import javax.ws.rs.core.Response;
//
//public class ConcertService {
//
////    @POST
////    @Path("/bookings")
////    @Produces(MediaType.APPLICATION_JSON)
////    public Response getConcert(@PathParam("id") Long id) {
////        EntityManager em = PersistenceManager.instance().createEntityManager();
////        try {
////            em.getTransaction().begin();
////            Concert concert = em.find(Concert.class, id);
////            if (concert == null) {
////                return Response.status(Response.Status.NOT_FOUND).build();
////            }
////            ConcertDTO concertDTO = ConcertMapper.toDTO(concert);
////            em.getTransaction().commit();
////            return Response.ok(concertDTO).build();
////        } finally {
////            em.close();
////        }
////    }
//
//}
