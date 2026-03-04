package at.ac.tuwien.sepr.assignment.individual.service;

import at.ac.tuwien.sepr.assignment.individual.TestBase;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseDetailDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseListDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseSearchDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseUpdateDto;
import at.ac.tuwien.sepr.assignment.individual.exception.ConflictException;
import at.ac.tuwien.sepr.assignment.individual.exception.NotFoundException;
import at.ac.tuwien.sepr.assignment.individual.exception.ValidationException;
import at.ac.tuwien.sepr.assignment.individual.type.Sex;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
// import org.springframework.transaction.annotation.Transactional; not sure about this

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Integration test class for the HorseService layer, responsible for testing the core business logic related to horses.
 * This class uses the {@link org.springframework.boot.test.context.SpringBootTest} annotation to load the full

 * application context, ensuring that interactions between the Service,
 Persistence (DAO), and other components (Mapper, Validator) are
 correctly handled.
 * The active profiles "test" and "datagen" are used to establish a consistent testing environment.
 * <ul>
 * <li>The **"test"** profile guarantees that testing occurs against a separate, isolated database instance,
 * preventing interference with production data.</li>

 * <li>The **"datagen"** profile ensures that the database is
 populated with a predefined set of representative demo data
 * before each test run, allowing the execution of robust tests.</li>
 * </ul>
 *
 * <p></p>
 * Tests within this class ensure that the Horse Service correctly implements all required User Stories
 * by checking both positive (normal case) and negative (error case) scenarios.
 */


@ActiveProfiles({"test", "datagen"})
@SpringBootTest
// @Transactional rm
public class HorseServiceTest extends TestBase {


  @Autowired
  HorseService horseService;

  //  Test for search / allHorses

  @Test
  public void search_withoutParams_returnsAllHorses() {
    // postive test(read)
    List<HorseListDto> horses = horseService.allHorses().toList();

    assertThat(horses).hasSize(11);

    // check if Wendy is inserted in DB
    assertThat(horses)
        .extracting(HorseListDto::id, HorseListDto::name, HorseListDto::sex)
        .contains(tuple(-1L, "Wendy", Sex.FEMALE));
  }

  /**
   * Tests if {@link HorseService#allHorses()} successfully retrieves all horses
   * when no search parameters are provided. Relies on datagen for existing data.
   */

  @Test
  public void search_byNameFragment_returnsMatchingHorse() {
    // postive Test (read)
    //should only find sabrina
    HorseSearchDto searchParams = new HorseSearchDto("brina", null, null, null, null, 10);
    List<HorseListDto> results = horseService.search(searchParams).toList();

    assertThat(results).hasSize(1);
    assertThat(results.getFirst().id()).isEqualTo(-2L);
  }

  //  Test für getById

  /**
   * Tests if {@link HorseService#search(HorseSearchDto)} correctly filters horses
   * based on a name fragment.
   */

  @Test
  public void getById_existingHorseWithOwner_returnsDetailDto() throws NotFoundException {
    // postive test for sabrina
    HorseDetailDto sabrina = horseService.getById(-2L);
    assertNotNull(sabrina);
    assertEquals(-2L, sabrina.id());
    assertEquals("Sabrina", sabrina.name());
    assertEquals(Sex.FEMALE, sabrina.sex());

    // check marti
    assertNotNull(sabrina.owner());
    assertEquals(-1L, sabrina.owner().id());
    assertEquals("Marti", sabrina.owner().firstName());

    assertNull(sabrina.mother());
    assertNull(sabrina.father());
  }

  /**
   * Tests if {@link HorseService#getById(long)} returns the correct details
   * for an existing horse, including its associated parent (mother and father) details.
   *
   * @throws NotFoundException if the horse is, unexpectedly, not found.
   */

  @Test
  public void getById_existingHorseWithParents_returnsDetailDtoWithParents() throws NotFoundException {
    // postive test
    HorseDetailDto mediumHorse = horseService.getById(-10L);
    assertNotNull(mediumHorse);
    assertEquals(-10L, mediumHorse.id());

    // check parents
    assertNotNull(mediumHorse.mother());
    assertEquals(-1L, mediumHorse.mother().id());
    assertEquals("Wendy", mediumHorse.mother().name());
    assertNotNull(mediumHorse.father());
    assertEquals(-8L, mediumHorse.father().id());
    assertEquals("Giant", mediumHorse.father().name());
  }

  /**
   * Tests if {@link HorseService#getById(long)} throws a {@link NotFoundException}
   * when called with a non-existent horse ID.
   */
  @Test
  public void getById_nonExistingHorse_throwsNotFoundException() {
    // negative Test
    long nonExistingId = 9999L;
    assertThrows(NotFoundException.class, () -> {
      horseService.getById(nonExistingId);
    });
  }

  // test for create

  /**
   * Tests if {@link HorseService#create(HorseCreateDto)} successfully creates a new horse
   * with valid data (including owner and parents) and returns the corresponding detail DTO.
   * Verifies persistence by fetching the new horse.
   *
   * @throws ValidationException if the creation DTO is invalid.
   * @throws ConflictException if a data conflict occurs during creation.
   * @throws NotFoundException if the specified owner or parents are not found.
   */

  @Test

  public void create_validHorseWithParents_returnsDetailDto() throws
      ValidationException, ConflictException, NotFoundException {
    // positive Test for writing

    HorseCreateDto newHorseDto = new HorseCreateDto(
        "Pegasus", "Winged horse", LocalDate.of(2023, 1, 1), Sex.MALE,
        -1L, // owner: Marti
        -1L, // mother: Wendy (FEMALE)
        -8L  // father: Giant Horse (MALE)
    );
    HorseDetailDto createdHorse = horseService.create(newHorseDto);

    assertNotNull(createdHorse);
    assertThat(createdHorse.id()).isPositive();
    assertEquals("Pegasus", createdHorse.name());

    // check persistance layer
    HorseDetailDto fetchedHorse = horseService.getById(createdHorse.id());
    assertEquals("Pegasus", fetchedHorse.name());
    assertEquals(-1L, fetchedHorse.owner().id());
    assertEquals(-1L, fetchedHorse.mother().id());
    assertEquals(-8L, fetchedHorse.father().id());
  }

  /**
   * Tests if {@link HorseService#create(HorseCreateDto)} throws a {@link ValidationException}
   * when attempting to create a horse with invalid data (e.g., a missing name).
   */
  @Test
  public void create_invalidHorseMissingName_throwsValidationException() {
    // negative Test
    HorseCreateDto invalidDto = new HorseCreateDto(
        null, "No name", LocalDate.now(), Sex.FEMALE, null, null, null);
    assertThrows(ValidationException.class, () -> {
      horseService.create(invalidDto);
    });
  }


  /**
   * Tests if {@link HorseService#create(HorseCreateDto)} throws a {@link ValidationException}
   * when attempting to create a horse where the parent's sex is incorrect
   * (e.g., assigning a female horse as the father).
   */
  @Test
  public void create_invalidHorseWrongParentSex_throwsValidationException() {
    //negative Parent Sex test
    HorseCreateDto invalidDto = new HorseCreateDto(
        "Wrong Father", "Test", LocalDate.now(), Sex.MALE, null, null, -1L);

    ValidationException e = assertThrows(ValidationException.class, () -> {
      horseService.create(invalidDto);
    });
    assertThat(e.errors()).contains("the father horse is not male");
  }

  // Test für update

  /**
   * Tests if {@link HorseService#update(HorseUpdateDto)} successfully updates an existing horse
   * with valid data and returns the updated detail DTO.
   * Verifies persistence by fetching the horse again.
   *
   * @throws ValidationException if the update DTO is invalid.
   * @throws ConflictException if a data conflict occurs during the update.
   * @throws NotFoundException if the horse, owner, or parents are not found.
   */

  @Test
  public void update_validUpdate_returnsUpdatedDetailDto() throws ValidationException, ConflictException, NotFoundException {
    // postive test write
    long wendyId = -1L;
    HorseUpdateDto updateDto = new HorseUpdateDto(
        wendyId, "Wendy Updated", "New Desc", LocalDate.of(2012, 12, 12), Sex.FEMALE,
        -1L, // new owner marti
        null, null // Eparents stay null
    );

    HorseDetailDto updatedHorse = horseService.update(updateDto);

    // check persistance layer
    HorseDetailDto reFetchedHorse = horseService.getById(wendyId);
    assertEquals("Wendy Updated", reFetchedHorse.name());
    assertEquals("New Desc", reFetchedHorse.description());
    assertNotNull(reFetchedHorse.owner());
    assertEquals(-1L, reFetchedHorse.owner().id());
  }


  /**
   * Tests if {@link HorseService#update(HorseUpdateDto)} throws a {@link NotFoundException}
   * when attempting to update a horse that does not exist.
   */
  @Test
  public void update_nonExistingHorse_throwsNotFoundException() {
    // Nnegative test
    long nonExistingId = 9999L;
    HorseUpdateDto updateDto = new HorseUpdateDto(
        nonExistingId, "Ghost Update", null, LocalDate.now(), Sex.MALE, null, null, null);
    assertThrows(NotFoundException.class, () -> {
      horseService.update(updateDto);
    });
  }

  //Test für delete


  /**
   * Tests if {@link HorseService#delete(long)} successfully deletes an existing horse.
   * Verifies deletion by attempting to fetch the horse afterward,
   * which should result in a {@link NotFoundException}.
   *
   * @throws NotFoundException if the horse to delete is not found (or if the verification fetch fails).
   */

  @Test
  public void delete_existingHorse_deletesHorse() throws NotFoundException {
    // Positiver Test

    long idToDelete = -9L;
    assertDoesNotThrow(() -> horseService.getById(idToDelete)); // Prüfen ob da
    horseService.delete(idToDelete); // Löschen
    assertThrows(NotFoundException.class, () -> horseService.getById(idToDelete)); // Prüfen ob weg
  }


  /**
   * Tests if {@link HorseService#delete(long)} throws a {@link NotFoundException}
   * when attempting to delete a horse that does not exist.
   */
  @Test
  public void delete_nonExistingHorse_throwsNotFoundException() {
    // negative Test
    long nonExistingId = 9999L;
    assertThrows(NotFoundException.class, () -> {
      horseService.delete(nonExistingId);
    });
  }
}