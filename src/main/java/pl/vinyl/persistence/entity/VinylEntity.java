package pl.vinyl.persistence.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;
import pl.artist.persistence.entity.ArtistEntity;
import pl.user.persistence.entity.UserEntity;
import pl.vinyl.domain.validation.ValidReleaseYear;
import pl.vinyl.persistence.enumeration.VinylCondition;
import pl.vinyl.persistence.id.VinylId;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class VinylEntity implements Serializable {

    @EmbeddedId
    @EqualsAndHashCode.Include
    private VinylId id;

    @NotBlank(message = "{vinyl.validation.title.notBlank}")
    @Size(min = 2, max = 100, message = "{vinyl.validation.title.size}")
    private String title;

    @NotNull(message = "{vinyl.validation.releaseYear.notNull}")
    @ValidReleaseYear
    private LocalDate releaseDate;

    @NotNull(message = "{vinyl.validation.price.notNull}")
    @Positive(message = "{vinyl.validation.price.min}")
    private Double price;

    @Enumerated(EnumType.STRING)
    private VinylCondition condition;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "artist_id", referencedColumnName = "id")
    private ArtistEntity artist;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private UserEntity user;

    @Version
    @Column(name = "version")
    private Long version;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        this.createdAt = now;
        this.updatedAt = now;
    }
    
    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public VinylEntity(VinylId id,
            String title,
            LocalDate releaseDate,
            double price,
            VinylCondition condition,
            ArtistEntity artist,
            UserEntity user) {
        this.id = id;
        this.title = title;
        this.releaseDate = releaseDate;
        this.price = price;
        this.condition = condition;
        this.artist = artist;
        this.user = user;
    }
}