package com.noahgeerts.progress.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.noahgeerts.progress.domain.PerformedExercise.PerformedExercise;
import com.noahgeerts.progress.domain.PerformedExercise.PerformedExerciseInstanceDto;

public interface PerformedExerciseRepository extends CrudRepository<PerformedExercise, UUID> {
  public Optional<PerformedExercise> findByIdAndUid(UUID id, String uid);

  public Optional<PerformedExercise> findBySession_IdAndPositionAndUid(UUID sessionId, int position, String uid);

  @Query("""
	SELECT new com.noahgeerts.progress.domain.PerformedExercise.PerformedExerciseInstanceDto(
		s.date AS sessionDate,
		pe.id AS performedExerciseId
	)
	FROM PerformedExercise pe
	JOIN Session s ON pe.session.id = s.id
	JOIN Exercise e on pe.exercise.id = e.id
	WHERE e.id = :exerciseId AND (s.date < :date OR s.date = :date AND pe.position <= :position)
	ORDER BY s.date DESC, pe.position DESC
	LIMIT 10
	""")
  public List<PerformedExerciseInstanceDto> findRecentInstancesInclusive(UUID exerciseId, int position, LocalDate date);
}
