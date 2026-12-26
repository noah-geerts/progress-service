package com.noahgeerts.progress.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;

import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.DataException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import com.noahgeerts.progress.domain.MuscleGroup.MuscleGroup;

@DataJpaTest
class MuscleGroupRepositoryIntegrationTests {
  @Autowired
  private MuscleGroupRepository muscleGroupRepo;

  @Autowired
  private TestEntityManager entityManager;

  @Test
  void countByUid_countsOnlyTheUsersGroups() {
    // Arrange
    String name = "a".repeat(50);
    muscleGroupRepo.save(MuscleGroup.builder().uid("user").name(name).build());
    muscleGroupRepo.save(MuscleGroup.builder().uid("other").name(name).build());

    // Act
    long count = muscleGroupRepo.countByUid("user");

    // Assert
    assertThat(count).isEqualTo(1);
  }

  @Test
  void rejectsNamesLongerThanFiftyCharacters() {
    // Arrange
    muscleGroupRepo.save(MuscleGroup.builder().uid("user").name("a".repeat(51)).build());

    // Act
    DataException error = assertThrows(DataException.class, entityManager::flush);

    // Assert
    assertThat(error.getSQLState()).isEqualTo("22001");
  }

  @Test
  void rejectsDuplicateNameForSameUser() {
    // Arrange
    muscleGroupRepo.save(MuscleGroup.builder().uid("user").name("Chest").build());
    entityManager.flush();
    muscleGroupRepo.save(MuscleGroup.builder().uid("user").name("Chest").build());

    // Act
    ConstraintViolationException error = assertThrows(ConstraintViolationException.class, entityManager::flush);

    // Assert
    assertThat(error.getSQLState()).isEqualTo("23505");
  }

  @Test
  void shouldAuditCreationAndRename() {
    MuscleGroup group = muscleGroupRepo.save(MuscleGroup.builder().uid("user").name("Chest").build());
    entityManager.flush();
    entityManager.clear();

    MuscleGroup saved = muscleGroupRepo.findByIdAndUid(group.getId(), "user").orElseThrow();
    Instant createdAt = saved.getCreatedAt();
    assertThat(createdAt).isNotNull();
    assertThat(saved.getUpdatedAt()).isNotNull();

    saved.setName("Pecs");
    saved.setUpdatedAt(Instant.EPOCH); // shouldn't let me manually modify this
    entityManager.flush();
    entityManager.clear();

    MuscleGroup renamed = muscleGroupRepo.findByNameAndUid("Pecs", "user").orElseThrow();
    assertThat(renamed.getCreatedAt()).isEqualTo(createdAt);
    assertThat(renamed.getUpdatedAt()).isAfterOrEqualTo(createdAt);
  }
}
