package pl.vinyl.domain.service;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.SecurityContext;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotAuthorizedException;
import pl.artist.persistence.entity.ArtistEntity;
import pl.core.logging.LogOperation;
import pl.core.security.SecuredRoles;
import pl.user.persistence.entity.UserEntity;
import pl.user.persistence.repository.UserRepository;
import pl.vinyl.domain.model.VinylFilter;
import pl.vinyl.persistence.entity.VinylEntity;
import pl.vinyl.persistence.id.VinylId;
import pl.vinyl.persistence.repository.VinylRepository;

import java.util.List;
import java.util.Optional;

@RequestScoped
public class VinylService {

    @Inject
    private VinylRepository vinylRepository;

    @Inject
    private UserRepository userRepository;

    @Inject
    private SecurityContext securityContext;

    @SecuredRoles({"ADMIN", "USER"})
    public List<VinylEntity> findByArtistForCurrentUser(ArtistEntity artist, VinylFilter filter) {
        if (securityContext.isCallerInRole("ADMIN")) {
            return vinylRepository.findByArtistAndFilter(artist, null, filter);
        }
        UserEntity currentUser = userRepository.findByUsername(securityContext.getCallerPrincipal().getName())
                .orElseThrow(ForbiddenException::new);
        return vinylRepository.findByArtistAndFilter(artist, currentUser, filter);
    }

    @SecuredRoles({"ADMIN", "USER"})
    public Optional<VinylEntity> findById(VinylId id) {
        Optional<VinylEntity> vinylOpt = vinylRepository.findById(id);
        if (vinylOpt.isPresent()) {
            checkOwnerOrAdmin(vinylOpt.get());
        }
        return vinylOpt;
    }

    @LogOperation("CREATE")
    @SecuredRoles({"ADMIN", "USER"})
    public void save(VinylEntity vinyl) {
        vinyl.setUser(getCurrentUser());
        vinylRepository.save(vinyl);
    }

    @LogOperation("UPDATE")
    @SecuredRoles({"ADMIN", "USER"})
    public void update(VinylEntity vinyl) {
        VinylEntity existing = vinylRepository.findById(vinyl.getId())
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono płyty"));
        checkOwnerOrAdmin(existing);

        vinyl.setUser(existing.getUser());
        vinylRepository.update(vinyl);
    }
    
    @LogOperation("DELETE")
    @SecuredRoles({"ADMIN", "USER"})
    public void delete(VinylId id) {
        VinylEntity existing = vinylRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Nie znaleziono płyty"));
        checkOwnerOrAdmin(existing);
        vinylRepository.delete(id);
    }

    private boolean isAdmin() {
        return securityContext.isCallerInRole("ADMIN");
    }

    private UserEntity getCurrentUser() {
        if (securityContext.getCallerPrincipal() == null) {
            throw new NotAuthorizedException("Bearer");
        }
        String username = securityContext.getCallerPrincipal().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotAuthorizedException("Bearer"));
    }

    private void checkOwnerOrAdmin(VinylEntity vinyl) {
        if (isAdmin()) {
            return;
        }
        String caller = securityContext.getCallerPrincipal().getName();
        if (vinyl.getUser() == null || !caller.equals(vinyl.getUser().getUsername())) {
            throw new ForbiddenException("Brak uprawnień do zasobu innego użytkownika");
        }
    }
}