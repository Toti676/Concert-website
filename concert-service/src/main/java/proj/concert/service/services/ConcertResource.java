package proj.concert.service.services;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import javax.ws.rs.*;
import javax.ws.rs.core.*;

import org.apache.commons.lang3.NotImplementedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import proj.concert.common.dto.ConcertDTO;
import proj.concert.service.domain.Concert;


@Path("/concerts")
//@Consumes({javax.ws.rs.core.MediaType.APPLICATION_JSON, SerializationMessageBodyReaderAndWriter.APPLICATION_JAVA_SERIALIZED_OBJECT})
//@Produces({
//        javax.ws.rs.core.MediaType.APPLICATION_JSON,
//        SerializationMessageBodyReaderAndWriter.APPLICATION_JAVA_SERIALIZED_OBJECT
//})
public class ConcertResource {

    private static Logger LOGGER = LoggerFactory.getLogger(ConcertResource.class);

    private Map<Long, Concert> concertDB = new ConcurrentHashMap<>();

    private AtomicLong idCounter = new AtomicLong();


//        @GET
//        public List<ConcertDTO> getAllConcerts() {
//            List<ConcertDTO> concerts = concertDB.get(1);
//            return concerts;
//        }

    // TODO Implement this.


}
