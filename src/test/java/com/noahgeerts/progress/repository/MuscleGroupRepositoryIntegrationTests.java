package com.noahgeerts.progress.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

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
    muscleGroupRepo.save(MuscleGroup.builder().uid("user").name("Chest").build());
    muscleGroupRepo.save(MuscleGroup.builder().uid("other").name("Chest").build());

    // Act
    long count = muscleGroupRepo.countByUid("user");

    // Assert
    assertThat(count).isEqualTo(1);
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
