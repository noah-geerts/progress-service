package com.noahgeerts.progress.domain.Exercise;

import java.util.UUID;

import com.noahgeerts.progress.domain.MuscleGroup.MuscleGroupResponseDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseResponseDto {
  private UUID id;

  private String name;

  private MuscleGroupResponseDto muscleGroup;
}
