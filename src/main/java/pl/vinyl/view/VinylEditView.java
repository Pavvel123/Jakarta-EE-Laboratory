package pl.vinyl.view;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import lombok.Setter;
import pl.artist.domain.service.ArtistService;
import pl.artist.persistence.entity.ArtistEntity;
import pl.vinyl.domain.service.VinylService;
import pl.vinyl.persistence.entity.VinylEntity;
import pl.vinyl.persistence.enumeration.VinylCondition;
import pl.vinyl.persistence.id.VinylId;

import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import java.util.Optional;

@Named
@ViewScoped
public class VinylEditView implements Serializable {

    @Inject
    private VinylService vinylService;

    @Inject
    private ArtistService artistService;

    @Getter
    @Setter
    private VinylId id;

    @Getter
    @Setter
    private VinylEntity vinyl;

    @Getter
    private List<ArtistEntity> artists;

    @Getter
    private VinylEntity conflictingVinyl;

    public void init() throws IOException {
        FacesContext fc = FacesContext.getCurrentInstance();
        try {
            Optional<VinylEntity> found = vinylService.findById(id);
            if (found.isPresent()) {
                this.vinyl = found.get();
                this.artists = artistService.findAllArtists();
            } else {
                fc.getExternalContext().responseSendError(HttpServletResponse.SC_NOT_FOUND, "Not found");
                fc.responseComplete();
            }
        } catch (jakarta.ws.rs.ForbiddenException e) {
            fc.getExternalContext().responseSendError(HttpServletResponse.SC_FORBIDDEN, "Forbidden");
            fc.responseComplete();
        }
    }

    public VinylCondition[] getConditions() {
        return VinylCondition.values();
    }

    public String save() {
        FacesContext fc = FacesContext.getCurrentInstance();
        try {
            vinylService.update(this.vinyl);
            this.conflictingVinyl = null;
            return "/artist/artist_view.xhtml?faces-redirect=true&id=" + this.vinyl.getArtist().getId().getId();
        } catch (Exception ex) {
            if (isOptimisticLockException(ex)) {
                this.conflictingVinyl = vinylService.findById(this.id).orElse(null);
                if (this.conflictingVinyl != null) {
                    // Aktualizacja wersji pozwala użytkownikowi zatwierdzić swoje dane w kolejnym kroku
                    this.vinyl.setVersion(this.conflictingVinyl.getVersion());
                }
                fc.addMessage(null, new FacesMessage(
                        FacesMessage.SEVERITY_WARN,
                        "Konflikt wersji (Optimistic Locking)",
                        "Rekord został zmodyfikowany przez innego użytkownika. Porównaj aktualny stan z bazy ze swoimi zmianami poniżej."
                ));
                return null;
            }
            throw ex;
        }
    }

    public void reloadFromDatabase() {
        if (this.conflictingVinyl != null) {
            this.vinyl = this.conflictingVinyl;
            this.conflictingVinyl = null;
        }
    }
    
    private boolean isOptimisticLockException(Throwable throwable) {
        Throwable current = throwable;
        while (current != null) {
            if (current instanceof jakarta.persistence.OptimisticLockException) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}