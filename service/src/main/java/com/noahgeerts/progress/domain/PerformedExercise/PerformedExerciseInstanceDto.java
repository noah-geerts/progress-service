package com.noahgeerts.progress.domain.PerformedExercise;

import java.time.LocalDate;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PerformedExerciseInstanceDto {
	private LocalDate sessionDate;
	private UUID performedExerciseId;
}
