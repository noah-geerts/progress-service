package com.noahgeerts.progress.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.noahgeerts.progress.domain.Exercise.Exercise;
import com.noahgeerts.progress.domain.PerformedExercise.PerformedExercise;
import com.noahgeerts.progress.domain.PerformedExercise.PerformedExerciseInstanceDto;
import com.noahgeerts.progress.domain.Session.Session;

@DataJpaTest
public class PerformedExerciseRepositoryIntegrationTests {
	@Autowired
	private PerformedExerciseRepository underTest;

	@Autowired
	private ExerciseRepository exerciseRepo;

	@Autowired
	private SessionRepository sessionRepo;

	private static final String TEST_UID = "test-user";

	List<Session> mockSessions = List.of(
		Session.builder().uid(TEST_UID).name("sesh1").date(LocalDate.of(2025, 1, 1)).build(), // Jan 1
		Session.builder().uid(TEST_UID).name("sesh2").date(LocalDate.of(2025, 1, 2)).build(), // Jan 2
		Session.builder().uid(TEST_UID).name("sesh3").date(LocalDate.of(2025, 1, 3)).build() // Jan 3
	);

	List<Exercise> mockExercises = List.of(
		Exercise.builder().name("ex1").uid(TEST_UID).build(),
		Exercise.builder().name("ex2").uid(TEST_UID).build()
	);

	PerformedExercise pe(Exercise exercise, Session session, int position) {
		return PerformedExercise.builder().uid(TEST_UID).id(UUID.randomUUID()).position(position).session(session).exercise(exercise).build();
	}

	List<PerformedExercise> expectedPEs;

	@BeforeEach
	void setup () {
		sessionRepo.saveAll(mockSessions);
		exerciseRepo.saveAll(mockExercises);

		expectedPEs = List.of(
			pe(mockExercises.get(0), mockSessions.get(1), 10),
			pe(mockExercises.get(0), mockSessions.get(1), 9),
			pe(mockExercises.get(0), mockSessions.get(1), 8),
			pe(mockExercises.get(0), mockSessions.get(1), 7),
			pe(mockExercises.get(0), mockSessions.get(1), 6),
			pe(mockExercises.get(0), mockSessions.get(0), 5),
			pe(mockExercises.get(0), mockSessions.get(0), 4),
			pe(mockExercises.get(0), mockSessions.get(0), 3),
			pe(mockExercises.get(0), mockSessions.get(0), 2),
			pe(mockExercises.get(0), mockSessions.get(0), 1) // we'll call it on this one
		);

		underTest.saveAll(List.of(
			// This one we won't expect because it's the 11'th oldest including the queried PE
			pe(mockExercises.get(0), mockSessions.get(0), 0),

			// These we won't expect bc they're after the provided PE
			pe(mockExercises.get(0), mockSessions.get(1), 20),
			pe(mockExercises.get(0), mockSessions.get(2), 0),

			// These we won't expect bc it's the wrong exercise (exercise 1)
			pe(mockExercises.get(1), mockSessions.get(0), 0),
			pe(mockExercises.get(1), mockSessions.get(1), 1)
		));
		underTest.saveAll(expectedPEs);
	}

	@AfterEach
	void teardown() {
		underTest.deleteAll();
		sessionRepo.deleteAll();
		exerciseRepo.deleteAll();
	}

	@Nested
	class FindRecentInstancesInclusive {
		@Test
		void whenCalled_ShouldReturnCorrectPEsInCorrectOrder() {
			// Act
			PerformedExercise input = expectedPEs.get(0);
			List<PerformedExerciseInstanceDto> results = underTest.findRecentInstancesInclusive(input.getExercise().getId(), input.getPosition(), input.getSession().getDate());

			// Assert
			assertThat(results).zipSatisfy(expectedPEs, (r, e) -> {
				assertThat(r.getPerformedExerciseId()).isEqualTo(e.getId());
			});
		}
	}
}
