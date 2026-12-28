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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.noahgeerts.progress.domain.PerformedExercise.CreatePerformedExerciseDto;
import com.noahgeerts.progress.domain.PerformedExercise.PerformedExerciseInstanceDto;
import com.noahgeerts.progress.domain.PerformedExercise.PerformedExerciseResponseDto;
import com.noahgeerts.progress.domain.PerformedExercise.UpdatePerformedExerciseDto;
import com.noahgeerts.progress.service.PerformedExerciseService;

@RestController
@RequestMapping("/performed-exercises")
public class PerformedExerciseController {
  private PerformedExerciseService peService;

  public PerformedExerciseController(PerformedExerciseService peService) {
    this.peService = peService;
  }

  @GetMapping("/recent-instances/{id}")
  public ResponseEntity<List<PerformedExerciseInstanceDto>> findRecentInstances(@AuthenticationPrincipal Jwt jwt,
      @PathVariable UUID id) {
	return ResponseEntity.ok(peService.findRecentInstances(jwt.getSubject(), id));
  }

  @PostMapping
  public ResponseEntity<PerformedExerciseResponseDto> createPerformedExercise(@AuthenticationPrincipal Jwt jwt,
      @Validated @RequestBody CreatePerformedExerciseDto dto) {
    PerformedExerciseResponseDto result = peService.createPerformedExercise(jwt.getSubject(), dto);
    return ResponseEntity.status(HttpStatus.CREATED).body(result);
  }

  @PutMapping("/{id}")
  public ResponseEntity<PerformedExerciseResponseDto> createOrUpdatePerformedExercise(@AuthenticationPrincipal Jwt jwt,
      @PathVariable UUID id, @Validated @RequestBody CreatePerformedExerciseDto dto) {
    return peService.createOrUpdatePerformedExercise(jwt.getSubject(), id, dto);
  }

  @PatchMapping("/{id}")
  public ResponseEntity<PerformedExerciseResponseDto> updatePerformedExercise(@AuthenticationPrincipal Jwt jwt,
      @PathVariable UUID id,
      @Validated @RequestBody UpdatePerformedExerciseDto dto) {
    PerformedExerciseResponseDto result = peService.updatePerformedExercise(jwt.getSubject(), id, dto);
    return ResponseEntity.ok(result);
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deletePerformedExercise(@AuthenticationPrincipal Jwt jwt,
      @PathVariable UUID id) {
    peService.deletePerformedExercise(jwt.getSubject(), id);
    return ResponseEntity.noContent().build();
  }
}
