package pl.artist.domain.service;

import java.util.List;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import pl.artist.persistence.entity.ArtistEntity;
import pl.artist.persistence.id.ArtistId;
import pl.artist.persistence.repository.ArtistRepository;
import pl.core.security.SecuredRoles;

@ApplicationScoped
public class ArtistService {

    @Inject
    private ArtistRepository repository;

    @SecuredRoles({"ADMIN", "USER"})
    public Optional<ArtistEntity> findArtist(ArtistId id) {
        return repository.findById(id);
    }

    @SecuredRoles({"ADMIN", "USER"})
    public List<ArtistEntity> findAllArtists() {
        return repository.findAll();
    }

    @SecuredRoles({"ADMIN"})
    public void save(ArtistEntity artist) {
        repository.save(artist);
    }

    @SecuredRoles({"ADMIN"})
    public void update(ArtistEntity artist) {
        repository.update(artist);
    }

    @SecuredRoles({"ADMIN"})
    public void delete(ArtistId id) {
        repository.delete(id);
    }
}
