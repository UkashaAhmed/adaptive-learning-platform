package com.adaptivelearning.users.service;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.SensoryProfile;
import com.adaptivelearning.models.enums.Neurodivergence;
import com.adaptivelearning.users.dto.CreateChildProfileRequest;
import com.adaptivelearning.users.dto.UpdateChildProfileRequest;
import com.adaptivelearning.users.exception.ResourceNotFoundException;
import com.adaptivelearning.users.exception.UnauthorizedAccessException;
import com.adaptivelearning.users.repository.ChildProfileRepository;
import com.adaptivelearning.models.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.GrantedAuthority;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
class UserServiceSimpleTest {
    
    @Mock
    private ChildProfileRepository childProfileRepository;
    
    @Mock
    private Authentication authentication;
    
    @InjectMocks
    private UserService userService;
    
    private ChildProfile testChildProfile;
    private CreateChildProfileRequest createRequest;
    private UpdateChildProfileRequest updateRequest;
    
    @BeforeEach
    void setUp() {
        testChildProfile = new ChildProfile();
        testChildProfile.setId(1L);
        testChildProfile.setFirstName("Test");
        testChildProfile.setLastName("Child");
        testChildProfile.setAge(8);
        testChildProfile.setParentEmail("parent@example.com");
        testChildProfile.setTeacherEmail("teacher@example.com");
        testChildProfile.setActive(true);
        testChildProfile.setNeurodivergences(Set.of(Neurodivergence.ADHD));
        testChildProfile.setSensoryProfile(new SensoryProfile());
        
        createRequest = new CreateChildProfileRequest();
        createRequest.setFirstName("New");
        createRequest.setLastName("Child");
        createRequest.setAge(7);
        createRequest.setNeurodivergences(Set.of(Neurodivergence.ADHD));
        createRequest.setParentEmail("parent@example.com");
        createRequest.setTeacherEmail("teacher@example.com");
        createRequest.setNotes("Test notes");
        
        updateRequest = new UpdateChildProfileRequest();
        updateRequest.setFirstName("Updated");
        updateRequest.setAge(9);
    }
    
    private void mockAuthorities(UserRole role) {
        Collection<? extends GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(role.getAuthority()));
        doReturn(authorities).when(authentication).getAuthorities();
    }
    
    // Profile Creation Tests
    
    @Test
    void createChildProfile_ShouldCreateSuccessfully() {
        // Given
        when(childProfileRepository.save(any(ChildProfile.class))).thenReturn(testChildProfile);
        
        // When
        ChildProfile result = userService.createChildProfile(createRequest, authentication);
        
        // Then
        assertNotNull(result);
        verify(childProfileRepository).save(any(ChildProfile.class));
    }
    
    @Test
    void createChildProfile_ShouldInitializeWithDefaultSensoryProfile() {
        // Given
        when(childProfileRepository.save(any(ChildProfile.class))).thenAnswer(invocation -> {
            ChildProfile savedProfile = invocation.getArgument(0);
            assertNotNull(savedProfile.getSensoryProfile());
            return savedProfile;
        });
        
        // When
        ChildProfile result = userService.createChildProfile(createRequest, authentication);
        
        // Then
        assertNotNull(result);
        verify(childProfileRepository).save(any(ChildProfile.class));
    }
    
    @Test
    void createChildProfile_ShouldSetAllFieldsFromRequest() {
        // Given
        when(childProfileRepository.save(any(ChildProfile.class))).thenAnswer(invocation -> {
            ChildProfile savedProfile = invocation.getArgument(0);
            assertEquals("New", savedProfile.getFirstName());
            assertEquals("Child", savedProfile.getLastName());
            assertEquals(7, savedProfile.getAge());
            assertEquals("parent@example.com", savedProfile.getParentEmail());
            assertEquals("teacher@example.com", savedProfile.getTeacherEmail());
            assertEquals("Test notes", savedProfile.getNotes());
            assertEquals(Set.of(Neurodivergence.ADHD), savedProfile.getNeurodivergences());
            return savedProfile;
        });
        
        // When
        userService.createChildProfile(createRequest, authentication);
        
        // Then
        verify(childProfileRepository).save(any(ChildProfile.class));
    }
    
    // Profile Retrieval Tests
    
    @Test
    void getChildProfile_NotFound_ShouldThrowException() {
        // Given
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(ResourceNotFoundException.class, 
            () -> userService.getChildProfile(1L, authentication));
    }
    
    @Test
    void getChildProfile_AdminAccess_ShouldReturnProfile() {
        // Given
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChildProfile));
        mockAuthorities(UserRole.ADMIN);
        
        // When
        ChildProfile result = userService.getChildProfile(1L, authentication);
        
        // Then
        assertNotNull(result);
        assertEquals(testChildProfile.getId(), result.getId());
    }
    
    @Test
    void getChildProfile_ParentAccess_ValidParent_ShouldReturnProfile() {
        // Given
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChildProfile));
        mockAuthorities(UserRole.PARENT);
        when(authentication.getName()).thenReturn("parent@example.com");
        
        // When
        ChildProfile result = userService.getChildProfile(1L, authentication);
        
        // Then
        assertNotNull(result);
        assertEquals(testChildProfile.getId(), result.getId());
    }
    
    @Test
    void getChildProfile_ParentAccess_InvalidParent_ShouldThrowException() {
        // Given
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChildProfile));
        mockAuthorities(UserRole.PARENT);
        when(authentication.getName()).thenReturn("other-parent@example.com");
        
        // When & Then
        assertThrows(UnauthorizedAccessException.class, 
            () -> userService.getChildProfile(1L, authentication));
    }
    
    @Test
    void getChildProfile_TeacherAccess_ValidTeacher_ShouldReturnProfile() {
        // Given
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChildProfile));
        mockAuthorities(UserRole.TEACHER);
        when(authentication.getName()).thenReturn("teacher@example.com");
        
        // When
        ChildProfile result = userService.getChildProfile(1L, authentication);
        
        // Then
        assertNotNull(result);
        assertEquals(testChildProfile.getId(), result.getId());
    }
    
    @Test
    void getChildProfile_TeacherAccess_InvalidTeacher_ShouldThrowException() {
        // Given
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChildProfile));
        mockAuthorities(UserRole.TEACHER);
        when(authentication.getName()).thenReturn("other-teacher@example.com");
        
        // When & Then
        assertThrows(UnauthorizedAccessException.class, 
            () -> userService.getChildProfile(1L, authentication));
    }
    
    // Profile Update Tests
    
    @Test
    void updateChildProfile_ShouldUpdateSuccessfully() {
        // Given
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChildProfile));
        mockAuthorities(UserRole.ADMIN);
        when(childProfileRepository.save(any(ChildProfile.class))).thenReturn(testChildProfile);
        
        // When
        ChildProfile result = userService.updateChildProfile(1L, updateRequest, authentication);
        
        // Then
        assertNotNull(result);
        assertEquals("Updated", testChildProfile.getFirstName());
        assertEquals(9, testChildProfile.getAge());
        verify(childProfileRepository).save(testChildProfile);
    }
    
    @Test
    void updateChildProfile_PartialUpdate_ShouldUpdateOnlyProvidedFields() {
        // Given
        UpdateChildProfileRequest partialRequest = new UpdateChildProfileRequest();
        partialRequest.setFirstName("PartialUpdate");
        // Age and other fields are null
        
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChildProfile));
        mockAuthorities(UserRole.ADMIN);
        when(childProfileRepository.save(any(ChildProfile.class))).thenReturn(testChildProfile);
        
        String originalLastName = testChildProfile.getLastName();
        Integer originalAge = testChildProfile.getAge();
        
        // When
        ChildProfile result = userService.updateChildProfile(1L, partialRequest, authentication);
        
        // Then
        assertNotNull(result);
        assertEquals("PartialUpdate", testChildProfile.getFirstName());
        assertEquals(originalLastName, testChildProfile.getLastName()); // Should remain unchanged
        assertEquals(originalAge, testChildProfile.getAge()); // Should remain unchanged
    }
    
    @Test
    void updateChildProfile_UnauthorizedAccess_ShouldThrowException() {
        // Given
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChildProfile));
        mockAuthorities(UserRole.PARENT);
        when(authentication.getName()).thenReturn("unauthorized-parent@example.com");
        
        // When & Then
        assertThrows(UnauthorizedAccessException.class, 
            () -> userService.updateChildProfile(1L, updateRequest, authentication));
    }
    
    // Profile Deletion Tests
    
    @Test
    void deleteChildProfile_ParentAccess_ShouldSoftDelete() {
        // Given
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChildProfile));
        mockAuthorities(UserRole.PARENT);
        when(authentication.getName()).thenReturn("parent@example.com");
        when(childProfileRepository.save(any(ChildProfile.class))).thenReturn(testChildProfile);
        
        // When
        userService.deleteChildProfile(1L, authentication);
        
        // Then
        assertFalse(testChildProfile.getActive());
        verify(childProfileRepository).save(testChildProfile);
    }
    
    @Test
    void deleteChildProfile_AdminAccess_ShouldSoftDelete() {
        // Given
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChildProfile));
        mockAuthorities(UserRole.ADMIN);
        when(childProfileRepository.save(any(ChildProfile.class))).thenReturn(testChildProfile);
        
        // When
        userService.deleteChildProfile(1L, authentication);
        
        // Then
        assertFalse(testChildProfile.getActive());
        verify(childProfileRepository).save(testChildProfile);
    }
    
    @Test
    void deleteChildProfile_TeacherAccess_ShouldThrowException() {
        // Given
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChildProfile));
        mockAuthorities(UserRole.TEACHER);
        // Note: authentication.getName() is not needed since the exception is thrown based on role alone
        
        // When & Then
        assertThrows(UnauthorizedAccessException.class, 
            () -> userService.deleteChildProfile(1L, authentication));
    }
    
    // Profile List Retrieval Tests
    
    @Test
    void getChildProfiles_AdminAccess_ShouldReturnAllProfiles() {
        // Given
        List<ChildProfile> allProfiles = Arrays.asList(testChildProfile);
        mockAuthorities(UserRole.ADMIN);
        when(childProfileRepository.findByActiveTrue()).thenReturn(allProfiles);
        
        // When
        List<ChildProfile> result = userService.getChildProfiles(authentication);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(childProfileRepository).findByActiveTrue();
    }
    
    @Test
    void getChildProfiles_ParentAccess_ShouldReturnOnlyOwnChildren() {
        // Given
        List<ChildProfile> parentProfiles = Arrays.asList(testChildProfile);
        mockAuthorities(UserRole.PARENT);
        when(authentication.getName()).thenReturn("parent@example.com");
        when(childProfileRepository.findByParentEmailAndActiveTrue("parent@example.com")).thenReturn(parentProfiles);
        
        // When
        List<ChildProfile> result = userService.getChildProfiles(authentication);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(childProfileRepository).findByParentEmailAndActiveTrue("parent@example.com");
    }
    
    @Test
    void getChildProfiles_TeacherAccess_ShouldReturnOnlyAssignedStudents() {
        // Given
        List<ChildProfile> teacherProfiles = Arrays.asList(testChildProfile);
        mockAuthorities(UserRole.TEACHER);
        when(authentication.getName()).thenReturn("teacher@example.com");
        when(childProfileRepository.findByTeacherEmailAndActiveTrue("teacher@example.com")).thenReturn(teacherProfiles);
        
        // When
        List<ChildProfile> result = userService.getChildProfiles(authentication);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(childProfileRepository).findByTeacherEmailAndActiveTrue("teacher@example.com");
    }
    
    // Age Range Search Tests
    
    @Test
    void getChildProfilesByAgeRange_AdminAccess_ShouldReturnProfiles() {
        // Given
        List<ChildProfile> ageRangeProfiles = Arrays.asList(testChildProfile);
        mockAuthorities(UserRole.ADMIN);
        when(childProfileRepository.findByAgeBetweenAndActiveTrue(5, 10)).thenReturn(ageRangeProfiles);
        
        // When
        List<ChildProfile> result = userService.getChildProfilesByAgeRange(5, 10, authentication);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(childProfileRepository).findByAgeBetweenAndActiveTrue(5, 10);
    }
    
    @Test
    void getChildProfilesByAgeRange_TeacherAccess_ShouldReturnProfiles() {
        // Given
        List<ChildProfile> ageRangeProfiles = Arrays.asList(testChildProfile);
        mockAuthorities(UserRole.TEACHER);
        when(childProfileRepository.findByAgeBetweenAndActiveTrue(5, 10)).thenReturn(ageRangeProfiles);
        
        // When
        List<ChildProfile> result = userService.getChildProfilesByAgeRange(5, 10, authentication);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(childProfileRepository).findByAgeBetweenAndActiveTrue(5, 10);
    }
    
    @Test
    void getChildProfilesByAgeRange_ParentAccess_ShouldThrowException() {
        // Given
        mockAuthorities(UserRole.PARENT);
        
        // When & Then
        assertThrows(UnauthorizedAccessException.class, 
            () -> userService.getChildProfilesByAgeRange(5, 10, authentication));
    }
    
    // Sensory Profile Persistence Tests
    
    @Test
    void createChildProfile_ShouldPersistSensoryProfile() {
        // Given
        when(childProfileRepository.save(any(ChildProfile.class))).thenAnswer(invocation -> {
            ChildProfile savedProfile = invocation.getArgument(0);
            // Verify that sensory profile is initialized and will be persisted
            assertNotNull(savedProfile.getSensoryProfile());
            return savedProfile;
        });
        
        // When
        ChildProfile result = userService.createChildProfile(createRequest, authentication);
        
        // Then
        assertNotNull(result);
        verify(childProfileRepository).save(any(ChildProfile.class));
    }
}