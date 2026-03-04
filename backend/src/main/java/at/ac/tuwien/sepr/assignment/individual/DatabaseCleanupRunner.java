package at.ac.tuwien.sepr.assignment.individual;

import at.ac.tuwien.sepr.assignment.individual.persistence.impl.HorseJdbcDao;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;


//if component activated all horses deleted but the famous wendy class only for clean up data base
//@Component

/**
 * for wiping the database for testing not uploaded to git
 */

public class DatabaseCleanupRunner implements CommandLineRunner {

  private final HorseJdbcDao horseJdbcDao;

  public DatabaseCleanupRunner(HorseJdbcDao horseJdbcDao) {
    this.horseJdbcDao = horseJdbcDao;
  }

  @Override
  public void run(String... args) throws Exception {
    horseJdbcDao.deleteAllUserHorses();
    System.out.println("User-created horses deleted. Test horse remains.");
  }
}
