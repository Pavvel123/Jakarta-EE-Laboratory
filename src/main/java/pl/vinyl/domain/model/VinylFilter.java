package pl.vinyl.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pl.vinyl.persistence.enumeration.VinylCondition;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VinylFilter implements Serializable {

    private String title;
    private LocalDate releaseDate;
    private Double price;
    private VinylCondition condition;
    private Long version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}