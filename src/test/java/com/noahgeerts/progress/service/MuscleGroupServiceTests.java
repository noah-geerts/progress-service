package com.noahgeerts.progress.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.dao.DataIntegrityViolationException;

import com.noahgeerts.progress.domain.MuscleGroup.MuscleGroup;
import com.noahgeerts.progress.domain.MuscleGroup.MuscleGroupRequestDto;
import com.noahgeerts.progress.domain.MuscleGroup.MuscleGroupResponseDto;
import com.noahgeerts.progress.exceptions.ConflictException;
import com.noahgeerts.progress.exceptions.ResourceNotFoundException;
import com.noahgeerts.progress.exceptions.UnprocessableEntityException;
import com.noahgeerts.progress.repository.MuscleGroupRepository;

@ExtendWith(MockitoExtension.class)
class MuscleGroupServiceTests {
  private static final String UID = "user";
  private static final UUID ID = UUID.randomUUID();

  @Mock
  private MuscleGroupRepository muscleGroupRepo;

  private MuscleGroupService underTest;
  private MuscleGroup chest;

  @BeforeEach
  void setup() {
    underTest = new MuscleGroupService(muscleGroupRepo, new ModelMapper());
    chest = MuscleGroup.builder().id(ID).uid(UID).name("Chest").build();
  }

  @Test
  void getAllMuscleGroups_returnsEmptyListForUserWithNoGroups() {
    // Arrange
    when(muscleGroupRepo.findAllByUidOrderByNameAsc(UID)).thenReturn(List.of());

    // Act & Assert
    assertThat(underTest.getAllMuscleGroups(UID)).isEmpty();
  }

  @Test
  void getAllMuscleGroups_returnsIdsAndNamesInRepositoryOrder() {
    // Arrange
    MuscleGroup back = MuscleGroup.builder().id(UUID.randomUUID()).uid(UID).name("Back").build();
    when(muscleGroupRepo.findAllByUidOrderByNameAsc(UID)).thenReturn(List.of(back, chest));

    // Act
    List<MuscleGroupResponseDto> result = underTest.getAllMuscleGroups(UID);

    // Assert
    assertThat(result).containsExactly(new MuscleGroupResponseDto(back.getId(), "Back"),
        new MuscleGroupResponseDto(ID, "Chest"));
  }

  @Test
  void createMuscleGroup_allowsFiftiethGroup() {
    // Arrange
    when(muscleGroupRepo.countByUid(UID)).thenReturn(49L);
    when(muscleGroupRepo.save(MuscleGroup.builder().uid(UID).name("Chest").build())).thenReturn(chest);

    // Act
    MuscleGroupResponseDto result = underTest.createMuscleGroup(UID, new MuscleGroupRequestDto("Chest"));

    // Assert
    assertThat(result).isEqualTo(new MuscleGroupResponseDto(ID, "Chest"));
  }

  @ParameterizedTest
  @ValueSource(longs = { 50, 51 })
  void createMuscleGroup_rejectsAtOrAboveLimitBeforeCheckingName(long count) {
    // Arrange
    when(muscleGroupRepo.countByUid(UID)).thenReturn(count);

    // Act & Assert
    assertThatThrownBy(() -> underTest.createMuscleGroup(UID, new MuscleGroupRequestDto("Chest")))
        .isInstanceOf(UnprocessableEntityException.class);
    verify(muscleGroupRepo, never()).findByNameAndUid(any(), any());
    verify(muscleGroupRepo, never()).save(any());
  }

  @Test
  void createMuscleGroup_rejectsExactDuplicate() {
    // Arrange
    when(muscleGroupRepo.findByNameAndUid("Chest", UID)).thenReturn(Optional.of(chest));

    // Act & Assert
    assertThatThrownBy(() -> underTest.createMuscleGroup(UID, new MuscleGroupRequestDto("Chest")))
        .isInstanceOf(ConflictException.class);
    verify(muscleGroupRepo, never()).save(any());
  }

  @ParameterizedTest
  @ValueSource(strings = { "chest", " Chest", "Chest ", "   " })
  void createMuscleGroup_preservesCaseAndWhitespace(String name) {
    // Arrange
    when(muscleGroupRepo.findByNameAndUid(name, UID)).thenReturn(Optional.empty());
    MuscleGroup group = MuscleGroup.builder().uid(UID).name(name).build();
    when(muscleGroupRepo.save(group)).thenReturn(group);

    // Act
    MuscleGroupResponseDto result = underTest.createMuscleGroup(UID, new MuscleGroupRequestDto(name));

    // Assert
    assertThat(result.getName()).isEqualTo(name);
  }

  @Test
  void updateMuscleGroup_rejectsMissingOrUnownedGroupBeforeCheckingName() {
    // Arrange
    when(muscleGroupRepo.findByIdAndUid(ID, UID)).thenReturn(Optional.empty());

    // Act & Assert
    assertThatThrownBy(() -> underTest.updateMuscleGroup(UID, new MuscleGroupRequestDto("Chest"), ID))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(muscleGroupRepo, never()).findByNameAndUid(any(), any());
    verify(muscleGroupRepo, never()).save(any());
  }

  @Test
  void updateMuscleGroup_acceptsUnchangedName() {
    // Arrange
    when(muscleGroupRepo.findByIdAndUid(ID, UID)).thenReturn(Optional.of(chest));

    // Act
    MuscleGroupResponseDto result = underTest.updateMuscleGroup(UID, new MuscleGroupRequestDto("Chest"), ID);

    // Assert
    assertThat(result).isEqualTo(new MuscleGroupResponseDto(ID, "Chest"));
  }

  @Test
  void updateMuscleGroup_rejectsNameOfAnotherGroupWithoutChangingOriginal() {
    // Arrange
    MuscleGroup back = MuscleGroup.builder().id(UUID.randomUUID()).uid(UID).name("Back").build();
    when(muscleGroupRepo.findByIdAndUid(ID, UID)).thenReturn(Optional.of(chest));
    when(muscleGroupRepo.findByNameAndUid("Back", UID)).thenReturn(Optional.of(back));

    // Act & Assert
    assertThatThrownBy(() -> underTest.updateMuscleGroup(UID, new MuscleGroupRequestDto("Back"), ID))
        .isInstanceOf(ConflictException.class);
    assertThat(chest.getName()).isEqualTo("Chest");
    verify(muscleGroupRepo, never()).save(any());
  }

  @ParameterizedTest
  @ValueSource(strings = { "Pecs", "chest", "Chest " })
  void updateMuscleGroup_renamesWithoutApplyingCreationLimit(String name) {
    // Arrange
    when(muscleGroupRepo.findByIdAndUid(ID, UID)).thenReturn(Optional.of(chest));
    when(muscleGroupRepo.findByNameAndUid(name, UID)).thenReturn(Optional.empty());
    when(muscleGroupRepo.save(chest)).thenReturn(chest);

    // Act
    MuscleGroupResponseDto result = underTest.updateMuscleGroup(UID, new MuscleGroupRequestDto(name), ID);

    // Assert
    assertThat(result).isEqualTo(new MuscleGroupResponseDto(ID, name));
    verify(muscleGroupRepo, never()).countByUid(any());
  }

  @Test
  void deleteMuscleGroup_rejectsMissingOrUnownedGroup() {
    // Arrange
    when(muscleGroupRepo.findByIdAndUid(ID, UID)).thenReturn(Optional.empty());

    // Act & Assert
    assertThatThrownBy(() -> underTest.deleteMuscleGroup(UID, ID)).isInstanceOf(ResourceNotFoundException.class);
    verify(muscleGroupRepo, never()).delete(any());
  }

  @Test
  void deleteMuscleGroup_rejectsGroupReferencedByExercises() {
    // Arrange
    when(muscleGroupRepo.findByIdAndUid(ID, UID)).thenReturn(Optional.of(chest));
    doThrow(new DataIntegrityViolationException("Referenced by exercise")).when(muscleGroupRepo).delete(chest);

    // Act & Assert
    assertThatThrownBy(() -> underTest.deleteMuscleGroup(UID, ID)).isInstanceOf(UnprocessableEntityException.class);
  }

  @Test
  void deleteMuscleGroup_deletesUnreferencedGroup() {
    // Arrange
    when(muscleGroupRepo.findByIdAndUid(ID, UID)).thenReturn(Optional.of(chest));

    // Act
    underTest.deleteMuscleGroup(UID, ID);

    // Assert
    verify(muscleGroupRepo).delete(chest);
  }
}
