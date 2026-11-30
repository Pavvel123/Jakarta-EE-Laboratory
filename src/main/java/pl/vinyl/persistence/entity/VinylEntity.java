package pl.vinyl.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import pl.artist.persistence.entity.ArtistEntity;
import pl.user.persistence.entity.UserEntity;
import pl.vinyl.persistence.enumeration.VinylCondition;
import pl.vinyl.persistence.id.VinylId;

import java.io.Serializable;
import java.time.LocalDate;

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

    private String title;
    private LocalDate releaseDate;
    private Double price;

    @Enumerated(EnumType.STRING)
    private VinylCondition condition;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "artist_id", referencedColumnName = "id")
    private ArtistEntity artist;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private UserEntity user;
}