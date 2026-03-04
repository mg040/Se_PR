

package at.ac.tuwien.sepr.assignment.individual.rest;

import at.ac.tuwien.sepr.assignment.individual.TestBase;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseDetailDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseListDto;
import at.ac.tuwien.sepr.assignment.individual.dto.HorseUpdateRestDto;
import at.ac.tuwien.sepr.assignment.individual.type.Sex;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for the Horse REST API endpoint.
 */
@ActiveProfiles({"test", "datagen"})
@SpringBootTest
@WebAppConfiguration
public class HorseEndpointTest extends TestBase {

  @Autowired
  private WebApplicationContext webAppContext;
  private MockMvc mockMvc;

  @Autowired
  private ObjectMapper objectMapper;

  /**
   * Sets up the MockMvc instance before each test method execution.
   */

  @BeforeEach
  public void setup() {
    this.mockMvc = MockMvcBuilders.webAppContextSetup(webAppContext).build();
  }

  //  Tests

  /**
   * Tests GET /horses for retrieving all horses.
   * Expects HTTP 200 OK and a JSON list containing known test data.
   *
   * @throws Exception if the MockMvc request fails.
   */

  @Test
  public void gettingAllHorses_returns200AndListOfHorses() throws Exception {
    byte[] body = mockMvc.perform(MockMvcRequestBuilders.get("/horses").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsByteArray();
    List<HorseListDto> horseResult = objectMapper.readerFor(HorseListDto.class).<HorseListDto>readValues(body).readAll();
    assertThat(horseResult).hasSizeGreaterThanOrEqualTo(2);
    assertThat(horseResult).extracting(HorseListDto::id, HorseListDto::name).contains(tuple(-1L, "Wendy"));
  }

  /**
   * Tests GET for a non-existent URL path.
   * Expects HTTP 404 Not Found.
   *
   * @throws Exception if the MockMvc request fails.
   */

  @Test
  public void gettingNonexistentUrl_returns404() throws Exception {
    mockMvc.perform(MockMvcRequestBuilders.get("/nonexistent-path-123")).andExpect(status().isNotFound());
  }

  /**
   * Tests GET /horses/{id} for an existing horse.
   * Expects HTTP 200 OK and a JSON object with the correct horse details.
   *
   * @throws Exception if the MockMvc request fails.
   */

  @Test
  public void getById_existingHorse_returns200AndCorrectData() throws Exception {
    mockMvc.perform(MockMvcRequestBuilders.get("/horses/-1").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id", is(-1)))
        .andExpect(jsonPath("$.name", is("Wendy")))
        .andExpect(jsonPath("$.description", is("The famous one!")))
        //date mistakes fixed god bless
        // KORRIGIERT: Erwartet String "JJJJ-MM-TT"
        .andExpect(jsonPath("$.dateOfBirth", is("2012-12-12")))
        .andExpect(jsonPath("$.sex", is("FEMALE")))
        .andExpect(jsonPath("$.owner").doesNotExist());
  }

  /**
   * Tests GET /horses/{id} for a non-existent horse ID.
   * Expects HTTP 404 Not Found.
   *
   * @throws Exception if the MockMvc request fails.
   */

  @Test
  public void getById_nonExistingHorse_returns404() throws Exception {
    mockMvc.perform(MockMvcRequestBuilders.get("/horses/9999").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
  }

  /**
   * Tests POST /horses with valid new horse data.
   * Expects HTTP 201 Created and a JSON object representing the newly created horse.
   *
   * @throws Exception if the MockMvc request fails.
   */

  @Test
  public void post_validNewHorse_returns201AndCreatedHorse() throws Exception {
    HorseCreateDto newHorse = new HorseCreateDto("Bucephalus", "Alexander's horse", LocalDate.of(2020, 1, 15), Sex.MALE, null, null, null);
    String requestBody = objectMapper.writeValueAsString(newHorse);
    byte[] responseBody = mockMvc.perform(MockMvcRequestBuilders.post("/horses")
            .contentType(MediaType.APPLICATION_JSON).content(requestBody).accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isCreated())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id").isNumber())
        .andExpect(jsonPath("$.name", is("Bucephalus")))
        .andExpect(jsonPath("$.description", is("Alexander's horse")))
        // DATE!
        .andExpect(jsonPath("$.dateOfBirth", is("2020-01-15")))
        .andExpect(jsonPath("$.sex", is("MALE")))
        .andReturn().getResponse().getContentAsByteArray();
    HorseDetailDto createdHorse = objectMapper.readValue(responseBody, HorseDetailDto.class);
    assertThat(createdHorse.id()).isPositive();
  }

  /**
   * Tests POST /horses with invalid data (e.g., missing required fields).
   * Expects HTTP 422 Unprocessable Entity.
   *
   * @throws Exception if the MockMvc request fails.
   */

  @Test
  public void post_invalidNewHorse_returns422() throws Exception {
    HorseCreateDto invalidHorse = new HorseCreateDto(null, "Desc", LocalDate.of(2021, 3, 3), Sex.FEMALE, null, null, null);
    String requestBody = objectMapper.writeValueAsString(invalidHorse);
    mockMvc.perform(MockMvcRequestBuilders.post("/horses").contentType(MediaType.APPLICATION_JSON).content(requestBody).accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isUnprocessableEntity());
  }

  /**
   * Tests PUT /horses/{id} with valid update data for an existing horse.
   * Expects HTTP 200 OK and a JSON object representing the updated horse.
   *
   * @throws Exception if the MockMvc request fails.
   */

  @Test
  public void put_validUpdate_returns200AndUpdatedHorse() throws Exception {
    long sabrinaId = -2L;
    HorseUpdateRestDto updateData = new HorseUpdateRestDto("Sabrina Updated", "New Description", LocalDate.of(2019, 5, 11), Sex.FEMALE, -1L, null, null);
    String requestBody = objectMapper.writeValueAsString(updateData);
    mockMvc.perform(
            MockMvcRequestBuilders.put("/horses/" + sabrinaId).contentType(MediaType.APPLICATION_JSON).content(requestBody).accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id", is((int) sabrinaId)))
        .andExpect(jsonPath("$.name", is("Sabrina Updated")))
        .andExpect(jsonPath("$.description", is("New Description")))
        .andExpect(jsonPath("$.dateOfBirth", is("2019-05-11")));
  }

  /**
   * Tests PUT /horses/{id} for a non-existent horse ID.
   * Expects HTTP 404 Not Found.
   *
   * @throws Exception if the MockMvc request fails.
   */

  @Test
  public void put_updateNonExistingHorse_returns404() throws Exception {
    HorseUpdateRestDto updateData = new HorseUpdateRestDto("Ghost", null, LocalDate.now(), Sex.MALE, null, null, null);
    String requestBody = objectMapper.writeValueAsString(updateData);
    mockMvc.perform(MockMvcRequestBuilders.put("/horses/9999").contentType(MediaType.APPLICATION_JSON).content(requestBody).accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
  }

  /**
   * Tests PUT /horses/{id} with invalid update data (e.g., missing required fields).
   * Expects HTTP 422 Unprocessable Entity.
   *
   * @throws Exception if the MockMvc request fails.
   */

  @Test
  public void put_invalidUpdateData_returns422() throws Exception {
    HorseUpdateRestDto invalidUpdate = new HorseUpdateRestDto(null, "Desc", LocalDate.now(), Sex.FEMALE, -1L, null, null);
    String requestBody = objectMapper.writeValueAsString(invalidUpdate);
    mockMvc.perform(MockMvcRequestBuilders.put("/horses/-2").contentType(MediaType.APPLICATION_JSON).content(requestBody).accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isUnprocessableEntity());
  }

  /**
   * Tests DELETE /horses/{id} for an existing horse.
   * Creates a new horse, deletes it, and verifies it's gone.
   * Expects HTTP 204 No Content for the delete request.
   * Expects HTTP 404 Not Found on a subsequent GET request for the deleted ID.
   *
   * @throws Exception if the MockMvc request fails.
   */

  @Test
  public void delete_existingHorse_returns204() throws Exception {
    HorseCreateDto tempHorseDto = new HorseCreateDto("ToDelete", null, LocalDate.now(), Sex.FEMALE, null, null, null);
    String createBody = objectMapper.writeValueAsString(tempHorseDto);
    byte[] createdResponseBody = mockMvc.perform(MockMvcRequestBuilders.post("/horses").contentType(MediaType.APPLICATION_JSON).content(createBody))
        .andExpect(status().isCreated())
        .andReturn().getResponse().getContentAsByteArray();
    HorseDetailDto createdHorse = objectMapper.readValue(createdResponseBody, HorseDetailDto.class);
    long idToDelete = createdHorse.id();
    mockMvc.perform(MockMvcRequestBuilders.delete("/horses/" + idToDelete))
        .andExpect(status().isNoContent());
    mockMvc.perform(MockMvcRequestBuilders.get("/horses/" + idToDelete).accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isNotFound());
  }

  /**
   * Tests DELETE /horses/{id} for a non-existent horse ID.
   * Expects HTTP 404 Not Found.
   *
   * @throws Exception if the MockMvc request fails.
   */

  @Test
  public void delete_nonExistingHorse_returns404() throws Exception {
    mockMvc.perform(MockMvcRequestBuilders.delete("/horses/9999")).andExpect(status().isNotFound());
  }


}