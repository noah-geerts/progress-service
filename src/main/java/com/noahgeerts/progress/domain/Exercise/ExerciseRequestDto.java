package com.noahgeerts.progress.domain.Exercise;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExerciseRequestDto {
  @NotNull
  @Size(min = 3, max = 50)
  @Pattern(regexp = "(?Us)(?!\\s).*(?<!\\s)", message = "Name must not start or end with whitespace")
  private String name;

  private UUID muscleGroupId;
}
