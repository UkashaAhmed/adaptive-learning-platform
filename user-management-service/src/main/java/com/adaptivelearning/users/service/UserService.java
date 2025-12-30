package com.adaptivelearning.users.service;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.SensoryProfile;
import com.adaptivelearning.models.entity.User;
import com.adaptivelearning.models.enums.UserRole;
import com.adaptivelearning.users.dto.CreateChildProfileRequest;
import com.adaptivelearning.users.dto.UpdateChildProfileRequest;
import com.adaptivelearning.users.exception.ResourceNotFoundException;
import com.adaptivelearning.users.exception.UnauthorizedAccessException;
import com.adaptivelearning.users.repository.ChildProfileRepository;
import com.adaptivelearning.users.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for managing child profiles and user operations
 * Implements role-based access control for parents and teachers
 */
@Service
@Transactional
public class UserService {
    
    private final ChildProfileRepository childProfileRepository;
    private final UserRepository userRepository;
    
    @Autowired
    public UserService(ChildProfileRepository childProfileRepository, UserRepository userRepository) {
        this.childProfileRepository = childProfileRepository;
        this.userRepository = userRepository;
    }
    
    /**
     * Create a new child profile
     */
    public ChildProfile createChildProfile(CreateChildProfileRequest request, Authentication authentication) {
        ChildProfile childProfile = new ChildProfile();
        childProfile.setFirstName(request.getFirstName());
        childProfile.setLastName(request.getLastName());
        childProfile.setAge(request.getAge());
        childProfile.setNeurodivergences(request.getNeurodivergences());
        childProfile.setParentEmail(request.getParentEmail());
        childProfile.setTeacherEmail(request.getTeacherEmail());
        childProfile.setNotes(request.getNotes());
        
        // Initialize with default sensory profile
        childProfile.setSensoryProfile(new SensoryProfile());
        
        return childProfileRepository.save(childProfile);
    }
    
    /**
     * Get child profile by ID with role-based access control
     */
    @Transactional(readOnly = true)
    public ChildProfile getChildProfile(Long id, Authentication authentication) {
        ChildProfile childProfile = childProfileRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Child profile not found with id: " + id));
        
        // Check access permissions
        validateAccess(childProfile, authentication);
        
        return childProfile;
    }
    
    /**
     * Get child profile by ID without access control (for internal service use)
     */
    @Transactional(readOnly = true)
    public ChildProfile getChildProfile(Long id) {
        return childProfileRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Child profile not found with id: " + id));
    }
    
    /**
     * Get all child profiles accessible to the current user
     */
    @Transactional(readOnly = true)
    public List<ChildProfile> getChildProfiles(Authentication authentication) {
        String userEmail = authentication.getName();
        
        if (hasRole(authentication, UserRole.ADMIN)) {
            return childProfileRepository.findByActiveTrue();
        } else if (hasRole(authentication, UserRole.PARENT)) {
            return childProfileRepository.findByParentEmailAndActiveTrue(userEmail);
        } else if (hasRole(authentication, UserRole.TEACHER)) {
            return childProfileRepository.findByTeacherEmailAndActiveTrue(userEmail);
        }
        
        throw new UnauthorizedAccessException("Insufficient permissions to access child profiles");
    }
    
    /**
     * Update child profile
     */
    public ChildProfile updateChildProfile(Long id, UpdateChildProfileRequest request, Authentication authentication) {
        ChildProfile childProfile = childProfileRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Child profile not found with id: " + id));
        
        // Check access permissions
        validateAccess(childProfile, authentication);
        
        // Update only non-null fields
        if (request.getFirstName() != null) {
            childProfile.setFirstName(request.getFirstName());
        }
        
        if (request.getLastName() != null) {
            childProfile.setLastName(request.getLastName());
        }
        
        if (request.getAge() != null) {
            childProfile.setAge(request.getAge());
        }
        
        if (request.getNeurodivergences() != null) {
            childProfile.setNeurodivergences(request.getNeurodivergences());
        }
        
        if (request.getParentEmail() != null) {
            childProfile.setParentEmail(request.getParentEmail());
        }
        
        if (request.getTeacherEmail() != null) {
            childProfile.setTeacherEmail(request.getTeacherEmail());
        }
        
        if (request.getNotes() != null) {
            childProfile.setNotes(request.getNotes());
        }
        
        if (request.getActive() != null) {
            childProfile.setActive(request.getActive());
        }
        
        return childProfileRepository.save(childProfile);
    }
    
    /**
     * Soft delete child profile (set active = false)
     */
    public void deleteChildProfile(Long id, Authentication authentication) {
        ChildProfile childProfile = childProfileRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Child profile not found with id: " + id));
        
        // Check access permissions - only parents and admins can delete
        if (!hasRole(authentication, UserRole.ADMIN) && 
            !isParentOfChild(childProfile, authentication)) {
            throw new UnauthorizedAccessException("Insufficient permissions to delete this child profile");
        }
        
        childProfile.setActive(false);
        childProfileRepository.save(childProfile);
    }
    
    /**
     * Get child profiles by age range (admin/teacher only)
     */
    @Transactional(readOnly = true)
    public List<ChildProfile> getChildProfilesByAgeRange(Integer minAge, Integer maxAge, Authentication authentication) {
        if (!hasRole(authentication, UserRole.ADMIN) && !hasRole(authentication, UserRole.TEACHER)) {
            throw new UnauthorizedAccessException("Insufficient permissions to search by age range");
        }
        
        return childProfileRepository.findByAgeBetweenAndActiveTrue(minAge, maxAge);
    }
    
    // Helper methods for access control
    private void validateAccess(ChildProfile childProfile, Authentication authentication) {
        if (hasRole(authentication, UserRole.ADMIN)) {
            return; // Admins have access to all profiles
        }
        
        String userEmail = authentication.getName();
        
        if (hasRole(authentication, UserRole.PARENT)) {
            if (!userEmail.equals(childProfile.getParentEmail())) {
                throw new UnauthorizedAccessException("Parents can only access their own children's profiles");
            }
        } else if (hasRole(authentication, UserRole.TEACHER)) {
            if (!userEmail.equals(childProfile.getTeacherEmail())) {
                throw new UnauthorizedAccessException("Teachers can only access profiles of their assigned students");
            }
        } else {
            throw new UnauthorizedAccessException("Insufficient permissions to access this child profile");
        }
    }
    
    private boolean hasRole(Authentication authentication, UserRole role) {
        return authentication.getAuthorities().contains(new SimpleGrantedAuthority(role.getAuthority()));
    }
    
    private boolean isParentOfChild(ChildProfile childProfile, Authentication authentication) {
        return hasRole(authentication, UserRole.PARENT) && 
               authentication.getName().equals(childProfile.getParentEmail());
    }
}