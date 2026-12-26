package com.noahgeerts.progress.domain.MuscleGroup;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;

class MuscleGroupRequestDtoTests {
  private static final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();

  @AfterAll
  static void closeFactory() {
    factory.close();
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(ints = { 0, 1, 2, 51 })
  void rejectsNullAndOutOfRangeNames(Integer length) {
    // Arrange
    MuscleGroupRequestDto dto = new MuscleGroupRequestDto(length == null ? null : "a".repeat(length));

    // Act & Assert
    assertThat(factory.getValidator().validate(dto)).hasSize(1);
  }

  @ParameterizedTest
  @ValueSource(ints = { 3, 50 })
  void acceptsInclusiveLengthBoundaries(int length) {
    // Arrange
    MuscleGroupRequestDto dto = new MuscleGroupRequestDto("a".repeat(length));

    // Act & Assert
    assertThat(factory.getValidator().validate(dto)).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = { " Chest", "Chest ", "   ", "\tChest", "Chest\n", "Chest\u00A0" })
  void rejectsLeadingOrTrailingWhitespaceWithoutTrimming(String name) {
    // Arrange
    MuscleGroupRequestDto dto = new MuscleGroupRequestDto(name);

    // Act
    var violations = factory.getValidator().validate(dto);

    // Assert
    assertThat(violations).hasSize(1);
    assertThat(dto.getName()).isEqualTo(name);
  }

  @Test
  void acceptsInternalSpaces() {
    // Arrange
    MuscleGroupRequestDto dto = new MuscleGroupRequestDto("Upper  Back");

    // Act & Assert
    assertThat(factory.getValidator().validate(dto)).isEmpty();
  }
}
