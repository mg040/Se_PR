package at.ac.tuwien.sepr.assignment.individual.service.impl;

import at.ac.tuwien.sepr.assignment.individual.dto.OwnerCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.OwnerDto;
import at.ac.tuwien.sepr.assignment.individual.dto.OwnerSearchDto;
import at.ac.tuwien.sepr.assignment.individual.entity.Owner;
import at.ac.tuwien.sepr.assignment.individual.exception.NotFoundException;
import at.ac.tuwien.sepr.assignment.individual.exception.ValidationException;
import at.ac.tuwien.sepr.assignment.individual.mapper.OwnerMapper;
import at.ac.tuwien.sepr.assignment.individual.persistence.OwnerDao;
import at.ac.tuwien.sepr.assignment.individual.service.OwnerService;
import java.lang.invoke.MethodHandles;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Service implementation for managing owner-related operations.
 */
@Service
public class OwnerServiceImpl implements OwnerService {
  private static final Logger LOG = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass());

  private final OwnerDao dao;
  private final OwnerMapper mapper;
  private final OwnerValidator ownerValidator;


  /**
   * Implementation of the OwnerService interface, handling the entire business logic for Owner entities.
   * As the heart of the application, this Service layer manages operations like creation and listing of owners (US 7, US 8) [3].
   *
   * <p></p>
   * This component adheres to the required architectural principles by using Dependency Injection to obtain its dependencies
   * (DAO, Mapper, Validator) and thus maintaining a clean separation of concerns (TS 23, TS 41).
   * It ensures that services remain small and focused on cohesive tasks related to the Owner domain (TS 80).
   */
  public OwnerServiceImpl(
      OwnerDao dao,
      OwnerMapper mapper,
      OwnerValidator ownerValidator) {
    this.dao = dao;
    this.mapper = mapper;
    this.ownerValidator = ownerValidator;
  }

  /**
   * Retrieves an owner by ID.
   *
   * @param id the ID of the owner
   * @return the {@link OwnerDto} representing the owner
   * @throws NotFoundException if the owner is not found
   */
  @Override
  public OwnerDto getById(long id) throws NotFoundException {
    LOG.trace("getById({})", id);
    Owner owner = dao.getById(id);
    return mapper.entityToDto(owner);
  }


  @Override
  public Map<Long, OwnerDto> getAllById(Collection<Long> ids) throws NotFoundException {
    LOG.trace("getAllById({})", ids);
    Collection<Owner> owners = dao.getAllById(ids);

    // Prüfen, ob alle gefunden wurden
    if (ids.size() != owners.size()) {
      List<Long> foundIds = owners.stream().map(Owner::id).toList();
      List<Long> missingIds = ids.stream()
          .filter(id -> !foundIds.contains(id))
          .toList();

      LOG.warn("Could not find owners with IDs: " + missingIds);
      throw new NotFoundException("requested owner could not be fetched");
    }

    return owners.stream()
        .map(mapper::entityToDto)
        .collect(Collectors.toMap(OwnerDto::id, Function.identity()));
  }


  @Override
  public Stream<OwnerDto> search(OwnerSearchDto searchParameters) {
    LOG.trace("search({})", searchParameters);
    Collection<Owner> owners = dao.search(searchParameters);
    return owners.stream()
        .map(mapper::entityToDto);
  }



  @Override
  public OwnerDto create(OwnerCreateDto newOwner) throws ValidationException {
    LOG.trace("create({})", newOwner);

    ownerValidator.validateForCreate(newOwner);

    Owner entityToCreate = mapper.createDtoToEntity(newOwner);

    Owner createdEntity = dao.create(entityToCreate);

    return mapper.entityToDto(createdEntity);
  }


}
