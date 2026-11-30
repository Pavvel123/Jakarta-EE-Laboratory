package pl.user.rest.controller;

import jakarta.annotation.security.PermitAll;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pl.user.domain.service.UserService;
import pl.user.rest.dto.UserRegisterDto;

@Path("/users")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserRestController {

    @Inject
    private UserService userService;

    @POST
    @Path("/register")
    @PermitAll
    public Response register(UserRegisterDto request) {
        if (request == null || request.username() == null || request.password() == null) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        if (userService.findByUsername(request.username()).isPresent()) {
            return Response.status(Response.Status.CONFLICT).build();
        }

        userService.registerNewUser(request.username(), request.password(), request.email());
        return Response.status(Response.Status.CREATED).build();
    }
}