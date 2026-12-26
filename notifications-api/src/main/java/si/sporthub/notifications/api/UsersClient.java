package si.sporthub.notifications.api;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.UUID;

@Path("/v1/users")
@RegisterRestClient(configKey = "users-api")
public interface UsersClient {

    @GET
    @Path("/{userId}/contact")
    UserContactDto getUserContact(@PathParam("userId") UUID userId);
}