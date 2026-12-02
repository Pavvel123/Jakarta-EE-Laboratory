package pl.artist.persistence.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import pl.artist.persistence.entity.ArtistEntity;
import pl.artist.persistence.id.ArtistId;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ArtistRepository {

    @Inject
    private EntityManager em;

    public void save(ArtistEntity user) {
        em.getTransaction().begin();
        em.persist(user);
        em.getTransaction().commit();
    }

    public Optional<ArtistEntity> findById(ArtistId id) {
        return Optional.ofNullable(em.find(ArtistEntity.class, id));
    }

    public List<ArtistEntity> findAll() {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<ArtistEntity> cq = cb.createQuery(ArtistEntity.class);
        Root<ArtistEntity> root = cq.from(ArtistEntity.class);
        cq.select(root);
        return em.createQuery(cq).getResultList();
    }

    public void update(ArtistEntity artist) {
        em.getTransaction().begin();
        em.merge(artist);
        em.getTransaction().commit();
    }

    public void delete(ArtistId id) {
        em.getTransaction().begin();
        ArtistEntity artist = em.find(ArtistEntity.class, id);
        if (artist != null) {
            em.remove(artist);
        }
        em.getTransaction().commit();
    }
}