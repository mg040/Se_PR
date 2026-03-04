package at.ac.tuwien.sepr.assignment.individual.service.impl;

import at.ac.tuwien.sepr.assignment.individual.dto.OwnerCreateDto;
import at.ac.tuwien.sepr.assignment.individual.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Validator for Owner entities.
 * Implements validation logic for creating and updating owners.
 */
@Component
public class OwnerValidator {
  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  // Ein einfacher Regex zur E-Mail-Validierung
  private static final Pattern EMAIL_PATTERN = Pattern.compile(
      "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$",
      Pattern.CASE_INSENSITIVE
  );

  /**
   * Validates an OwnerCreateDto for creation.
   *
   * @param ownerCreateDto the DTO to validate
   * @throws ValidationException if validation fails
   */
  public void validateForCreate(OwnerCreateDto ownerCreateDto) throws ValidationException {
    LOG.trace("validateForCreate({})", ownerCreateDto);
    List<String> validationErrors = new ArrayList<>();

    if (ownerCreateDto.firstName() == null || ownerCreateDto.firstName().isBlank()) {
      validationErrors.add("First name is required.");
    }
    if (ownerCreateDto.lastName() == null || ownerCreateDto.lastName().isBlank()) {
      validationErrors.add("Last name is required.");
    }

    String email = ownerCreateDto.email();
    if (email != null && !email.isBlank()) {
      if (!EMAIL_PATTERN.matcher(email).matches()) {
        validationErrors.add("Email is not valid.");
      }
    }

    if (!validationErrors.isEmpty()) {
      throw new ValidationException("Validation for new owner failed", validationErrors);
    }
  }
}