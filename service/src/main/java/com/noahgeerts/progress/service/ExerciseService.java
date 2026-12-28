package com.noahgeerts.progress.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.StreamSupport;

import org.modelmapper.ModelMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.noahgeerts.progress.domain.Exercise.Exercise;
import com.noahgeerts.progress.domain.Exercise.ExerciseRequestDto;
import com.noahgeerts.progress.domain.Exercise.ExerciseResponseDto;
import com.noahgeerts.progress.domain.MuscleGroup.MuscleGroup;
import com.noahgeerts.progress.repository.ExerciseRepository;
import com.noahgeerts.progress.repository.MuscleGroupRepository;
import com.noahgeerts.progress.exceptions.*;

@Service
public class ExerciseService {
  private ExerciseRepository exerciseRepo;
  private MuscleGroupRepository muscleGroupRepo;
  private ModelMapper mapper;

  public ExerciseService(ExerciseRepository exerciseRepo, MuscleGroupRepository muscleGroupRepo, ModelMapper mapper) {
    this.exerciseRepo = exerciseRepo;
    this.muscleGroupRepo = muscleGroupRepo;
    this.mapper = mapper;
  }

  private MuscleGroup resolveMuscleGroup(String uid, UUID id) {
    if (id == null)
      return null;

    return muscleGroupRepo.findByIdAndUid(id, uid)
        .orElseThrow(() -> new UnprocessableEntityException("Muscle group does not exist for this user"));
  }

  public List<ExerciseResponseDto> getAllExercises(String uid) {
    Iterable<Exercise> result = exerciseRepo.findAllByUidOrderByNameAsc(uid);
    return StreamSupport.stream(result.spliterator(), false)
        .map(exercise -> mapper.map(exercise, ExerciseResponseDto.class)).toList();
  }

  public ExerciseResponseDto createExercise(String uid, ExerciseRequestDto dto) {
    MuscleGroup muscleGroup = resolveMuscleGroup(uid, dto.getMuscleGroupId());

    // Check if an exercise with that name already exists
    Optional<Exercise> existing = exerciseRepo.findByNameAndUid(dto.getName(), uid);
    if (!existing.isEmpty())
      throw new ConflictException("Exercise already exists with the provided name for this user");

    // If not create one
    Exercise newExercise = Exercise.builder().name(dto.getName()).uid(uid).muscleGroup(muscleGroup).build();
    Exercise created = exerciseRepo.save(newExercise);
    return mapper.map(created, ExerciseResponseDto.class);
  }

  public ExerciseResponseDto updateExercise(String uid, ExerciseRequestDto dto, UUID id) {
    // Check if the exercise exists by id
    Optional<Exercise> existingById = exerciseRepo.findByIdAndUid(id, uid);
    if (existingById.isEmpty())
      throw new ResourceNotFoundException("Exercise with provided id does not exist for this user");

    MuscleGroup muscleGroup = resolveMuscleGroup(uid, dto.getMuscleGroupId());

    Optional<Exercise> existingByName = exerciseRepo.findByNameAndUid(dto.getName(), uid);
    if (existingByName.isPresent() && !id.equals(existingByName.get().getId()))
      throw new ConflictException("Exercise with updated name already exists for this user");

    // Update exercise
    Exercise oldExercise = existingById.get();
    oldExercise.setName(dto.getName());
    oldExercise.setMuscleGroup(muscleGroup);
    Exercise updatedExercise = exerciseRepo.save(oldExercise);
    return mapper.map(updatedExercise, ExerciseResponseDto.class);
  }

  public void deleteExercise(String uid, UUID id) {
    // Check if the exercise exists by id
    Optional<Exercise> existingById = exerciseRepo.findByIdAndUid(id, uid);
    if (existingById.isEmpty())
      throw new ResourceNotFoundException("Exercise with provided id does not exist for this user");

    // Delete it
    try {
      exerciseRepo.delete(existingById.get());
    } catch (DataIntegrityViolationException e) {
      throw new UnprocessableEntityException(e.getMessage());
    }
  }

}
