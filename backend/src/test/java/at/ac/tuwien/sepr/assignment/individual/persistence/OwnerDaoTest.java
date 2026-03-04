package at.ac.tuwien.sepr.assignment.individual.persistence;

import at.ac.tuwien.sepr.assignment.individual.TestBase;
import at.ac.tuwien.sepr.assignment.individual.dto.OwnerSearchDto;
import at.ac.tuwien.sepr.assignment.individual.entity.Owner;
import at.ac.tuwien.sepr.assignment.individual.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Collection;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;


/**
 * Integration test class for the Owner Data Access Object (DAO) layer (Persistence layer).
 * This class ensures that the persistence operations (e.g., create, read/find/search, delete) for Owner entities
 * are correctly implemented according to the required functionality and DAO pattern.
 *
 * <p></p>
 * The test setup uses the {@link org.springframework.boot.test.context.SpringBootTest} annotation
 * to load the necessary components and configuration from the Spring application context.
 *
 * <p></p>
 * The execution environment is configured via active profiles:
 * <ul>
 *   <li>**"test"**: This profile guarantees that the test runs against a dedicated, isolated database instance,
 *       preventing any access to or interference with the production database.</li>
 *   <li>**"datagen"**: This profile ensures that the database is populated with a predefined and consistent set of demo data
 *       (at least 10 entries per domain object) before the test run starts.
 *       This guarantees a known starting state for test isolation.</li>
 * </ul>
 *
 * <p></p>
 * As required for the Persistence layer, this class must contain at least four tests, including
 * positive tests (Normalfall) and negative tests (Fehlerfall).
 * At least one positive test must verify a writing operation.
 */


@ActiveProfiles({"test", "datagen"})
@SpringBootTest
public class OwnerDaoTest extends TestBase {

  @Autowired
  OwnerDao ownerDao;

  // Tests for getById

  /**
   *   Tests if {@link OwnerDao#getById(long)} returns the correct owner
   *   when given an ID of an existing owner.
   *
   *   @throws NotFoundException if the owner, unexpectedly, is not found.
   */

  @Test
  public void getById_existingOwner_returnsCorrectOwner() throws NotFoundException {
    // positive Test - uses Marti (ID -1) from insertData.sql
    Owner marti = ownerDao.getById(-1L);
    assertNotNull(marti);
    assertEquals(-1L, marti.id());
    assertEquals("Marti", marti.firstName());
    assertEquals("G", marti.lastName());
    assertEquals("marti.g@gmail.com", marti.email());
  }

  /**
   * Tests if {@link OwnerDao#getById(long)} throws a {@link NotFoundException}
   * when called with an ID that does not exist in the database.
   */
  @Test
  public void getById_nonExistingOwner_throwsNotFoundException() {
    // negative Test
    long nonExistingId = 9999L;
    assertThrows(NotFoundException.class, () -> {
      ownerDao.getById(nonExistingId);
    });
  }

  //  Tests for create

  /**
   * Tests if {@link OwnerDao#create(Owner)} successfully stores a new owner
   * in the database and returns the new entity with a generated ID.
   * Also verifies that the created owner can be fetched again.
   *
   * @throws NotFoundException if the verification fetch (getById) fails.
   */

  @Test
  public void create_newOwner_storesOwnerAndReturnsWithId() throws NotFoundException {
    // positive Test
    Owner ownerToCreate = new Owner(null, "John", "Doe", "john.doe@example.com");
    Owner createdOwner = ownerDao.create(ownerToCreate);

    assertNotNull(createdOwner);
    assertThat(createdOwner.id()).isPositive();
    assertEquals("John", createdOwner.firstName());

    // check Persistenz
    Owner fetchedOwner = ownerDao.getById(createdOwner.id());
    assertThat(fetchedOwner).isEqualTo(createdOwner);
  }

  //  Tests for getAllById

  /**
   * Tests if {@link OwnerDao} returns the correct collection
   * of owners when given a set of existing IDs.
   */

  @Test
  public void getAllById_existingIds_returnsMatchingOwners() {
    // Positiver Test - Verwendet Marti (-1) und Sarah (-2) aus insertData.sql
    Collection<Owner> owners = ownerDao.getAllById(Set.of(-1L, -2L));

    assertThat(owners).hasSize(2);
    assertThat(owners)
        .extracting(Owner::id, Owner::firstName)
        .containsExactlyInAnyOrder(
            tuple(-1L, "Marti"),
            tuple(-2L, "Sarah")
        );
  }

  /**
   * Tests if {@link OwnerDao} follows a "best effort" approach,
   * returning only the owners that exist and ignoring any non-existing IDs,
   * without throwing an exception.
   */

  @Test
  public void getAllById_someNonExistingIds_returnsOnlyExistingOwners() {
    // positive Test (Best Effort)
    long nonExistingId = 9998L;
    Collection<Owner> owners = ownerDao.getAllById(Set.of(-1L, nonExistingId)); // Marti (-1) existiert
    assertThat(owners).hasSize(1);
    assertThat(owners.iterator().next().id()).isEqualTo(-1L);
  }

  //  Tests for search

  /**
   * Tests if {@link OwnerDao#search(OwnerSearchDto)} returns the correct owners
   * that match a given name fragment (in first or last name) and respects the
   * specified limit. Also verifies the expected sorting order.
   */

  @Test
  public void search_byNameFragmentAndLimit_returnsMatchingOwners() {
    // positive Test
    // insertData.sql has:
    // -10 Andreas Gabalier
    // -9 Victor Gernot
    // -8 Klaus Eckel
    // -7 Michael Niavarani
    // -6 Horst Lichter
    // -5 Hafti H
    // -4 Tamara T
    // -3 Lara L
    // -2 Sarah S
    // -1 Marti G
    //
    // test creates 2 new ones (positive IDs):
    Owner john = ownerDao.create(new Owner(null, "John", "Martin", "jm@test.com")); // Enthält "Mar"
    Owner martha = ownerDao.create(new Owner(null, "Martha", "Stewart", "ms@test.com")); // Enthält "Mar"

    // search for "Mar" with Limit 2
    OwnerSearchDto searchParams = new OwnerSearchDto("Mar", 2);
    Collection<Owner> results = ownerDao.search(searchParams);

    //the DOA sorts by ID so the first 2 hits should be for "Mar"
    // -4 Tamara
    // -1 Marti
    assertThat(results).hasSize(2);
    assertThat(results)
        .extracting(Owner::id, Owner::firstName)
        .containsExactly(// Reihenfolge ist wichtig
            tuple(-4L, "Tamara"),
            tuple(-1L, "Marti")
        );

    // search nach "ti G" (part of Marti G)
    searchParams = new OwnerSearchDto("ti G", 5);
    results = ownerDao.search(searchParams);
    assertThat(results).hasSize(1);
    assertThat(results.iterator().next().id()).isEqualTo(-1L);
  }

  /**
   * Tests if {@link OwnerDao#search(OwnerSearchDto)} returns all owners
   * within the specified limit when the search name is {@code null} or empty.
   */

  @Test
  public void search_emptyName_returnsAllWithinLimit() {
    // postive Test
    // insertData.sql adds 10 Owner hinzu (ID -10 bis -1)
    // Test adds 2 more Owners (positive IDs)
    Owner john = ownerDao.create(new Owner(null, "John", "Martin", "jm@test.com"));
    Owner martha = ownerDao.create(new Owner(null, "Martha", "Stewart", "ms@test.com"));
    // totaling to: 12 Owner

    // search without name, Limit 2
    OwnerSearchDto searchParams = new OwnerSearchDto(null, 2);
    Collection<Owner> results = ownerDao.search(searchParams);

    assertThat(results).hasSize(2);
    assertThat(results)
        .extracting(Owner::id, Owner::firstName)
        .containsExactly(
            tuple(-10L, "Andreas"),
            tuple(-9L, "Victor")
        );

    //search with empty name
    searchParams = new OwnerSearchDto("", 100);
    results = ownerDao.search(searchParams);

    //  ASSERTION: has to return all 12
    assertThat(results).hasSize(12);
    assertThat(results)
        .extracting(Owner::firstName)
        .contains("Marti", "Andreas", "John", "Martha");
  }
}