package proj.concert.service.services;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.core.Response;

@Path("/concerts")
public class ConcertResource {

    @GET
    @Path("/1")
    public Response retrieveConcert() {



        return Response.ok("1").build();

    }






}
