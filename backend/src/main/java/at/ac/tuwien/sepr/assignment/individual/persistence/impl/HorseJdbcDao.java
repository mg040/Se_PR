

package at.ac.tuwien.sepr.assignment.individual.persistence.impl;

import java.util.HashMap;

import at.ac.tuwien.sepr.assignment.individual.dto.HorseCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseSearchDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseUpdateDto;
import at.ac.tuwien.sepr.assignment.individual.entity.Horse;
import at.ac.tuwien.sepr.assignment.individual.exception.FatalException;
import at.ac.tuwien.sepr.assignment.individual.exception.NotFoundException;
import at.ac.tuwien.sepr.assignment.individual.persistence.HorseDao;
import at.ac.tuwien.sepr.assignment.individual.type.Sex;

import java.lang.invoke.MethodHandles;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

/**
 * Data Access Object (DAO) implementation for the Horse entity using JDBC (or a suitable framework like Spring JDBC Template).
 * This class handles all required persistence operations (CRUD and search) for horses.
 * It strictly adheres to the DAO Pattern, separating the persistence logic from the business logic layer (Service Layer)
 * through the implementation of the HorseDao interface.
 *
 * <p></p>
 * All SQL statements executed within this class must be implemented as Prepared Statements
 * to ensure security and prevent SQL injection vulnerabilities !!!!!!!!!!
 */

@Repository
public class HorseJdbcDao implements HorseDao {
  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  private static final String TABLE_NAME = "horse";
  private final JdbcClient jdbcClient;

  // SQL getById, getAll used for (US 5 und US 6)
  private static final String SQL_SELECT_BY_ID = "SELECT * FROM " + TABLE_NAME + " WHERE id = :id";
  private static final String SQL_SELECT_ALL = "SELECT * FROM " + TABLE_NAME; // <-- Wieder hinzugefügt

  // SQL for create (US 1 and 4)
  private static final String SQL_INSERT = """
      INSERT INTO horse (name, description, date_of_birth, sex, owner_id, mother_id, father_id)
      VALUES (:name, :description, :date_of_birth, :sex, :owner_id, :mother_id, :father_id)
      """;

  // SQL for update (US 2 und 4)
  private static final String SQL_UPDATE = """
      UPDATE horse
      SET name = :name,
          description = :description,
          date_of_birth = :date_of_birth,
          sex = :sex,
          owner_id = :owner_id,
          mother_id = :mother_id,
          father_id = :father_id
      WHERE id = :id
      """;

  public HorseJdbcDao(JdbcClient jdbcClient) {
    this.jdbcClient = jdbcClient;
  }

  /**
   * grabs all horses from the database
   */
  @Override
  public List<Horse> getAll() {
    LOG.trace("getAll()");
    return jdbcClient
        .sql(SQL_SELECT_ALL)
        .query(this::mapRow) // Verwendet jetzt die neue mapRow-Methode
        .list();
  }

  /**
   * Retrieves the complete detailed data for a specific horse by its unique identifier (US 5).
   * This method is necessary to display all captured information in the detail view (US 5, TS 17).
   *
   * @param id The unique database identifier of the horse.
   * @return The complete Horse entity object.
   * @throws NotFoundException If no horse with the specified ID exists in the database. This maps to the HTTP status 404 (TS 50).
   */
  @Override
  public Horse getById(long id) throws NotFoundException {
    LOG.trace("getById({})", id);
    return jdbcClient
        .sql(SQL_SELECT_BY_ID)
        .param("id", id)
        .query(this::mapRow)
        .optional()
        .orElseThrow(() -> new NotFoundException("no horse found"));
  }

  /**
   * Searches and retrieves a list of horses based on combined filtering criteria (US 6).
   * The search must be performed efficiently within the database (TS 25, TS 46).
   * Supported search criteria include Name, Description, Date of Birth (older than date), Gender, and Owner (US 6, TS 18).
   *
   * @return A list of Horse entities that satisfy all provided criteria. Returns an empty list if no matches are found.
   */


  @Override
  public List<Horse> search(HorseSearchDto searchParameters) {
    LOG.trace("search({})", searchParameters);

    // if there is no search all horses get called
    if (searchParameters == null
        ||
        (searchParameters.name() == null && searchParameters.description() == null
            &&
            searchParameters.bornBefore() == null && searchParameters.sex() == null
            &&
            searchParameters.ownerName() == null)) {
      return getAll();
    }

    // build query
    var query = new StringBuilder("SELECT h.* FROM horse h LEFT JOIN owner o ON h.owner_id = o.id WHERE 1=1");
    var params = new HashMap<String, Object>();

    if (searchParameters.name() != null && !searchParameters.name().isBlank()) {
      query.append(" AND UPPER(h.name) LIKE UPPER(:name)");
      params.put("name", "%" + searchParameters.name() + "%");
    }
    if (searchParameters.description() != null && !searchParameters.description().isBlank()) {
      query.append(" AND UPPER(h.description) LIKE UPPER(:description)");
      params.put("description", "%" + searchParameters.description() + "%");
    }
    if (searchParameters.bornBefore() != null) {
      query.append(" AND h.date_of_birth < :bornBefore");
      params.put("bornBefore", searchParameters.bornBefore());
    }
    if (searchParameters.sex() != null) {
      query.append(" AND h.sex = :sex");
      params.put("sex", searchParameters.sex().toString());
    }
    if (searchParameters.ownerName() != null && !searchParameters.ownerName().isBlank()) {
      query.append(" AND (UPPER(o.first_name) LIKE UPPER(:ownerName) OR UPPER(o.last_name) LIKE UPPER(:ownerName))");
      params.put("ownerName", "%" + searchParameters.ownerName() + "%");
    }

    int limit = (searchParameters.limit() != null && searchParameters.limit() > 0)
        ? searchParameters.limit()
        : 100;
    query.append(" LIMIT ").append(limit);

    LOG.debug("Final SQL Query: {}", query.toString());
    LOG.debug("Parameters: {}", params);

    return jdbcClient.sql(query.toString())
        .params(params)
        .query(this::mapRow)
        .list();
  }


  /**
   * Persists a new horse entity in the relational database (US 1).
   *
   * @param horse The Horse entity object containing the required data (Name, Date of Birth, Gender, etc.) (US 1).
   *              This entity should not contain a pre-assigned ID.
   * @return The persisted Horse entity, including the newly generated primary key/ID, which must be created by the database (TS 29, TS 56).
   * @throws FatalException if there is an Issue with ID creation or fetching the horse
   */
  @Override
  public Horse create(HorseCreateDto horse) {
    LOG.trace("create({})", horse);
    KeyHolder keyHolder = new GeneratedKeyHolder();

    jdbcClient
        .sql(SQL_INSERT)
        .param("name", horse.name())
        .param("description", horse.description())
        .param("date_of_birth", horse.dateOfBirth())
        .param("sex", horse.sex().toString())
        .param("owner_id", horse.ownerId())
        .param("mother_id", horse.motherId())
        .param("father_id", horse.fatherId())
        .update(keyHolder, "id");

    Long id = keyHolder.getKeyAs(Long.class);
    if (id == null) {
      throw new FatalException("could not resolve ID for new horse");
    }

    try {
      return getById(id);
    } catch (NotFoundException e) {
      throw new FatalException("could not fetch new horse", e);
    }
  }

  /**
   * Updates all modifiable attributes of an existing horse entity in the database (US 2).
   * This operation covers changing details, including parents (US 4).
   *
   * @param horse The horse object containing the updated data, including the necessary ID to identify the record.
   * @return The updated horse entity as stored in the database.
   * @throws NotFoundException If the horse identified by the ID does not exist, indicating that the resource cannot be found for update (TS 50).
   */
  @Override
  public Horse update(HorseUpdateDto horse) throws NotFoundException {
    LOG.trace("update({})", horse);
    int updated = jdbcClient
        .sql(SQL_UPDATE)
        .param("id", horse.id())
        .param("name", horse.name())
        .param("description", horse.description())
        .param("date_of_birth", horse.dateOfBirth())
        .param("sex", horse.sex().toString())
        .param("owner_id", horse.ownerId())
        .param("mother_id", horse.motherId())
        .param("father_id", horse.fatherId())
        .update();

    if (updated == 0) {
      throw new NotFoundException(
          "could not update horse because does not exist"
      );
    }

    return getById(horse.id());
  }

  /**
   * Permanently deletes a horse entity from the database using its ID (US 3).
   * When deleting, all existing relationships involving this horse (e.g., if it is a parent of another horse)
   * must also be removed or appropriately handled (e.g., setting foreign key references to NULL), without affecting other entities (US 3, TS 15).
   *
   * @param id The ID of the horse to be removed.
   * @throws NotFoundException If the horse with the given ID does not exist.
   */
  @Override
  public void delete(long id) throws NotFoundException {
    LOG.trace("delete({})", id);

    jdbcClient.sql("UPDATE " + TABLE_NAME + " SET mother_id = NULL WHERE mother_id = :id")
        .param("id", id).update();
    jdbcClient.sql("UPDATE " + TABLE_NAME + " SET father_id = NULL WHERE father_id = :id")
        .param("id", id).update();

    int deletedRows = jdbcClient.sql("DELETE FROM " + TABLE_NAME + " WHERE id = :id")
        .param("id", id)
        .update();

    if (deletedRows == 0) {
      throw new NotFoundException("no existing horse with this ID");
    }
  }


  /**
   *  for testing purposes Class not even pushed to git so local testing
   */
  //töte die Hafemopets
  public void deleteAllUserHorses() {
    LOG.trace("deleteAllUserHorses()");

    //  Entferne ALLE Eltern-Verknüpfungen von Pferden mit ID > 0
    final String SQL_REMOVE_MOTHER_REFS = "UPDATE " + TABLE_NAME + " SET mother_id = NULL WHERE mother_id > 0";
    final String SQL_REMOVE_FATHER_REFS = "UPDATE " + TABLE_NAME + " SET father_id = NULL WHERE father_id > 0";

    int mothersUpdated = jdbcClient.sql(SQL_REMOVE_MOTHER_REFS).update();
    int fathersUpdated = jdbcClient.sql(SQL_REMOVE_FATHER_REFS).update();
    LOG.debug("Removed {} mother and {} father references.", mothersUpdated, fathersUpdated);

    //  Lösche jetzt die Pferde selbst
    final String SQL_DELETE = "DELETE FROM " + TABLE_NAME + " WHERE id > 0"; // nur positive IDs löschen
    int deleted = jdbcClient.sql(SQL_DELETE).update();

    LOG.info("Deleted {} user-created horses after clearing parent references.", deleted);
  }

  /**
   * maps a row for the ResultSet to a horse-Entity,
   * reads all field and get their parents ID
   */
  private Horse mapRow(ResultSet result, int rownum) throws SQLException {
    return new Horse(
        result.getLong("id"),
        result.getString("name"),
        result.getString("description"),
        result.getDate("date_of_birth").toLocalDate(),
        Sex.valueOf(result.getString("sex")),
        result.getObject("owner_id", Long.class),
        result.getObject("mother_id", Long.class),
        result.getObject("father_id", Long.class)
    );
  }
}

