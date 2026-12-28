package com.noahgeerts.progress.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.DataException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import com.noahgeerts.progress.domain.Exercise.Exercise;

@DataJpaTest
class ExerciseRepositoryIntegrationTests {
  @Autowired
  private ExerciseRepository exerciseRepo;

  @Autowired
  private TestEntityManager entityManager;

  @Test
  void allowsSameFiftyCharacterNameForDifferentUsers() {
    // Arrange
    String name = "a".repeat(50);

    // Act
    exerciseRepo.save(Exercise.builder().uid("user").name(name).build());
    exerciseRepo.save(Exercise.builder().uid("other").name(name).build());
    entityManager.flush();

    // Assert
    assertThat(exerciseRepo.findByNameAndUid(name, "user")).isPresent();
    assertThat(exerciseRepo.findByNameAndUid(name, "other")).isPresent();
  }

  @Test
  void rejectsNamesLongerThanFiftyCharacters() {
    // Arrange
    exerciseRepo.save(Exercise.builder().uid("user").name("a".repeat(51)).build());

    // Act
    DataException error = assertThrows(DataException.class, entityManager::flush);

    // Assert
    assertThat(error.getSQLState()).isEqualTo("22001");
  }

  @Test
  void rejectsDuplicateNameForSameUser() {
    // Arrange
    exerciseRepo.save(Exercise.builder().uid("user").name("Press").build());
    entityManager.flush();
    exerciseRepo.save(Exercise.builder().uid("user").name("Press").build());

    // Act
    ConstraintViolationException error = assertThrows(ConstraintViolationException.class, entityManager::flush);

    // Assert
    assertThat(error.getSQLState()).isEqualTo("23505");
  }
}
