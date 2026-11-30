package pl.core.security;

// import jakarta.annotation.security.DeclareRoles;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.authentication.mechanism.http.OpenIdAuthenticationMechanismDefinition;
import jakarta.security.enterprise.authentication.mechanism.http.openid.ClaimsDefinition;
import jakarta.security.enterprise.authentication.mechanism.http.openid.LogoutDefinition;

@ApplicationScoped
// @DeclareRoles({"ADMIN", "USER"})
@OpenIdAuthenticationMechanismDefinition(
    providerURI = "http://localhost:9000",
    clientId = "liberty-client",
    clientSecret = "liberty-secret",
    redirectURI = "${baseURL}/callback",
    redirectToOriginalResource = true,
    useSession = true,
    scope = {"openid", "profile"},
    claimsDefinition = @ClaimsDefinition(
        callerNameClaim = "sub",
        callerGroupsClaim = "roles"
    ),
    logout = @LogoutDefinition(
        redirectURI = "http://localhost:9000/logout"
    )
)
public class OidcConfig {
}