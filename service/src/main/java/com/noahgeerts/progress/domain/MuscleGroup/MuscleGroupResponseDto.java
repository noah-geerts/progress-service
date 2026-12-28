package com.noahgeerts.progress.domain.MuscleGroup;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MuscleGroupResponseDto {
  private UUID id;

  private String name;
}
