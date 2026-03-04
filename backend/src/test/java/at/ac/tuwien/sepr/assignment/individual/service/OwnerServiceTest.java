package at.ac.tuwien.sepr.assignment.individual.service;

import at.ac.tuwien.sepr.assignment.individual.TestBase;
import at.ac.tuwien.sepr.assignment.individual.dto.OwnerCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.OwnerDto;
import at.ac.tuwien.sepr.assignment.individual.dto.OwnerSearchDto;
import at.ac.tuwien.sepr.assignment.individual.exception.NotFoundException;
import at.ac.tuwien.sepr.assignment.individual.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Integration test for {@link OwnerService}.
 * Uses {@link TestBase} for data setup (@BeforeEach) and cleanup (@AfterEach).
 * No @Transactional is used, relying on manual cleanup via TestBase.
 */
@ActiveProfiles({"test", "datagen"})
@SpringBootTest
public class OwnerServiceTest extends TestBase {

  @Autowired
  OwnerService ownerService;

  //  Tests for getById

  /**
   * Tests if {@link OwnerService#getById(long)} returns the correct owner DTO
   * when given an ID of an existing owner.
   *
   * @throws NotFoundException if the owner is, unexpectedly, not found.
   */

  @Test
  public void getById_existingOwner_returnsCorrectDto() throws NotFoundException {
    // Positiver Test (Lesen) - Verwendet Marti (ID -1) aus datagen
    OwnerDto marti = ownerService.getById(-1L);
    assertNotNull(marti);
    assertEquals(-1L, marti.id());
    assertEquals("Marti", marti.firstName());
  }

  /**
   * Tests if {@link OwnerService#getById(long)} throws a {@link NotFoundException}
   * when called with a non-existent owner ID.
   */

  @Test
  public void getById_nonExistingOwner_throwsNotFoundException() {
    // negative Test
    long nonExistingId = 9999L;
    assertThrows(NotFoundException.class, () -> {
      ownerService.getById(nonExistingId);
    });
  }

  //  test for create
  /**
   * Tests if {@link OwnerService#create(OwnerCreateDto)} successfully creates a new owner
   * with valid data and returns the corresponding DTO.
   * Verifies persistence by fetching the new owner.
   *
   * @throws ValidationException if the creation DTO is invalid.
   * @throws NotFoundException if the verification fetch (getById) fails.
   */

  @Test
  public void create_validOwner_storesOwnerAndReturnsDto() throws ValidationException, NotFoundException {
    // positive Test for writing to db
    OwnerCreateDto newOwnerDto = new OwnerCreateDto("Test", "User", "test.user@example.com");
    OwnerDto createdOwner = ownerService.create(newOwnerDto);

    assertNotNull(createdOwner);
    assertThat(createdOwner.id()).isPositive();
    assertEquals("Test", createdOwner.firstName());

    // percistance layer test reload test
    OwnerDto fetchedOwner = ownerService.getById(createdOwner.id());
    assertThat(fetchedOwner).isEqualTo(createdOwner);
  }

  /**
   * Tests if {@link OwnerService#create(OwnerCreateDto)} throws a {@link ValidationException}
   * when attempting to create an owner with invalid data (e.g., a malformed email).
   */

  @Test
  public void create_invalidOwnerEmail_throwsValidationException() {
    // negative test and invalid email
    OwnerCreateDto invalidDto = new OwnerCreateDto("Invalid", "Email", "bad-email");

    ValidationException e = assertThrows(ValidationException.class, () -> {
      ownerService.create(invalidDto);
    });
    assertThat(e.errors()).contains("Email is not valid.");
  }

  // Tests for search (US 8)

  /**
   * Tests if {@link OwnerService#search(OwnerSearchDto)} returns all owners
   * (up to the limit) when no specific search parameters are provided.
   * Relies on datagen for existing data.
   */

  @Test
  public void search_withoutParams_returnsAllOwners() {
    // positve test and add 10
    OwnerSearchDto searchParams = new OwnerSearchDto(null, 100);
    List<OwnerDto> results = ownerService.search(searchParams).toList();

    assertThat(results).hasSize(10);
    assertThat(results)
        .extracting(OwnerDto::id, OwnerDto::firstName)
        .contains(tuple(-10L, "Andreas")); // Prüft einen der 10
  }

  /**
   * Tests if {@link OwnerService#search(OwnerSearchDto)} correctly filters owners
   * based on a name fragment (in first or last name).
   */

  @Test
  public void search_byNameFragment_returnsMatchingOwner() {
    // Positiver Test (Lesen)
    // Sucht nach "Lichter" (Sollte Horst -6 finden)
    OwnerSearchDto searchParams = new OwnerSearchDto("Lichter", 10);
    List<OwnerDto> results = ownerService.search(searchParams).toList();

    assertThat(results).hasSize(1);
    assertThat(results.getFirst().id()).isEqualTo(-6L);
    assertThat(results.getFirst().firstName()).isEqualTo("Horst");
  }

  //      Tests for getAllById

  /**
   * Tests if {@link OwnerService get all ID} returns a map containing
   * all owners corresponding to the provided set of existing IDs.
   *
   * @throws ValidationException if the input set is invalid (not tested here).
   * @throws NotFoundException if any of the requested IDs are not found.
   */
  @Test
  public void getAllById_withExistingIds_returnsMap() throws ValidationException, NotFoundException {
    // positive Test 
    //
    Map<Long, OwnerDto> ownerMap = ownerService.getAllById(Set.of(-1L, -2L));

    assertThat(ownerMap).hasSize(2);
    assertThat(ownerMap.get(-1L).firstName()).isEqualTo("Marti");
    assertThat(ownerMap.get(-2L).firstName()).isEqualTo("Sarah");
  }
}