package pl.core.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.proc.ConfigurableJWTProcessor;
import com.nimbusds.jwt.proc.DefaultJWTClaimsVerifier;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.AuthenticationStatus;
import jakarta.security.enterprise.authentication.mechanism.http.HttpAuthenticationMechanism;
import jakarta.security.enterprise.authentication.mechanism.http.HttpMessageContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.net.URI;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@ApplicationScoped
public class JwtAuthenticationMechanism implements HttpAuthenticationMechanism {

    private static final String ISSUER = "http://localhost:9000";
    private static final String JWKS_URL = "http://localhost:9000/oauth2/jwks";

    private ConfigurableJWTProcessor<SecurityContext> jwtProcessor;

    @PostConstruct
    public void init() {
        try {
            JWKSource<SecurityContext> keySource = JWKSourceBuilder
                    .create(URI.create(JWKS_URL).toURL())
                    .retrying(true)
                    .build();

            jwtProcessor = new DefaultJWTProcessor<>();
            jwtProcessor.setJWSKeySelector(
                    new JWSVerificationKeySelector<>(JWSAlgorithm.RS256, keySource)
            );
            jwtProcessor.setJWTClaimsSetVerifier(new DefaultJWTClaimsVerifier<>(
                    new JWTClaimsSet.Builder().issuer(ISSUER).build(),
                    Set.of("sub", "iss", "exp")
            ));
        } catch (Exception e) {
            throw new IllegalStateException("Błąd inicjalizacji weryfikatora JWT", e);
        }
    }

    @Override
    public AuthenticationStatus validateRequest(HttpServletRequest request,
                                                HttpServletResponse response,
                                                HttpMessageContext context) {
        String authHeader = request.getHeader("Authorization");

        // Jeśli brak nagłówka Bearer:
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // Rejestracja oraz widoki spoza /api są przepuszczane bez tokena
            String path = request.getRequestURI();
            if (path.endsWith("/api/users/register") || !path.contains("/api/")) {
                return context.doNothing();
            }
            return context.responseUnauthorized(); // 401 Unauthorized dla chronionych zasobów REST
        }

        String token = authHeader.substring("Bearer ".length()).trim();
        try {
            JWTClaimsSet claims = jwtProcessor.process(token, null);
            String username = claims.getSubject();
            List<String> roleList = claims.getStringListClaim("roles");
            Set<String> roles = roleList != null ? new HashSet<>(roleList) : Set.of();

            return context.notifyContainerAboutLogin(username, roles);
        } catch (Exception e) {
            return context.responseUnauthorized(); // 401 Unauthorized przy błędnym lub wygasłym tokenie
        }
    }
}