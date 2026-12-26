package com.noahgeerts.progress.domain.Exercise;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;

class ExerciseRequestDtoTests {
  private static final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();

  @AfterAll
  static void closeFactory() {
    factory.close();
  }

  @ParameterizedTest
  @ValueSource(strings = { " Bench Press", "Bench Press ", "   ", "\tPress", "Press\n", "\u00A0Press" })
  void rejectsLeadingOrTrailingWhitespaceWithoutTrimming(String name) {
    // Arrange
    ExerciseRequestDto dto = ExerciseRequestDto.builder().name(name).build();

    // Act
    var violations = factory.getValidator().validate(dto);

    // Assert
    assertThat(violations).hasSize(1);
    assertThat(dto.getName()).isEqualTo(name);
  }

  @ParameterizedTest
  @ValueSource(strings = { "X", "Squat", "Bench  Press" })
  void acceptsNamesWithoutLeadingOrTrailingWhitespace(String name) {
    // Arrange
    ExerciseRequestDto dto = ExerciseRequestDto.builder().name(name).build();

    // Act & Assert
    assertThat(factory.getValidator().validate(dto)).isEmpty();
  }
}
