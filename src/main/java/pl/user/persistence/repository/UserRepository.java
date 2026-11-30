package pl.user.persistence.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import pl.user.persistence.entity.UserEntity;
import pl.user.persistence.id.UserId;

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
    return em.createQuery("SELECT u FROM UserEntity u WHERE u.username = :username", UserEntity.class)
             .setParameter("username", username)
             .getResultStream()
             .findFirst();
}

    public List<UserEntity> findAll() {
        return em.createQuery("SELECT u FROM UserEntity u", UserEntity.class).getResultList();
    }

    public List<String> findAllUsernames() {
        return em.createQuery("SELECT u.username FROM UserEntity u ORDER BY u.username", String.class)
                .getResultList();
    }
}