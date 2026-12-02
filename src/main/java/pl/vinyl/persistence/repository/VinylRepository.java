package pl.vinyl.persistence.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import pl.artist.persistence.entity.ArtistEntity;
import pl.user.persistence.entity.UserEntity;
import pl.vinyl.domain.model.VinylFilter;
import pl.vinyl.persistence.entity.VinylEntity;
import pl.vinyl.persistence.entity.VinylEntity_;
import pl.vinyl.persistence.id.VinylId;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class VinylRepository {

    @Inject
    private EntityManager em;

    public void save(VinylEntity vinyl) {
        em.getTransaction().begin();

        if (vinyl.getArtist() != null) {
            ArtistEntity managedArtist = em.find(ArtistEntity.class, vinyl.getArtist().getId());
            if (managedArtist != null) {
                vinyl.setArtist(managedArtist);
                if (!managedArtist.getRecords().contains(vinyl)) {
                    managedArtist.getRecords().add(vinyl);
                }
            }
        }

        if (vinyl.getUser() != null) {
            UserEntity managedUser = em.find(UserEntity.class, vinyl.getUser().getId());
            if (managedUser != null) {
                vinyl.setUser(managedUser);
                if (!managedUser.getRecords().contains(vinyl)) {
                    managedUser.getRecords().add(vinyl);
                }
            }
        }

        em.persist(vinyl);
        em.getTransaction().commit();
    }

    public Optional<VinylEntity> findById(VinylId id) {
        return Optional.ofNullable(em.find(VinylEntity.class, id));
    }

    public List<VinylEntity> findAll() {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<VinylEntity> cq = cb.createQuery(VinylEntity.class);
        Root<VinylEntity> root = cq.from(VinylEntity.class);
        cq.select(root);
        return em.createQuery(cq).getResultList();
    }

    public List<VinylEntity> findByArtist(ArtistEntity artist) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<VinylEntity> cq = cb.createQuery(VinylEntity.class);
        Root<VinylEntity> root = cq.from(VinylEntity.class);
        cq.select(root).where(cb.equal(root.get(VinylEntity_.artist), artist));
        return em.createQuery(cq).getResultList();
    }
    
    public List<VinylEntity> findByArtistAndUser(ArtistEntity artist, UserEntity user) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<VinylEntity> cq = cb.createQuery(VinylEntity.class);
        Root<VinylEntity> root = cq.from(VinylEntity.class);
        cq.select(root).where(cb.and(
                cb.equal(root.get(VinylEntity_.artist), artist),
                cb.equal(root.get(VinylEntity_.user), user)));
        return em.createQuery(cq).getResultList();
    }

    public List<VinylEntity> findByArtistAndFilter(ArtistEntity artist, UserEntity user, VinylFilter filter) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<VinylEntity> cq = cb.createQuery(VinylEntity.class);
        Root<VinylEntity> root = cq.from(VinylEntity.class);
    
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(root.get(VinylEntity_.artist), artist));
    
        if (user != null) {
            predicates.add(cb.equal(root.get(VinylEntity_.user), user));
        }
    
        if (filter != null) {
            if (filter.getTitle() != null && !filter.getTitle().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get(VinylEntity_.title)),
                        "%" + filter.getTitle().trim().toLowerCase() + "%"
                ));
            }
            if (filter.getReleaseDate() != null) {
                predicates.add(cb.equal(root.get(VinylEntity_.releaseDate), filter.getReleaseDate()));
            }
            if (filter.getPrice() != null) {
                predicates.add(cb.equal(root.get(VinylEntity_.price), filter.getPrice()));
            }
            if (filter.getCondition() != null) {
                predicates.add(cb.equal(root.get(VinylEntity_.condition), filter.getCondition()));
            }
            if (filter.getVersion() != null) {
                predicates.add(cb.equal(root.get(VinylEntity_.version), filter.getVersion()));
            }
            if (filter.getCreatedAt() != null) {
                predicates.add(cb.equal(root.get(VinylEntity_.createdAt), filter.getCreatedAt()));
            }
            if (filter.getUpdatedAt() != null) {
                predicates.add(cb.equal(root.get(VinylEntity_.updatedAt), filter.getUpdatedAt()));
            }
        }
    
        cq.select(root).where(cb.and(predicates.toArray(new Predicate[0])));
        return em.createQuery(cq).getResultList();
    }

    public void update(VinylEntity vinyl) {
        em.getTransaction().begin();

        VinylEntity existing = em.find(VinylEntity.class, vinyl.getId());
        if (existing != null) {
            ArtistEntity oldArtist = existing.getArtist();
            ArtistEntity newArtist = vinyl.getArtist() != null
                    ? em.find(ArtistEntity.class, vinyl.getArtist().getId())
                    : null;

            if (oldArtist != null && !oldArtist.equals(newArtist)) {
                oldArtist.getRecords().remove(existing);
            }
            if (newArtist != null && !newArtist.getRecords().contains(existing)) {
                newArtist.getRecords().add(existing);
            }
            vinyl.setArtist(newArtist);

            UserEntity oldUser = existing.getUser();
            UserEntity newUser = vinyl.getUser() != null
                    ? em.find(UserEntity.class, vinyl.getUser().getId())
                    : null;

            if (oldUser != null && !oldUser.equals(newUser)) {
                oldUser.getRecords().remove(existing);
            }
            if (newUser != null && !newUser.getRecords().contains(existing)) {
                newUser.getRecords().add(existing);
            }
            vinyl.setUser(newUser);
        }

        em.merge(vinyl);
        em.getTransaction().commit();
    }

    public void delete(VinylId id) {
        em.getTransaction().begin();

        VinylEntity vinyl = em.find(VinylEntity.class, id);
        if (vinyl != null) {
            if (vinyl.getArtist() != null) {
                vinyl.getArtist().getRecords().remove(vinyl);
                vinyl.setArtist(null);
            }
            if (vinyl.getUser() != null) {
                vinyl.getUser().getRecords().remove(vinyl);
                vinyl.setUser(null);
            }
            em.remove(vinyl);
        }

        em.getTransaction().commit();
    }
}