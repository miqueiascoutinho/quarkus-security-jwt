package br.com.miqueias;

import java.time.LocalDateTime;

import org.eclipse.microprofile.jwt.Claim;
import org.eclipse.microprofile.jwt.JsonWebToken;

import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.SecurityContext;

@Path("v1")
@Produces(MediaType.TEXT_PLAIN)
public class SecurityResource {

    @Inject
    private JsonWebToken jwt;

    @GET
    @Path("/publico")
    @PermitAll
    public String endpontPublico(@Context SecurityContext ctx) {
        return getResponseString(ctx);
    }

    @GET
    @Path("privado")
    @RolesAllowed({"Admin","User"})
    public String endpointPrivado(@Context SecurityContext ctx) {
        return getResponseString(ctx) + ", birthdate: %s".formatted(jwt.getClaim("birthdate").toString());
    }

    private String getResponseString(SecurityContext ctx) {
        String name;
        if (ctx.getUserPrincipal() == null) {
            name = "anonymous";
        } else if (!ctx.getUserPrincipal().getName().equals(jwt.getName())) {
            throw new InternalServerErrorException("Principal and JsonWebToken names do not match");
        } else {
            name = ctx.getUserPrincipal().getName();
        }
        return String.format("hello %s,"
                + " isHttps: %s,"
                + " authScheme: %s,"
                + " hasJWT: %s",
                name, ctx.isSecure(), ctx.getAuthenticationScheme(), hasJwt());
    }

    private boolean hasJwt() {
        return jwt.getClaimNames() != null;
    }

}

record Health(String status, LocalDateTime data) {
    Health() {
        this("OK", LocalDateTime.now());
    }

}
