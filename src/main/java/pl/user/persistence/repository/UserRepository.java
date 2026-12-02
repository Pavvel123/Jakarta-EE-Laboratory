package pl.user.persistence.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import pl.user.persistence.entity.UserEntity;
import pl.user.persistence.id.UserId;
import pl.user.persistence.entity.UserEntity_;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class UserRepository {

    @Inject
    private EntityManager em;

    public void save(UserEntity user) {
        em.getTransaction().begin();
        em.persist(user);
        em.getTransaction().commit();
    }

    public Optional<UserEntity> findById(UserId id) {
        return Optional.ofNullable(em.find(UserEntity.class, id));
    }

    public Optional<UserEntity> findByUsername(String username) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<UserEntity> cq = cb.createQuery(UserEntity.class);
        Root<UserEntity> root = cq.from(UserEntity.class);
        cq.select(root).where(cb.equal(root.get(UserEntity_.username), username));
        return em.createQuery(cq).getResultStream().findFirst();
    }

    public List<UserEntity> findAll() {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<UserEntity> cq = cb.createQuery(UserEntity.class);
        Root<UserEntity> root = cq.from(UserEntity.class);
        cq.select(root);
        return em.createQuery(cq).getResultList();
    }

    public List<String> findAllUsernames() {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<String> cq = cb.createQuery(String.class);
        Root<UserEntity> root = cq.from(UserEntity.class);
        cq.select(root.get(UserEntity_.username))
                .orderBy(cb.asc(root.get(UserEntity_.username)));
        return em.createQuery(cq).getResultList();
    }
}