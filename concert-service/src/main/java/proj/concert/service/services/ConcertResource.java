package proj.concert.service.services;

import proj.concert.common.dto.*;
import proj.concert.service.domain.Concert;

import proj.concert.service.domain.Performer;
import proj.concert.service.domain.Seat;
import proj.concert.service.domain.User;
import proj.concert.service.mapper.ConcertMapper;
import proj.concert.service.mapper.PerformerMapper;


import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.NewCookie;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.StreamingOutput;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Path("/concert-service")
public class ConcertResource {
    private static final HashMap<String, String> tokenStore = new HashMap<>();

    @GET
    @Path("/concerts")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllConcerts() {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            List<Concert> concerts = em.createQuery("SELECT c FROM Concert c", Concert.class).getResultList();
            List<ConcertDTO> concertDTOs = concerts.stream()
                    .map(ConcertMapper::toDTO)
                    .collect(Collectors.toList());
            return Response.ok(concertDTOs).build();
        } finally {
            em.close();
        }
    }

    @GET
    @Path("/concerts/{id}")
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

    @GET
    @Path("/concerts/summaries")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getConcertSummaries() {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            List<Concert> concerts = em.createQuery("SELECT c FROM Concert c", Concert.class).getResultList();
            List<ConcertSummaryDTO> concertSummaries = concerts.stream()
                    .map(concert -> new ConcertSummaryDTO(
                            concert.getId(),
                            concert.getTitle(),
                            concert.getImageName()
                    ))
                    .collect(Collectors.toList());
            return Response.ok(concertSummaries).build();
        } finally {
            em.close();
        }
    }


    @GET
    @Path("/{id}/seats")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAvailableSeats(@PathParam("id") Long concertId, @QueryParam("date") String dateString) {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            em.getTransaction().begin();
            Concert concert = em.find(Concert.class, concertId);
            if (concert == null) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }

            LocalDateTime date = null;
            if (dateString != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
                date = LocalDateTime.parse(dateString, formatter);
            }

            String jpql = "SELECT s FROM Seat s WHERE s.concert = :concert AND s.isBooked = false" +
                    (date != null ? " AND s.date = :date" : "");
            TypedQuery<Seat> query = em.createQuery(jpql, Seat.class);
            query.setParameter("concert", concert);
            if (date != null) {
                query.setParameter("date", date);
            }

            List<SeatDTO> availableSeats = query.getResultList().stream()
                    .map(seat -> new SeatDTO(seat.getLabel(), seat.getCost()))
                    .collect(Collectors.toList());

            em.getTransaction().commit();
            return Response.ok(availableSeats).build();
        } finally {
            em.close();
        }
    }



    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response loginUser(UserDTO user) {
        if (isValidUser(user.getUsername(), user.getPassword())) {
            String token = generateToken(user.getUsername());
            tokenStore.put(token, user.getUsername());


            NewCookie authCookie = new NewCookie("auth", token, "/", null, "Auth Cookie", NewCookie.DEFAULT_MAX_AGE, false);


            return Response.ok().cookie(authCookie).header("Authorization", "Bearer " + token).build();
        } else {
            return Response.status(Response.Status.UNAUTHORIZED).entity("Invalid username or password").build();
        }
    }

    private boolean isValidUser(String username, String password) {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            List<User> users = em.createQuery("SELECT u FROM User u WHERE u.username = :username AND u.password = :password", User.class)
                    .setParameter("username", username)
                    .setParameter("password", password)
                    .getResultList();
            return !users.isEmpty();
        } finally {
            em.close();
        }
    }

    private String generateToken(String username) {
        return UUID.randomUUID().toString();
    }

    @GET
    @Path("/performers")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllPerformers() {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            List<Performer> performers = em.createQuery("SELECT p FROM Performer p", Performer.class).getResultList();
            List<PerformerDTO> performerDTOs = performers.stream()
                    .map(PerformerMapper::toDTO)
                    .collect(Collectors.toList());

            return Response.ok(performerDTOs).build();
        } finally {
            em.close();
        }
    }

    @GET
    @Path("/performers/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPerformer(@PathParam("id") Long performerId) {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            Performer performer = em.find(Performer.class, performerId);
            if (performer == null) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            PerformerDTO performerDTO = PerformerMapper.toDTO(performer);
            return Response.ok(performerDTO).build();
        } finally {
            em.close();
        }
    }



    @GET
    @Path("/users/{userId}/reservations")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getReservations(@PathParam("userId") Integer userId) {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            em.getTransaction().begin();
            User user = em.find(User.class, userId);
            if (user == null) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }

            Set<Concert> userConcerts = user.getConcerts();


            List<ConcertDTO> userConcertDTOs = userConcerts.stream()
                    .map(ConcertMapper::toDTO)
                    .collect(Collectors.toList());

            em.getTransaction().commit();
            return Response.ok(userConcertDTOs).build();
        } finally {
            em.close();
        }
    }



}
