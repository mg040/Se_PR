package at.ac.tuwien.sepr.assignment.individual.persistence.impl;

import at.ac.tuwien.sepr.assignment.individual.dto.OwnerSearchDto;
import at.ac.tuwien.sepr.assignment.individual.entity.Owner;
import at.ac.tuwien.sepr.assignment.individual.exception.FatalException;
import at.ac.tuwien.sepr.assignment.individual.exception.NotFoundException;
import at.ac.tuwien.sepr.assignment.individual.persistence.OwnerDao;

import java.lang.invoke.MethodHandles;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

/**
 * JDBC implementation of {@link OwnerDao} for interacting with the database.
 */
@Repository
public class OwnerJdbcDao implements OwnerDao {
  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
  private static final String TABLE_NAME = "owner";
  private static final String SQL_SELECT_BY_ID =
      "SELECT * FROM " + TABLE_NAME
          + " WHERE id = :id";

  private static final String SQL_SELECT_ALL =
      "SELECT * FROM " + TABLE_NAME
          + " WHERE id IN (:ids)";



  private static final String SQL_SELECT_SEARCH =
      "SELECT * FROM " + TABLE_NAME
          + " WHERE UPPER(first_name || ' ' || last_name) LIKE UPPER('%%' || COALESCE(:name, '') || '%%')";

  private static final String SQL_ORDER_BY_ID = " ORDER BY id"; // for sorting

  private static final String SQL_SELECT_SEARCH_LIMIT_CLAUSE = " LIMIT :limit";


  private final JdbcClient jdbcClient;

  @Autowired
  public OwnerJdbcDao(JdbcClient jdbcClient) {
    this.jdbcClient = jdbcClient;
  }

  @Override
  public Owner getById(long id) throws NotFoundException {
    LOG.trace("getById({})", id);
    List<Owner> owners = jdbcClient
        .sql(SQL_SELECT_BY_ID)
        .param("id", id)
        .query(this::mapRow)
        .list();
    if (owners.isEmpty()) {
      throw new NotFoundException("Owner with ID %d not found".formatted(id));
    }
    if (owners.size() > 1) {
      throw new FatalException("Found more than one owner with ID %d".formatted(id));
    }
    return owners.getFirst();
  }


  @Override
  public Collection<Owner> getAllById(Collection<Long> ids) {
    LOG.trace("getAllById({})", ids);
    return jdbcClient
        .sql(SQL_SELECT_ALL)
        .param("ids", ids)
        .query(this::mapRow)
        .list();
  }


  @Override
  public Collection<Owner> search(OwnerSearchDto searchParameters) {
    LOG.trace("search({})", searchParameters);
    //start the querey
    var queryBuilder = new StringBuilder(SQL_SELECT_SEARCH);

    Map<String, Object> params = new HashMap<>();
    params.put("name", searchParameters.name());

    // ad the ORDER BY id for consistency
    queryBuilder.append(SQL_ORDER_BY_ID);

    // add limiter if needed
    var maxAmount = searchParameters.maxAmount();
    if (maxAmount != null) {
      queryBuilder.append(SQL_SELECT_SEARCH_LIMIT_CLAUSE);
      params.put("limit", maxAmount);
    }

    String finalQuery = queryBuilder.toString();
    LOG.debug("Executing search query: {}", finalQuery);
    LOG.debug("With parameters: {}", params);

    return jdbcClient
        .sql(finalQuery)
        .params(params)
        .query(this::mapRow)
        .list();
  }

  private Owner mapRow(ResultSet resultSet, int i) throws SQLException {
    return new Owner(
        resultSet.getLong("id"),
        resultSet.getString("first_name"),
        resultSet.getString("last_name"),
        resultSet.getString("email"));
  }

  //new create method

  @Override
  public Owner create(Owner owner) {
    LOG.trace("create({})", owner);

    final String SQL_INSERT = """
        INSERT INTO owner (first_name, last_name, email)
        VALUES (:firstName, :lastName, :email)
        """;

    //we use auto incement so i dont know what the id will be until i have created the object that is why i use keyholder

    //keyholder is a container for holding the id
    //is passed into database as an empty container with INSERT and saves the new id in the container with update
    //later able to get the id from container

    KeyHolder keyHolder = new GeneratedKeyHolder();

    jdbcClient
        .sql(SQL_INSERT)
        .param("firstName", owner.firstName())
        .param("lastName", owner.lastName())
        .param("email", owner.email())
        .update(keyHolder, "id");

    // Get ID from keyholder
    Long id = keyHolder.getKeyAs(Long.class);
    if (id == null) {
      throw new FatalException("Could not retrieve new ID for owner");
    }

    // return new Entity we ID
    return new Owner(id, owner.firstName(), owner.lastName(), owner.email());
  }

}
