package proj.concert.service.services;

import proj.concert.common.dto.ConcertDTO;
import proj.concert.common.dto.ConcertSummaryDTO;
import proj.concert.common.dto.SeatDTO;
import proj.concert.common.dto.UserDTO;
import proj.concert.service.domain.Concert;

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
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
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
    @Path("/seats/{date}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSeatsByDate(@PathParam("date") String dateString, @QueryParam("status") String status) {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            LocalDateTime date;
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
                date = LocalDateTime.parse(dateString, formatter);
            } catch (DateTimeParseException e) {
                return Response.status(Response.Status.BAD_REQUEST).entity("Invalid date format").build();
            }

            String jpql = "SELECT s FROM Seat s WHERE s.date = :date";
            if (status != null) {
                switch (status.toLowerCase()) {
                    case "booked":
                        jpql += " AND s.isBooked = true";
                        break;
                    case "unbooked":
                        jpql += " AND s.isBooked = false";
                        break;
                    case "any":

                        break;
                    default:
                        return Response.status(Response.Status.BAD_REQUEST).entity("Invalid status parameter").build();
                }
            }

            TypedQuery<Seat> query = em.createQuery(jpql, Seat.class);
            query.setParameter("date", date);

            List<SeatDTO> seats = query.getResultList().stream()
                    .map(seat -> new SeatDTO(seat.getLabel(), seat.getPrice()))
                    .collect(Collectors.toList());

            return Response.ok(seats).build();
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







}
