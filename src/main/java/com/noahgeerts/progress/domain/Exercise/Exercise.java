package com.noahgeerts.progress.domain.Exercise;

import java.util.UUID;

import com.noahgeerts.progress.domain.MuscleGroup.MuscleGroup;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Exercise {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id", nullable = false)
  private UUID id;

  @Column(nullable = false)  //TODO: add max length 50
  private String name;
  @Column(nullable = false)
  private String uid;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "muscle_group_id")
  private MuscleGroup muscleGroup;
}
