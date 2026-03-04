/*

package at.ac.tuwien.sepr.assignment.individual.service.impl;


import at.ac.tuwien.sepr.assignment.individual.dto.HorseCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseUpdateDto;
import at.ac.tuwien.sepr.assignment.individual.exception.ConflictException;
import at.ac.tuwien.sepr.assignment.individual.exception.ValidationException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Validator for horse-related operations, ensuring that all horse data meets the required constraints.

@Component
public class HorseValidator {
  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());


  /**
   * Validates a horse before updating, ensuring all fields meet constraints and checking for conflicts.
   *
   * @param horse the {@link HorseUpdateDto} to validate
   * @throws ValidationException if validation fails
   * @throws ConflictException   if conflicts with existing data are detected

  public void validateForUpdate(HorseUpdateDto horse) throws ValidationException, ConflictException {
    LOG.trace("validateForUpdate({})", horse);
    List<String> validationErrors = new ArrayList<>();

    if (horse.id() == null) {
      validationErrors.add("No ID given");
    }

    if (horse.description() != null) {
      if (horse.description().isBlank()) {
        validationErrors.add("Horse description is given but blank");
      }
      if (horse.description().length() > 4095) {
        validationErrors.add("Horse description too long: longer than 4095 characters");
      }
    }

    if (!validationErrors.isEmpty()) {
      throw new ValidationException("Validation of horse for update failed", validationErrors);
    }

  }

  //das von mir
  public void validateForCreate(HorseCreateDto horse) throws ValidationException, ConflictException {
    LOG.trace("validateForCreate({})", horse);
    List<String> validationErrors = new ArrayList<>();

    if (horse.name() == null || horse.name().isBlank()) {
      validationErrors.add("Horse name must not be empty");
    }
    if (horse.description() != null && horse.description().length() > 4095) {
      validationErrors.add("Description too long");
    }
    if (horse.dateOfBirth() == null) {
      validationErrors.add("Date of birth is required");
    }
    if (horse.sex() == null) {
      validationErrors.add("Sex must be specified");
    }

    if (!validationErrors.isEmpty()) {
      throw new ValidationException("Horse creation validation failed", validationErrors);
    }
  }

}
*/

// new try

package at.ac.tuwien.sepr.assignment.individual.service.impl;

import at.ac.tuwien.sepr.assignment.individual.dto.HorseCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseUpdateDto;
import at.ac.tuwien.sepr.assignment.individual.entity.Horse;
import at.ac.tuwien.sepr.assignment.individual.exception.ConflictException;
import at.ac.tuwien.sepr.assignment.individual.exception.NotFoundException;
import at.ac.tuwien.sepr.assignment.individual.exception.ValidationException;
import at.ac.tuwien.sepr.assignment.individual.persistence.HorseDao;
import at.ac.tuwien.sepr.assignment.individual.type.Sex;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Dedicated component responsible for implementing and enforcing all business constraints and validation rules
 * pertaining to Horse entities.
 *
 * <p></p>
 * As required by the Quality Manager, validation must be implemented in a dedicated Validator class
 * and performed at least within the Service Layer of the backend. This ensures that input parameters,
 * including numerical and text values, comply with the requirements defined in the User Stories.
 *
 * <p></p>
 * The validator is essential for checking both simple constraints (e.g., presence of mandatory fields like Name and Date of Birth, US 1)
 * and complex business rules (e.g., ensuring two parents do not have the same gender, US 4).
 */


@Component
public class HorseValidator {
  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
  private final HorseDao horseDao;

  public HorseValidator(HorseDao horseDao) {
    this.horseDao = horseDao;
  }


  /**
   * Validates the provided data transfer object for updating an existing Horse entity.
   * This method ensures that the DTO contains the necessary identification (ID) and that all modified data fields
   * comply with core business constraints.
   *
   * <p></p>
   * The validation covers mandatory base fields (Name, Date of Birth, Gender) and complex relational constraints (e.g., parent genders).
   *
   * <p></p>
   *
   * @param horse The DTO containing the proposed updated data for the horse. The ID must be present in this DTO for the update operation [4].
   * @throws ValidationException If the provided data contains semantic errors, such as missing mandatory fields, invalid data formats,
   *          or if the required ID for the update operation is missing. These are considered expected errors originating from the frontend
   *          and map to HTTP status 422 Unprocessable Entity.
   * @throws ConflictException If the data itself is syntactically valid but violates core business rules related to existing data,
   *        such as attempting to set parents with the same gender. This maps to the HTTP status 409 Conflict.
   */

  public void validateForUpdate(HorseUpdateDto horse) throws ValidationException, ConflictException {
    LOG.trace("validateForUpdate({})", horse);
    List<String> validationErrors = new ArrayList<>();

    if (horse.id() == null) {
      validationErrors.add("no ID for update provieded");
      throw new ValidationException("validation for update failed", validationErrors);
    }

    validateBaseData(horse.name(), horse.description(), horse.dateOfBirth(), horse.sex(), validationErrors);

    validateParents(horse.id(), horse.dateOfBirth(), horse.motherId(), horse.fatherId(), validationErrors);

    if (!validationErrors.isEmpty()) {
      throw new ValidationException("validation for update failed", validationErrors);
    }
  }

  /**
   * Validates the provided data transfer object prior to creating a new Horse entity (User Story 1 [5]).
   * This method ensures that all mandatory fields are supplied (Name, Date of Birth, Gender) and that
   * any provided optional data, such as parents, adheres to the established business constraints.
   *
   * @param horse The DTO containing the initial data for the new horse to be persisted.
   * @throws ValidationException If the input data is semantically incorrect or missing fields necessary for creation.
   *        These are expected errors from the frontend and map to HTTP status 422 Unprocessable Entity.
   * @throws ConflictException If the creation request violates established business rules, specifically if two parents are provided
   *          and they share the same biological gender. This maps to the HTTP status 409 Conflict.
   */

  public void validateForCreate(HorseCreateDto horse) throws ValidationException, ConflictException {
    LOG.trace("validateForCreate({})", horse);
    List<String> validationErrors = new ArrayList<>();

    validateBaseData(horse.name(), horse.description(), horse.dateOfBirth(), horse.sex(), validationErrors);


    validateParents(null, horse.dateOfBirth(), horse.motherId(), horse.fatherId(), validationErrors);

    if (!validationErrors.isEmpty()) {
      throw new ValidationException("Validation of create failed", validationErrors);
    }
  }


  private void validateBaseData(String name, String description, LocalDate dateOfBirth, Sex sex, List<String> errors) {
    if (name == null || name.isBlank()) {
      errors.add("Horse name cant be null");
    }
    if (description != null && description.length() > 4095) {
      errors.add("description is to long (max. 4095 chars)");
    }
    if (dateOfBirth == null) {
      errors.add("Sex is a mandatory field");
    }
    if (sex == null) {
      errors.add("Sex is a mandatory field");
    }
  }

  private void validateParents(Long childId, LocalDate childDob, Long motherId, Long fatherId, List<String> errors) {
    if (childId != null) {
      if (childId.equals(motherId)) {
        errors.add("A horse cannot be its own mother");
      }
      if (childId.equals(fatherId)) {
        errors.add("A horse cannot be its own father");
      }
    }

    if (motherId != null && motherId.equals(fatherId)) {
      errors.add("The father and mother cant be the same horse");     //redundant because male female limiter but anyway
    }

    Horse mother = null;
    Horse father = null;

    if (motherId != null) {
      try {
        mother = horseDao.getById(motherId);
        if (mother.sex() != Sex.FEMALE) {
          errors.add("the mother horse is not female");
        }
        if (childDob != null && mother.dateOfBirth().isAfter(childDob)) {
          errors.add("the mother must be borne before the child");
        }
      } catch (NotFoundException e) {
        errors.add("the mother horse was not found");
      }
    }

    if (fatherId != null) {
      try {
        father = horseDao.getById(fatherId);
        if (father.sex() != Sex.MALE) {
          errors.add("the father horse is not male");
        }
        if (childDob != null && father.dateOfBirth().isAfter(childDob)) {
          errors.add("the father horse must be borne before the child");
        }
      } catch (NotFoundException e) {
        errors.add("the father horse was not found");
      }
    }

  }
}
