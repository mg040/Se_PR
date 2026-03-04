package at.ac.tuwien.sepr.assignment.individual.dto;
import java.time.LocalDate;


/**
 * A simple DTO to represent a parent horse (mother or father)
 * in other DTOs, like HorseDetailDto.
 */

public record HorseParentDto(

    long id,
    String name,
    LocalDate dateOfBirth
) {
}
