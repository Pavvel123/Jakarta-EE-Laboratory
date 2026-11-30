package pl.core.security;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;

@Named
@RequestScoped
public class AuthView {

    @Inject
    private SecurityContext securityContext;

    public boolean isAuthenticated() {
        return securityContext.getCallerPrincipal() != null;
    }

    public String getUsername() {
        return isAuthenticated() ? securityContext.getCallerPrincipal().getName() : null;
    }

    public boolean isAdmin() {
        return securityContext.isCallerInRole("ADMIN");
    }

    public void logout() throws ServletException, IOException {
        FacesContext fc = FacesContext.getCurrentInstance();
        ExternalContext ec = fc.getExternalContext();
        HttpServletRequest request = (HttpServletRequest) ec.getRequest();

        request.logout();

        if (request.getSession(false) != null) {
            ec.invalidateSession();
        }

        if (!ec.isResponseCommitted()) {
            ec.redirect("http://localhost:9000/logout");
        }

        fc.responseComplete();
    }
}