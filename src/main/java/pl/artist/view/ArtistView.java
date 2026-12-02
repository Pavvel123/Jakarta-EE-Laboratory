package pl.artist.view;

import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Getter;
import lombok.Setter;
import pl.artist.domain.service.ArtistService;
import pl.artist.persistence.entity.ArtistEntity;
import pl.artist.persistence.id.ArtistId;
import pl.vinyl.domain.model.VinylFilter;
import pl.vinyl.domain.service.VinylService;
import pl.vinyl.persistence.entity.VinylEntity;
import pl.vinyl.persistence.enumeration.VinylCondition;

import java.io.IOException;
import java.io.Serializable;
import java.util.List;
import java.util.Optional;

@Named
@ViewScoped
public class ArtistView implements Serializable {

    @Inject
    private ArtistService artistService;

    @Inject
    private VinylService vinylService;

    @Getter
    @Setter
    private ArtistId id;

    @Getter
    private ArtistEntity artist;

    @Getter
    private List<VinylEntity> vinyls;

    @Getter
    private VinylFilter filter = new VinylFilter();

    public void applyFilter() {
        this.vinyls = vinylService.findByArtistForCurrentUser(this.artist, this.filter);
    }

    public void clearFilter() {
        this.filter = new VinylFilter();
        this.vinyls = vinylService.findByArtistForCurrentUser(this.artist, this.filter);
    }

    public void init() throws IOException {
        Optional<ArtistEntity> found = artistService.findArtist(id);
        if (found.isPresent()) {
            this.artist = found.get();
            this.vinyls = vinylService.findByArtistForCurrentUser(this.artist, this.filter);
        } else {
            FacesContext.getCurrentInstance().getExternalContext()
                .responseSendError(HttpServletResponse.SC_NOT_FOUND, "Not found");
        }
    }

    public void deleteVinyl(VinylEntity vinyl) {
        vinylService.delete(vinyl.getId());
        this.vinyls = vinylService.findByArtistForCurrentUser(this.artist, this.filter);
    }

    public VinylCondition[] getConditions() {
        return VinylCondition.values();
    }
}