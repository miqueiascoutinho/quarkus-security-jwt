package br.com.miqueias;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Set;

import org.eclipse.microprofile.jwt.Claims;

import br.com.miqueias.domain.Pessoa;
import io.smallrye.jwt.build.Jwt;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;

@Path("v1/token-jwt")
@Consumes(MediaType.APPLICATION_JSON)
public class GenerateTokenResource {

    @POST
    public String generateToken(Pessoa pessoa) {
        System.out.println(pessoa);

        return Jwt.issuer("http://coutinho.io/jwt")
                .expiresIn(Duration.ofMinutes(1))
                .groups(Set.of("Admin"))
                .upn(pessoa.name())
                .subject(pessoa.name())
                .claim("birthdate", pessoa.birthdate())
                .claim(Claims.full_name.name(), pessoa.name())
                .sign();
    }

}