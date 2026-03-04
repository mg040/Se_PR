package at.ac.tuwien.sepr.assignment.individual;

import at.ac.tuwien.sepr.assignment.individual.persistence.DataGeneratorBean;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;

import java.sql.SQLException;

/**
 * Abstract base class for all integration test components in the backend (REST, Service, and Persistence layers).
 * This class ensures that the database environment is set up and torn down for each individual test method,
 * guaranteeing isolation between tests.
 *
 * <p></p>
 * Test isolation is achieved by leveraging the 'test' profile (preventing production access) and the 'datagen' profile
 * (ensuring a known starting data set).
 */

public abstract class TestBase {
  @Autowired
  DataGeneratorBean dataGenerator;

  @BeforeEach
  public void setupDb() throws SQLException {
    dataGenerator.generateData();
  }

  @AfterEach
  public void tearDownDb() throws SQLException {
    dataGenerator.clearData();
  }
}
