package at.ac.tuwien.sepr.assignment.individual.rest;

import at.ac.tuwien.sepr.assignment.individual.TestBase;
import at.ac.tuwien.sepr.assignment.individual.dto.OwnerCreateDto;
import at.ac.tuwien.sepr.assignment.individual.dto.OwnerDto;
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
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import static org.assertj.core.api.Assertions.tuple;
/**
 * Integration tests for the Owner REST API endpoint.
 */
@ActiveProfiles({"test", "datagen"})
@SpringBootTest
@EnableWebMvc
@WebAppConfiguration
public class OwnerEndpointTest extends TestBase {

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

  //  GET /owners
  /**
   * Tests GET /owners without any search parameters.
   * Expects HTTP 200 OK and a JSON list containing all owners (or at least
   * the ones populated by the datagen profile).
   *
   * @throws Exception if the MockMvc request fails.
   */

  @Test
  public void getSearch_withoutParams_returnsAllOwners() throws Exception {
    // Positive Test for GET /owners (search without params)
    byte[] body = mockMvc.perform(MockMvcRequestBuilders
            .get("/owners")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andReturn().getResponse().getContentAsByteArray();

    List<OwnerDto> ownerResult = objectMapper.readerFor(OwnerDto.class).<OwnerDto>readValues(body).readAll();

    //reling on datagen here!!!!
    // Assuming datagen creates at least Marti (-1)
    assertThat(ownerResult).hasSizeGreaterThanOrEqualTo(1);
    assertThat(ownerResult)
        .extracting(OwnerDto::id, OwnerDto::firstName)
        .contains(tuple(-1L, "Marti"));
  }

  /**
   * Tests GET /owners with a 'name' search parameter that matches an owner.
   * Expects HTTP 200 OK and a JSON list containing only the matching owners.
   *
   * @throws Exception if the MockMvc request fails.
   */

  @Test
  public void getSearch_withNameParam_returnsFilteredOwners() throws Exception {
    // Positive Test for GET /owners?name=...
    mockMvc.perform(MockMvcRequestBuilders
            .get("/owners")
            .param("name", "rti G") // Search for part of Marti G
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$", hasSize(1))) // Expect only Marti
        .andExpect(jsonPath("$[0].id", is(-1)))
        .andExpect(jsonPath("$[0].firstName", is("Marti")));
  }

  /**
   * Tests GET /owners with a 'name' search parameter that matches no owners.
   * Expects HTTP 200 OK and an empty JSON list.
   *
   * @throws Exception if the MockMvc request fails.
   */

  @Test
  public void getSearch_withNameParamNoMatch_returnsEmptyList() throws Exception {
    // Positive Test for GET /owners?name=... (no results)
    mockMvc.perform(MockMvcRequestBuilders
            .get("/owners")
            .param("name", "NonExistentName")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$", hasSize(0))); // Expect empty array
  }


  //  POST /owners

  /**
   * Tests POST /owners with valid new owner data.
   * Expects HTTP 201 Created and a JSON object representing the newly created owner.
   *
   * @throws Exception if the MockMvc request fails.
   */
  @Test
  public void post_validNewOwner_returns201AndCreatedOwner() throws Exception {
    // Positive, Writing Test for POST /owners
    OwnerCreateDto newOwner = new OwnerCreateDto("John", "Doe", "john.doe@new.com");
    String requestBody = objectMapper.writeValueAsString(newOwner);

    byte[] responseBody = mockMvc.perform(MockMvcRequestBuilders
            .post("/owners")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody)
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isCreated()) // Expect 201 Created
        .andExpect(content().contentType(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$.id").isNumber()) // ID should be generated
        .andExpect(jsonPath("$.firstName", is("John")))
        .andExpect(jsonPath("$.lastName", is("Doe")))
        .andExpect(jsonPath("$.email", is("john.doe@new.com")))
        .andReturn().getResponse().getContentAsByteArray();

    OwnerDto createdOwner = objectMapper.readValue(responseBody, OwnerDto.class);
    assertThat(createdOwner.id()).isPositive();
  }


  /**
   * Tests POST /owners with invalid data (e.g., missing required fields).
   * Expects HTTP 422 Unprocessable Entity.
   *
   * @throws Exception if the MockMvc request fails.
   */
  @Test
  public void post_invalidNewOwner_returns422() throws Exception {
    // Negative Test for POST /owners (Validation - missing first name)
    OwnerCreateDto invalidOwner = new OwnerCreateDto(null, "LastNameOnly", "test@test.com");
    String requestBody = objectMapper.writeValueAsString(invalidOwner);

    mockMvc.perform(MockMvcRequestBuilders
            .post("/owners")
            .contentType(MediaType.APPLICATION_JSON)
            .content(requestBody)
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isUnprocessableEntity()); // Expect 422
  }

}