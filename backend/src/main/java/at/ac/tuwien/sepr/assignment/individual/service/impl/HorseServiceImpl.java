/*

package at.ac.tuwien.sepr.assignment.individual.service.impl;

//keine Star importation
import at.ac.tuwien.sepr.assignment.individual.dto.HorseCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseDetailDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseListDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseUpdateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.OwnerDto;

import org.springframework.transaction.annotation.Transactional;


import at.ac.tuwien.sepr.assignment.individual.entity.Horse;
import at.ac.tuwien.sepr.assignment.individual.exception.ConflictException;
import at.ac.tuwien.sepr.assignment.individual.exception.FatalException;
import at.ac.tuwien.sepr.assignment.individual.exception.NotFoundException;
import at.ac.tuwien.sepr.assignment.individual.exception.ValidationException;
import at.ac.tuwien.sepr.assignment.individual.mapper.HorseMapper;
import at.ac.tuwien.sepr.assignment.individual.persistence.HorseDao;
import at.ac.tuwien.sepr.assignment.individual.service.HorseService;
import at.ac.tuwien.sepr.assignment.individual.service.OwnerService;
import java.lang.invoke.MethodHandles;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Implementation of {@link HorseService} for handling image storage and retrieval.

@Service
public class HorseServiceImpl implements HorseService {
  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
  private final HorseDao dao;
  private final HorseMapper mapper;
  private final HorseValidator validator;
  private final OwnerService ownerService;


  @Autowired
  public HorseServiceImpl(HorseDao dao,
                          HorseMapper mapper,
                          HorseValidator validator,
                          OwnerService ownerService) {
    this.dao = dao;
    this.mapper = mapper;
    this.validator = validator;
    this.ownerService = ownerService;
  }

  @Override
  public Stream<HorseListDto> allHorses() {
    LOG.trace("allHorses()");
    var horses = dao.getAll();
    var ownerIds = horses.stream()
        .map(Horse::ownerId)
        .filter(Objects::nonNull)
        .collect(Collectors.toUnmodifiableSet());
    Map<Long, OwnerDto> ownerMap;
    try {
      ownerMap = ownerService.getAllById(ownerIds);
    } catch (NotFoundException e) {
      throw new FatalException("Horse, that is already persisted, refers to non-existing owner", e);
    }
    return horses.stream()
        .map(horse -> mapper.entityToListDto(horse, ownerMap));
  }


  @Override
  public HorseDetailDto update(HorseUpdateDto horse) throws NotFoundException, ValidationException, ConflictException {
    LOG.trace("update({})", horse);
    validator.validateForUpdate(horse);

    var updatedHorse = dao.update(horse);
    return mapper.entityToDetailDto(
        updatedHorse,
        ownerMapForSingleId(updatedHorse.ownerId()));
  }


  @Override
  public HorseDetailDto getById(long id) throws NotFoundException {
    LOG.trace("details({})", id);
    Horse horse = dao.getById(id);
    return mapper.entityToDetailDto(
        horse,
        ownerMapForSingleId(horse.ownerId()));
  }


  private Map<Long, OwnerDto> ownerMapForSingleId(Long ownerId) {
    try {
      return ownerId == null
          ? null
          : Collections.singletonMap(ownerId, ownerService.getById(ownerId));
    } catch (NotFoundException e) {
      throw new FatalException("Owner %d referenced by horse not found".formatted(ownerId));
    }
  }




  /*
  /**
   * Creates a new horse and optionally assigns an existing or new owner.
   *
   * @param horse the horse creation data
   * @return the created horse including owner information
   * @throws ValidationException if validation of the horse data fails
   * @throws ConflictException if data conflicts with existing records
   * @throws NotFoundException if referenced entities (e.g. owner) are not found

  @Override
  public HorseDetailDto create(HorseCreateDto horse)
      throws ValidationException, ConflictException, NotFoundException {

    LOG.trace("create({})", horse);

    validator.validateForCreate(horse);

    Long ownerId = horse.ownerId();
    if (ownerId != null) {
      try {
        // Prüfen, ob der Owner existiert
        ownerService.getById(ownerId);
      } catch (NotFoundException e) {
        // Optional: neuen Platzhalter-Owner erstellen (ID = 0, da long kein null erlaubt)
        LOG.info("Owner {} not found → creating new placeholder owner", ownerId);
        var newOwner = new OwnerDto(0, "Unknown", "Owner", null);
        var createdOwner = ownerService.create(newOwner);
        ownerId = createdOwner.id(); // record-Accessor, kein Getter nötig
      }
    }

    var horseToSave = new HorseCreateDto(
        horse.name(),
        horse.description(),
        horse.dateOfBirth(),
        horse.sex(),
        ownerId // darf null sein
    );
    Horse savedHorse = dao.create(horseToSave);

    Map<Long, OwnerDto> ownerMap = null;
    if (ownerId != null) {
      ownerMap = Collections.singletonMap(ownerId, ownerService.getById(ownerId));
    }

    return mapper.entityToDetailDto(savedHorse, ownerMap);
  }



  @Override
  public HorseDetailDto create(HorseCreateDto horse)
      throws ValidationException, ConflictException, NotFoundException {

    LOG.trace("create({})", horse);

    validator.validateForCreate(horse);

    Long ownerId = horse.ownerId();
    Map<Long, OwnerDto> ownerMap = null;

    if (ownerId != null) {
      try {

        OwnerDto owner = ownerService.getById(ownerId);
        ownerMap = Collections.singletonMap(ownerId, owner);
      } catch (NotFoundException e) {

        throw new ValidationException("Der ausgewählte Besitzer mit ID " + ownerId + " existiert nicht.",
            Collections.singletonList("ownerId: " + e.getMessage()));
      }
    }

    Horse savedHorse = dao.create(horse);

    return mapper.entityToDetailDto(savedHorse, ownerMap);
  }


  //for deleting horses

  @Transactional
  @Override
  public void delete(long id) throws NotFoundException {
    LOG.trace("delete({})", id);
    // Wir rufen einfach das DAO auf.
    // @Transactional kümmert sich darum, dass alle 3 SQL-Befehle
    // im DAO als "alles oder nichts"-Operation ausgeführt werden.
    dao.delete(id);
  }

}
*/

//new try


package at.ac.tuwien.sepr.assignment.individual.service.impl;

// Alle DTOs importieren

import at.ac.tuwien.sepr.assignment.individual.dto.HorseCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseDetailDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseListDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseParentDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseSearchDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseUpdateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseUpdateRestDto;
import at.ac.tuwien.sepr.assignment.individual.dto.OwnerCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.OwnerDto;
import at.ac.tuwien.sepr.assignment.individual.dto.OwnerSearchDto;


import at.ac.tuwien.sepr.assignment.individual.entity.Horse;
import at.ac.tuwien.sepr.assignment.individual.exception.ConflictException;
import at.ac.tuwien.sepr.assignment.individual.exception.FatalException;
import at.ac.tuwien.sepr.assignment.individual.exception.NotFoundException;
import at.ac.tuwien.sepr.assignment.individual.exception.ValidationException;
import at.ac.tuwien.sepr.assignment.individual.mapper.HorseMapper;
import at.ac.tuwien.sepr.assignment.individual.persistence.HorseDao;
import at.ac.tuwien.sepr.assignment.individual.service.HorseService;
import at.ac.tuwien.sepr.assignment.individual.service.OwnerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.invoke.MethodHandles;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service-Implementierung für Pferde.
 * Kombiniert Validierung, Persistenz und Mapping für alle Pferde-User-Stories.
 */
@Service
public class HorseServiceImpl implements HorseService {
  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
  private final HorseDao dao;
  private final HorseMapper mapper;
  private final HorseValidator validator;
  private final OwnerService ownerService;


  /**
   * Constructs the HorseServiceImpl and injects all necessary dependencies required for the business logic operations.
   * This constructor utilizes Dependency Injection (DI) to receive instances of components
   * implementing the required interfaces (Interface Pattern).
   * The Service Layer (Business Logic) uses these components to fulfill User Story requirements.
   *
   * @param dao The Data Access Object (DAO) interface implementation used for persisting and retrieving Horse entities.
   *            The service layer must not directly access the persistence layer.
   * @param mapper The mapper component responsible for translating data between DTOs and Horse Entities, ensuring clean architectural separation.
   * @param validator The validator component ensuring that all input data (e.g., from the REST layer)
   *                  meets business constraints prior to processing.
   *                  Validation must be implemented in a dedicated validator.
   * @param ownerService The service component used to access business logic related to Owner entities.
   *                     This ensures the Horse Service remains small and focused on horse-related tasks.
   */

  @Autowired
  public HorseServiceImpl(HorseDao dao, HorseMapper mapper, HorseValidator validator, OwnerService ownerService) {
    this.dao = dao;
    this.mapper = mapper;
    this.validator = validator;
    this.ownerService = ownerService;
  }

  /**
   * search for horses based on kriteria not fully working yet
   */
  @Override
  @Transactional(readOnly = true) // Nur Lesezugriff
  public Stream<HorseListDto> search(HorseSearchDto searchParameters) {
    LOG.trace("search({})", searchParameters);
    var horses = dao.search(searchParameters);

    // get all owner ids
    var ownerIds = horses.stream()
        .map(Horse::ownerId)
        .filter(Objects::nonNull)
        .collect(Collectors.toSet());

    // load owner dtos
    Map<Long, OwnerDto> ownerMap;
    try {
      ownerMap = ownerIds.isEmpty() ? Collections.emptyMap() : ownerService.getAllById(ownerIds);
    } catch (NotFoundException e) {
      throw new FatalException("Besitzer-Daten konnten nicht geladen werden: " + e.getMessage(), e);
    }

    // map horses to dtos
    return horses.stream()
        .map(horse -> mapper.entityToListDto(horse, ownerMap));
  }

  /**
   * gets all horses
   */
  @Override
  public Stream<HorseListDto> allHorses() {
    LOG.trace("allHorses() -> delegiert an search(empty)");

    return search(new HorseSearchDto(null, null, null, null, null, null));
  }

  /**
   *  gets horses wird ID for [US5]
   */
  @Override
  @Transactional(readOnly = true)
  public HorseDetailDto getById(long id) throws NotFoundException {
    LOG.trace("getById({})", id);
    Horse horse = dao.getById(id);
    return mapHorseToDetailDto(horse);
  }

  /**
   * create a horse [US1 + 4]
   */
  @Override
  @Transactional
  public HorseDetailDto create(HorseCreateDto horseDto)
      throws ValidationException, ConflictException, NotFoundException {
    LOG.trace("create({})", horseDto);
    validator.validateForCreate(horseDto);
    Horse savedHorse = dao.create(horseDto);

    return mapHorseToDetailDto(savedHorse);
  }

  /**
   * [US 2 + 4] update a horses parameters
   */
  @Override
  @Transactional
  public HorseDetailDto update(HorseUpdateDto horseDto)
      throws NotFoundException, ValidationException, ConflictException {
    LOG.trace("update({})", horseDto);
    validator.validateForUpdate(horseDto);
    Horse updatedHorse = dao.update(horseDto);

    return mapHorseToDetailDto(updatedHorse);
  }

  /**
   * [US3] deleta a horse
   */
  @Override
  @Transactional
  public void delete(long id) throws NotFoundException {
    LOG.trace("delete({})", id);
    dao.delete(id);
  }

  /** [US 5]
   * helper method
   * gets a horse Entity and loads all relativesand maps them to a HorseDetailDto
   */
  private HorseDetailDto mapHorseToDetailDto(Horse horse) throws NotFoundException {
    OwnerDto owner = getOwnerDto(horse.ownerId());
    Horse mother = getParentEntity(horse.motherId());
    Horse father = getParentEntity(horse.fatherId());

    return mapper.entityToDetailDto(horse, owner, mother, father);
  }

  /**
   * Helper for loading an owner by id
   */
  private OwnerDto getOwnerDto(Long ownerId) throws NotFoundException {
    if (ownerId == null) {
      return null;
    }
    try {
      return ownerService.getById(ownerId);
    } catch (NotFoundException e) {
      LOG.warn("Pferd (ID: {}) verweist auf nicht existierenden Besitzer (ID: {})", ownerId);
      throw new FatalException("Owner of horse not found", e);
    }
  }

  /**
   * helper for loading a Parent horse Entity by ID
   */
  private Horse getParentEntity(Long parentId) {
    if (parentId == null) {
      return null;
    }
    try {
      return dao.getById(parentId);
    } catch (NotFoundException e) {
      LOG.warn("horse parent ID not valid (ID: {})", parentId);

      return null;
    }
  }
}