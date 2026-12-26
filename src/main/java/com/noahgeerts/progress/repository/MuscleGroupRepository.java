package com.noahgeerts.progress.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.repository.CrudRepository;

import com.noahgeerts.progress.domain.MuscleGroup.MuscleGroup;

public interface MuscleGroupRepository extends CrudRepository<MuscleGroup, UUID> {
  public List<MuscleGroup> findAllByUidOrderByNameAsc(String uid);

  public long countByUid(String uid);

  public Optional<MuscleGroup> findByNameAndUid(String name, String uid);

  public Optional<MuscleGroup> findByIdAndUid(UUID id, String uid);
}
