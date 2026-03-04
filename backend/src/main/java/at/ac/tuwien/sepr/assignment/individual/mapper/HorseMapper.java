
/*

package at.ac.tuwien.sepr.assignment.individual.mapper;

import at.ac.tuwien.sepr.assignment.individual.dto.HorseDetailDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseListDto;
import at.ac.tuwien.sepr.assignment.individual.dto.OwnerDto;
import at.ac.tuwien.sepr.assignment.individual.entity.Horse;
import at.ac.tuwien.sepr.assignment.individual.exception.FatalException;
import java.lang.invoke.MethodHandles;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Mapper class responsible for converting {@link Horse} entities into various DTOs.

@Component
public class HorseMapper {
  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());


  /**
   * Converts a {@link Horse} entity into a {@link HorseListDto}.
   * The given map of owners must contain the owner referenced by the horse.
   *
   * @param horse  the horse entity to convert
   * @param owners a map of horse owners by their ID
   * @return the converted {@link HorseListDto}

  public HorseListDto entityToListDto(Horse horse, Map<Long, OwnerDto> owners) {
    LOG.trace("entityToDto({})", horse);
    if (horse == null) {
      return null;
    }

    return new HorseListDto(
        horse.id(),
        horse.name(),
        horse.description(),
        horse.dateOfBirth(),
        horse.sex(),
        getOwner(horse, owners)
    );
  }

  /**
   * Converts a {@link Horse} entity into a {@link HorseDetailDto}.
   * The given maps must contain the owners and parents referenced by the horse.
   *
   * @param horse   the horse entity to convert
   * @param owners  a map of horse owners by their ID
   * @return the converted {@link HorseDetailDto}

  public HorseDetailDto entityToDetailDto(
      Horse horse,
      Map<Long, OwnerDto> owners) {
    LOG.trace("entityToDto({})", horse);
    if (horse == null) {
      return null;
    }

    return new HorseDetailDto(
        horse.id(),
        horse.name(),
        horse.description(),
        horse.dateOfBirth(),
        horse.sex(),
        getOwner(horse, owners)
    );
  }

  private OwnerDto getOwner(Horse horse, Map<Long, OwnerDto> owners) {
    OwnerDto owner = null;
    var ownerId = horse.ownerId();
    if (ownerId != null) {
      if (!owners.containsKey(ownerId)) {
        throw new FatalException("Given owner map does not contain owner of this Horse (%d)".formatted(horse.id()));
      }
      owner = owners.get(ownerId);
    }
    return owner;
  }

}


 */


//new horsemapper

package at.ac.tuwien.sepr.assignment.individual.mapper;

import at.ac.tuwien.sepr.assignment.individual.dto.HorseDetailDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseListDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseParentDto;
import at.ac.tuwien.sepr.assignment.individual.dto.OwnerDto;
import at.ac.tuwien.sepr.assignment.individual.entity.Horse;
import at.ac.tuwien.sepr.assignment.individual.exception.FatalException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.invoke.MethodHandles;
import java.util.Map;

/**
 * Component responsible for mapping data between Horse Entity objects and various Horse Data Transfer Objects (DTOs).
 * This class ensures the strict architectural separation between database Entities (used internally in persistence and service layers)
 * and DTOs (used for data transfer over the REST interface) (TS 42, TS 23).
 *
 *<p></p>
 * Mappers are crucial for translating client-facing data structures (DTOs) into internal domain models (Entities) and vice versa,
 * helping to maintain layered integrity and decoupling (TS 42).
 */

@Component
public class HorseMapper {
  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  /**
   * Converts a single Horse entity into a summarized Data Transfer Object (DTO) suitable for display in lists or search results (US 6).
   * This mapping ensures that only necessary data fields are transmitted (TS 47, TS 51).
   * The associated owner is resolved by looking up the {@code ownerId} in the provided map.
   *
   * @param horse The Horse entity to be mapped.
   * @param owners A map containing pre-fetched Owner DTOs, keyed by their ID. This map is necessary to populate the owner field efficiently,
   *              preventing unnecessary additional requests (TS 25, TS 47).
   * @return The resulting HorseListDto, containing summarized information (ID, Name, Description, Date of Birth, Gender, Owner DTO).
   *         Returns null if the input entity is null.
   * @throws FatalException If the horse entity references an owner ID ({@code horse.ownerId() != null}) but the corresponding OwnerDto
   *         is unexpectedly missing from the provided {@code owners} map. This is treated as a severe, unexpected error, likely indicating
   *         a programming error or an issue with the runtime environment (TS 23, TS 48).
   */
  public HorseListDto entityToListDto(Horse horse, Map<Long, OwnerDto> owners) {
    LOG.trace("entityToListDto({})", horse);
    if (horse == null) {
      return null;
    }

    if (horse.ownerId() != null && !owners.containsKey(horse.ownerId())) {
      throw new FatalException("Owner map does not contain owner of horse " + horse.id());
    }

    return new HorseListDto(
        horse.id(),
        horse.name(),
        horse.description(),
        horse.dateOfBirth(),
        horse.sex(),
        (horse.ownerId() != null) ? owners.get(horse.ownerId()) : null
    );
  }

  /**
   * convert a horse Entity and all relatives into a HorseDetailDto
   */
  public HorseDetailDto entityToDetailDto(Horse horse, OwnerDto owner, Horse mother, Horse father) {
    LOG.trace("entityToDetailDto({})", horse);
    if (horse == null) {
      return null;
    }

    return new HorseDetailDto(
        horse.id(),
        horse.name(),
        horse.description(),
        horse.dateOfBirth(),
        horse.sex(),
        owner,
        horseToParentDto(mother),
        horseToParentDto(father)
    );
  }

  /**
   * turn a Horse entity to a Parent-DTO
   */
  private HorseParentDto horseToParentDto(Horse parent) {
    if (parent == null) {
      return null;
    }
    return new HorseParentDto(parent.id(), parent.name(), parent.dateOfBirth());
  }
}
