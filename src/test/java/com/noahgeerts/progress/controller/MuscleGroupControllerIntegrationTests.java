package com.noahgeerts.progress.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.noahgeerts.progress.domain.MuscleGroup.MuscleGroup;
import com.noahgeerts.progress.repository.MuscleGroupRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MuscleGroupControllerIntegrationTests {
  private static final String UID = "test_user";

  @Autowired
  private MockMvc mockMvc;
  @Autowired
  private MuscleGroupRepository muscleGroupRepo;

  private MuscleGroup chest;

  @BeforeEach
  void setup() {
    chest = muscleGroupRepo.save(MuscleGroup.builder().uid(UID).name("Chest").build());
  }

  @Test
  void shouldReturnUnauthorizedForAllEndpointsWithoutAuthentication() throws Exception {
    // Arrange
    String body = "{\"name\":\"Back\"}";

    // Act & Assert
    mockMvc.perform(get("/muscle-groups")).andExpect(status().isUnauthorized());
    mockMvc.perform(post("/muscle-groups").contentType("application/json").content(body))
        .andExpect(status().isUnauthorized());
    mockMvc.perform(patch("/muscle-groups/{id}", chest.getId()).contentType("application/json").content(body))
        .andExpect(status().isUnauthorized());
    mockMvc.perform(delete("/muscle-groups/{id}", chest.getId())).andExpect(status().isUnauthorized());
  }

  @Nested
  class GetAllMuscleGroups {
    @Test
    void shouldListOnlyTheAuthenticatedUsersGroups() throws Exception {
      // Arrange
      muscleGroupRepo.save(MuscleGroup.builder().uid("other_user").name("Back").build());

      // Act & Assert
      mockMvc.perform(get("/muscle-groups").with(jwt().jwt(jwt -> jwt.subject(UID))))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$", hasSize(1)))
          .andExpect(jsonPath("$[0].id").value(chest.getId().toString()))
          .andExpect(jsonPath("$[0].name").value("Chest"));
    }
  }

  @Nested
  class CreateMuscleGroup {
    @Test
    void shouldCreateAndReturnMuscleGroup() throws Exception {
      // Arrange
      String body = "{\"name\":\"Back\"}";

      // Act
      var response = mockMvc.perform(post("/muscle-groups").with(jwt().jwt(jwt -> jwt.subject(UID)))
          .contentType("application/json").content(body));

      // Assert
      response.andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Back"));
      MuscleGroup saved = muscleGroupRepo.findByNameAndUid("Back", UID).orElseThrow();
      response.andExpect(jsonPath("$.id").value(saved.getId().toString()));
    }

    @Test
    void shouldRejectCreateWithShortName() throws Exception {
      // Arrange
      String body = "{\"name\":\"ab\"}";

      // Act & Assert
      mockMvc.perform(post("/muscle-groups").with(jwt().jwt(jwt -> jwt.subject(UID)))
          .contentType("application/json").content(body))
          .andExpect(status().isBadRequest());
    }
  }

  @Nested
  class UpdateMuscleGroup {
    @Test
    void shouldRenameAndReturnMuscleGroup() throws Exception {
      // Arrange
      String body = "{\"name\":\"Pecs\"}";

      // Act
      mockMvc.perform(patch("/muscle-groups/{id}", chest.getId()).with(jwt().jwt(jwt -> jwt.subject(UID)))
          .contentType("application/json").content(body))
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.id").value(chest.getId().toString()))
          .andExpect(jsonPath("$.name").value("Pecs"));

      // Assert
      assertThat(muscleGroupRepo.findByIdAndUid(chest.getId(), UID).orElseThrow().getName()).isEqualTo("Pecs");
    }

    @Test
    void shouldRejectUpdateWithoutName() throws Exception {
      // Arrange
      String body = "{}";

      // Act & Assert
      mockMvc.perform(patch("/muscle-groups/{id}", chest.getId()).with(jwt().jwt(jwt -> jwt.subject(UID)))
          .contentType("application/json").content(body))
          .andExpect(status().isBadRequest());
    }
  }

  @Nested
  class DeleteMuscleGroup {
    @Test
    void shouldDeleteMuscleGroup() throws Exception {
      // Arrange
      var id = chest.getId();

      // Act
      mockMvc.perform(delete("/muscle-groups/{id}", id).with(jwt().jwt(jwt -> jwt.subject(UID))))
          .andExpect(status().isNoContent());

      // Assert
      assertThat(muscleGroupRepo.findById(id)).isEmpty();
    }
  }
}
