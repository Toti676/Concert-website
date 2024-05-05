package proj.concert.service.services;

import proj.concert.common.dto.*;
import proj.concert.service.domain.*;

import proj.concert.service.mapper.BookingMapper;
import proj.concert.service.mapper.ConcertMapper;
import proj.concert.service.mapper.PerformerMapper;


import javax.persistence.EntityManager;
import javax.persistence.LockModeType;
import javax.persistence.TypedQuery;
import javax.ws.rs.*;
import javax.ws.rs.core.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.time.format.DateTimeParseException;

import java.util.*;
import java.util.stream.Collectors;

@Path("/concert-service")
public class ConcertResource {
    private static final HashMap<String, String> tokenStore = new HashMap<>();

    @GET
    @Path("/concerts")
    @Produces(MediaType.APPLICATION_JSON)
    // Retrieves all concerts
    public Response getAllConcerts() {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            List<Concert> concerts = em.createQuery("SELECT c FROM Concert c", Concert.class).getResultList(); // Fetching all concerts from the database
            List<ConcertDTO> concertDTOs = concerts.stream() // Converting Concert entities to DTOs as defined in ConcertDTO class
                    .map(ConcertMapper::toDTO)
                    .collect(Collectors.toList());
            return Response.ok(concertDTOs).build(); // Return details of a concert as a successful response
        } finally {
            em.close(); // Closing EntityManager
        }
    }

    @GET
    @Path("/concerts/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    // Retrieve a particular concert with ID
    public Response getConcert(@PathParam("id") Long id) {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            em.getTransaction().begin();
            Concert concert = em.find(Concert.class, id); // Find Concert with ID
            if (concert == null) {
                return Response.status(Response.Status.NOT_FOUND).build(); // Return Error 404 if concert is not found
            }
            ConcertDTO concertDTO = ConcertMapper.toDTO(concert); // Convert concert entity to DTO
            em.getTransaction().commit();
            return Response.ok(concertDTO).build(); // Return details of a concert as a successful response
        } finally {
            em.close(); // Closing EntityManager
        }
    }

    @GET
    @Path("/concerts/summaries")
    @Produces(MediaType.APPLICATION_JSON)
    // Retrieve summaries of every concert
    public Response getConcertSummaries() {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            List<Concert> concerts = em.createQuery("SELECT c FROM Concert c", Concert.class).getResultList(); // Fetching all concerts from the database
            List<ConcertSummaryDTO> concertSummaries = concerts.stream() // Convert concerts to summary DTOs
                    .map(concert -> new ConcertSummaryDTO(
                            concert.getId(),
                            concert.getTitle(),
                            concert.getImageName()
                    ))
                    .collect(Collectors.toList());
            return Response.ok(concertSummaries).build(); // Return summaries of concerts as a successful response
        } finally {
            em.close(); // Closing EntityManager
        }
    }


    @GET
    @Path("/{id}/seats")
    @Produces(MediaType.APPLICATION_JSON)
    // Retrieve the available seats for a particular concert
    public Response getAvailableSeats(@PathParam("id") Long concertId, @QueryParam("date") String dateString) {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            em.getTransaction().begin();
            Concert concert = em.find(Concert.class, concertId);
            if (concert == null) {
                return Response.status(Response.Status.NOT_FOUND).build(); // Return Error 404 if concert is not found
            }

            LocalDateTime date = null;
            if (dateString != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
                date = LocalDateTime.parse(dateString, formatter);
            }

            String jpql = "SELECT s FROM Seat s WHERE s.concert = :concert AND s.isBooked = false" +
                    (date != null ? " AND s.date = :date" : "");  // Query for available seats
            TypedQuery<Seat> query = em.createQuery(jpql, Seat.class);
            query.setParameter("concert", concert);
            if (date != null) {
                query.setParameter("date", date);
            }

            query.setLockMode(LockModeType.PESSIMISTIC_READ); // Set lock mode to pessimistic read
            List<SeatDTO> availableSeats = query.getResultList().stream()
                    .map(seat -> new SeatDTO(seat.getLabel(), seat.getCost()))
                    .collect(Collectors.toList());

            em.getTransaction().commit();
            return Response.ok(availableSeats).build(); // Return available seats for a concert as a successful response
        } finally {
            em.close(); // Closing EntityManager
        }
    }



    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    //Login endpoint
    public Response loginUser(UserDTO user) {
        if (isValidUser(user.getUsername(), user.getPassword())) {
            String token = generateToken(user.getUsername());
            tokenStore.put(token, user.getUsername());


            NewCookie authCookie = new NewCookie("auth", token, "/", null, "Auth Cookie", NewCookie.DEFAULT_MAX_AGE, false); // Creating authentication cookie


            return Response.ok().cookie(authCookie).header("Authorization", "Bearer " + token).build(); // Returning success response with authentication cookie
        } else {
            return Response.status(Response.Status.UNAUTHORIZED).entity("Invalid username or password").build(); // Return Unauthorized Error and provide invalid credentials message
        }
    }

    // Helper method used for Login Endpoint
    private boolean isValidUser(String username, String password) {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {

            List<User> users = em.createQuery("SELECT u FROM User u WHERE u.username = :username AND u.password = :password", User.class) // Querying the database to check if the user credentials are valid
                    .setParameter("username", username)
                    .setParameter("password", password)
                    .getResultList();
            return !users.isEmpty();
        } finally {
            em.close(); // Closing EntityManager
        }
    }

    // Generate and return a unique token using UUID
    private String generateToken(String username) {
        return UUID.randomUUID().toString(); // Generate and return unique token
    }

    @GET
    @Path("/performers")
    @Produces(MediaType.APPLICATION_JSON)
    // Retrieve all performers
    public Response getAllPerformers() {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            // Fetch a list of all performers from the database
            List<Performer> performers = em.createQuery("SELECT p FROM Performer p", Performer.class).getResultList();
            List<PerformerDTO> performerDTOs = performers.stream() // Convert performers to DTOs
                    .map(PerformerMapper::toDTO)
                    .collect(Collectors.toList());

            return Response.ok(performerDTOs).build(); // Returning success response code
        } finally {
            em.close(); // Closing EntityManager
        }
    }

    @GET
    @Path("/performers/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    // Retrieve a specific performer with id
    public Response getPerformer(@PathParam("id") Long performerId) {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            Performer performer = em.find(Performer.class, performerId); // Find performer by ID
            if (performer == null) {
                return Response.status(Response.Status.NOT_FOUND).build(); // Return 404 if performer not found
            }
            PerformerDTO performerDTO = PerformerMapper.toDTO(performer); // Convert performer entity to DTO
            return Response.ok(performerDTO).build(); // Returning success response code
        } finally {
            em.close(); // Closing EntityManager
        }
    }

    @GET
    @Path("/bookings")
    @Produces(MediaType.APPLICATION_JSON)
    // Retrieve all bookings for a user
    public Response getAllBookingsForUser(@CookieParam("auth") Cookie authCookie) {
        if (authCookie == null || !tokenStore.containsKey(authCookie.getValue())) {
            return Response.status(Response.Status.UNAUTHORIZED).build(); // Return 401 Unauthorized Error if the user is not authenticated
        }

        String username = tokenStore.get(authCookie.getValue());
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            List<Booking> bookings = em.createQuery("SELECT b FROM Booking b WHERE b.user.username = :username", Booking.class) // Query database to fetch bookings for the authenticated user
                    .setParameter("username", username)
                    .getResultList();
            List<BookingDTO> bookingDTOs = bookings.stream() // Convert bookings to DTOs
                    .map(BookingMapper::toDTO)
                    .collect(Collectors.toList());
            return Response.ok(bookingDTOs).build(); // Respond with a successful HTTP status and booking DTOs
        } finally {
            em.close(); // Closing EntityManager
        }
    }

    @POST
    @Path("/bookings")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createBooking(BookingRequestDTO bookingRequest, @CookieParam("auth") Cookie authCookie) {
        if (authCookie == null || !tokenStore.containsKey(authCookie.getValue())) {
            return Response.status(Response.Status.UNAUTHORIZED).build(); // Return 401 Unauthorized Error if the user is not authenticated
        }

        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            em.getTransaction().begin();
            User user = em.createQuery("SELECT u FROM User u WHERE u.username = :username", User.class) // Retrieve user based on the token stored in the cookie
                    .setParameter("username", tokenStore.get(authCookie.getValue()))
                    .getSingleResult();

            Concert concert = em.find(Concert.class, bookingRequest.getConcertId()); // Find the concert based on the provided ID in the booking request
            if (concert == null || !concert.getDates().contains(bookingRequest.getDate())) {
                em.getTransaction().rollback();
                return Response.status(Response.Status.BAD_REQUEST).build(); // Respond with a HTTP 400 Bad Request status
            }

            List<Seat> requestedSeats = em.createQuery("SELECT s FROM Seat s WHERE s.label IN :labels AND s.date = :date", Seat.class) // Retrieve requested seats for the booking
                    .setParameter("labels", bookingRequest.getSeatLabels())
                    .setParameter("date", bookingRequest.getDate())
                    .setLockMode(LockModeType.PESSIMISTIC_WRITE) // Set the lock mode to pessimistic write to lock the selected entities for writing
                    .getResultList();

            // Check if the number of requested seats matches the number of provided seat labels
            if (requestedSeats.size() != bookingRequest.getSeatLabels().size()) {
                em.getTransaction().rollback();
                return Response.status(Response.Status.BAD_REQUEST).build(); // Return a 400 Bad Request response status
            }

            // Check if any of the seats are already booked
            boolean anyBooked = requestedSeats.stream().anyMatch(Seat::isBooked);
            if (anyBooked) {
                em.getTransaction().rollback();
                return Response.status(Response.Status.FORBIDDEN).build();  // Return 403 when any seat is already booked
            }

            // Mark requested seats as booked
            requestedSeats.forEach(seat -> seat.setIsBooked(true));
            Booking booking = new Booking(user, concert, bookingRequest.getDate(), requestedSeats);
            em.persist(booking);
            em.getTransaction().commit();

            return Response.status(Response.Status.CREATED).entity(BookingMapper.toDTO(booking)).build(); // Return a successful response with the created booking DTO
        } catch (Exception e) {
            em.getTransaction().rollback();
            return Response.serverError().entity("Error processing booking: " + e.getMessage()).build(); // Return a server error response with an error message if an exception occurs during booking processing
        } finally {
            em.close(); // Closing EntityManager
        }
    }


    @Path("/{id}/seats")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    // Retrieving seats for concert on a particular date
    public Response getSeatsForDate(
            @PathParam("id") Long concertId,
            @QueryParam("date") String dateString,
            @QueryParam("status") String status) {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            em.getTransaction().begin();
            Concert concert = em.find(Concert.class, concertId); // Find the concert based on the provided ID
            if (concert == null) {
                return Response.status(Response.Status.NOT_FOUND).build(); // Return a 404 Not Found response status
            }

            LocalDateTime date;
            try {
                date = LocalDateTime.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            } catch (DateTimeParseException e) {
                return Response.status(Response.Status.BAD_REQUEST).entity("Invalid date format").build(); // Return a 400 Bad Request response status with a message indicating invalid date format
            }


            String queryStr = "SELECT s FROM Seat s WHERE s.concert = :concert AND s.date = :date"; // Constructing JPQL query to retrieve seats for the given concert and date
            // Add filters based on seat status (booked or unbooked)
            if ("Booked".equalsIgnoreCase(status)) {
                queryStr += " AND s.isBooked = true";
            } else if ("Unbooked".equalsIgnoreCase(status)) {
                queryStr += " AND s.isBooked = false";
            }

            TypedQuery<Seat> query = em.createQuery(queryStr, Seat.class);
            query.setParameter("concert", concert);
            query.setParameter("date", date);

            List<SeatDTO> seatDTOs = query.getResultList().stream() // Retrieve seat DTOs based on the query result
                    .map(seat -> new SeatDTO(seat.getLabel(), seat.getCost()))
                    .collect(Collectors.toList());

            em.getTransaction().commit();
            return Response.ok(seatDTOs).build();
        } catch (Exception e) {
            em.getTransaction().rollback();
            return Response.serverError().entity("Internal server error").build(); // Return a server error response with an error message if an exception occurs during the booking processing
        } finally {
            em.close(); // Closing Transaction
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
                return Response.status(Response.Status.BAD_REQUEST).entity("Invalid date format").build(); // Return a 400 Bad Request response status with a message indicating an invalid date format
            }

            String jpql = "SELECT s FROM Seat s WHERE s.date = :date"; // Construct JPQL query to retrieve seats based on date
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
                        return Response.status(Response.Status.BAD_REQUEST).entity("Invalid status parameter").build(); // Return a 400 Bad Request response status with a message indicating an invalid status parameter
                }
            }

            TypedQuery<Seat> query = em.createQuery(jpql, Seat.class);
            query.setParameter("date", date);

            // Retrieve seat DTOs based on the query result
            List<SeatDTO> seats = query.getResultList().stream()
                    .map(seat -> new SeatDTO(seat.getLabel(), seat.getCost()))
                    .collect(Collectors.toList());

            return Response.ok(seats).build(); // Return a successful response with the list of seats
        } finally {
            em.close(); // Closing Transaction
        }
    }





    @GET
    @Path("/users/{userId}/reservations")
    @Produces(MediaType.APPLICATION_JSON)
    // Method to get reservations for a user
    public Response getReservations(@PathParam("userId") Integer userId) {
        EntityManager em = PersistenceManager.instance().createEntityManager();
        try {
            em.getTransaction().begin();
            User user = em.find(User.class, userId); // Find the user based on the userId
            if (user == null) {
                return Response.status(Response.Status.NOT_FOUND).build(); // Return a 404 Error response if user is not found
            }

            Set<Concert> userConcerts = user.getConcerts(); // Retrieve concerts reserved by the user

            // Convert user concerts to DTOs
            List<ConcertDTO> userConcertDTOs = userConcerts.stream()
                    .map(ConcertMapper::toDTO)
                    .collect(Collectors.toList());

            em.getTransaction().commit();
            return Response.ok(userConcertDTOs).build(); // Return a success response with the list of concert DTOs associated with the specified user
        } finally {
            em.close(); // Closing Transaction
        }
    }

}
