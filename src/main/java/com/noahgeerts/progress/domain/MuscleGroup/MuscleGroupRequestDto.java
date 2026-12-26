package com.noahgeerts.progress.domain.MuscleGroup;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MuscleGroupRequestDto {
  @NotNull
  @Size(min = 3, max = 50)
  @Pattern(regexp = "(?Us)(?!\\s).*(?<!\\s)", message = "Name must not start or end with whitespace")
  private String name;
}
