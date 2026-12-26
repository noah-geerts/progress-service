package com.noahgeerts.progress.service;

import java.util.List;
import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.noahgeerts.progress.domain.MuscleGroup.MuscleGroup;
import com.noahgeerts.progress.domain.MuscleGroup.MuscleGroupRequestDto;
import com.noahgeerts.progress.domain.MuscleGroup.MuscleGroupResponseDto;
import com.noahgeerts.progress.exceptions.ConflictException;
import com.noahgeerts.progress.exceptions.ResourceNotFoundException;
import com.noahgeerts.progress.exceptions.UnprocessableEntityException;
import com.noahgeerts.progress.repository.MuscleGroupRepository;

@Service
public class MuscleGroupService {
  private static final int MAX_GROUPS = 50;

  private final MuscleGroupRepository muscleGroupRepo;
  private final ModelMapper mapper;

  public MuscleGroupService(MuscleGroupRepository muscleGroupRepo, ModelMapper mapper) {
    this.muscleGroupRepo = muscleGroupRepo;
    this.mapper = mapper;
  }

  public List<MuscleGroupResponseDto> getAllMuscleGroups(String uid) {
    return muscleGroupRepo.findAllByUidOrderByNameAsc(uid).stream()
        .map(group -> mapper.map(group, MuscleGroupResponseDto.class)).toList();
  }

  public MuscleGroupResponseDto createMuscleGroup(String uid, MuscleGroupRequestDto dto) {
    if (muscleGroupRepo.countByUid(uid) >= MAX_GROUPS)
      throw new UnprocessableEntityException("A user can have at most " + MAX_GROUPS + " muscle groups");

    if (muscleGroupRepo.findByNameAndUid(dto.getName(), uid).isPresent())
      throw new ConflictException("A muscle group with this name already exists for this user");

    MuscleGroup group = MuscleGroup.builder().uid(uid).name(dto.getName()).build();
    return mapper.map(muscleGroupRepo.save(group), MuscleGroupResponseDto.class);
  }

  public MuscleGroupResponseDto updateMuscleGroup(String uid, MuscleGroupRequestDto dto, UUID id) {
    MuscleGroup group = getMuscleGroup(uid, id);
    if (group.getName().equals(dto.getName()))
      return mapper.map(group, MuscleGroupResponseDto.class);

    if (muscleGroupRepo.findByNameAndUid(dto.getName(), uid).isPresent())
      throw new ConflictException("A muscle group with this name already exists for this user");

    group.setName(dto.getName());
    return mapper.map(muscleGroupRepo.save(group), MuscleGroupResponseDto.class);
  }

  public void deleteMuscleGroup(String uid, UUID id) {
    MuscleGroup group = getMuscleGroup(uid, id);
    try {
      muscleGroupRepo.delete(group);
    } catch (DataIntegrityViolationException e) {
      throw new UnprocessableEntityException("Muscle group is still referenced by exercises");
    }
  }

  private MuscleGroup getMuscleGroup(String uid, UUID id) {
    return muscleGroupRepo.findByIdAndUid(id, uid)
        .orElseThrow(() -> new ResourceNotFoundException("Muscle group does not exist for this user"));
  }
}
