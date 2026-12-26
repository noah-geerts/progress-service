package com.noahgeerts.progress.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.noahgeerts.progress.domain.MuscleGroup.MuscleGroupRequestDto;
import com.noahgeerts.progress.domain.MuscleGroup.MuscleGroupResponseDto;
import com.noahgeerts.progress.service.MuscleGroupService;

@RestController
@RequestMapping("/muscle-groups")
public class MuscleGroupController {
  private final MuscleGroupService muscleGroupService;

  public MuscleGroupController(MuscleGroupService muscleGroupService) {
    this.muscleGroupService = muscleGroupService;
  }

  @GetMapping
  public ResponseEntity<List<MuscleGroupResponseDto>> getAllMuscleGroups(@AuthenticationPrincipal Jwt jwt) {
    return ResponseEntity.ok(muscleGroupService.getAllMuscleGroups(jwt.getSubject()));
  }

  @PostMapping
  public ResponseEntity<MuscleGroupResponseDto> createMuscleGroup(@AuthenticationPrincipal Jwt jwt,
      @Validated @RequestBody MuscleGroupRequestDto dto) {
    MuscleGroupResponseDto created = muscleGroupService.createMuscleGroup(jwt.getSubject(), dto);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @PatchMapping("/{id}")
  public ResponseEntity<MuscleGroupResponseDto> updateMuscleGroup(@AuthenticationPrincipal Jwt jwt,
      @Validated @RequestBody MuscleGroupRequestDto dto, @PathVariable UUID id) {
    return ResponseEntity.ok(muscleGroupService.updateMuscleGroup(jwt.getSubject(), dto, id));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deleteMuscleGroup(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
    muscleGroupService.deleteMuscleGroup(jwt.getSubject(), id);
    return ResponseEntity.noContent().build();
  }
}
