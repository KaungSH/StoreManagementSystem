package com.store.services;

import java.io.IOException;
import java.util.List;
import java.math.BigDecimal;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.store.entities.Users;
import com.store.entities.enums.Role;
import com.store.exceptions.UserNotFoundException;
import com.store.mappers.UserMapper;
import com.store.models.UserProfileResponse;
import com.store.models.UsersEditModel;
import com.store.models.UsersModel;
import com.store.repositories.UsersRepository;
import com.store.utils.FileSaveUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsersService {

	private final UsersRepository userRepo;
	private final FileSaveUtil fileSaveUtil;

	public int editUser(UsersEditModel user) throws IOException {
		return userRepo.selfUpdate(user.getFullname(), fileSaveUtil.saveProfileImage(user.getProfileImage()),
				user.getUserId());
	}

	public int changeRole(UsersEditModel user) {
		if (user.getRole() == null || (user.getRole() != Role.STAFF && user.getRole() != Role.MANAGER)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role must be STAFF or MANAGER");
        }
        Users target = userRepo.findById(user.getUserId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (Boolean.TRUE.equals(target.getIsFired())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Fired employees cannot be modified");
        return userRepo.changeRole(user.getRole(), user.getUserId());
	}

	public int changeSalary(UsersEditModel user) {
		if (user.getSalary() == null || user.getSalary().compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Salary must be zero or greater");
        }
        Users target = userRepo.findById(user.getUserId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (Boolean.TRUE.equals(target.getIsFired())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Fired employees cannot be modified");
        return userRepo.changePay(user.getSalary(), user.getUserId());
	}

	public int changeActive(UsersEditModel user) {
		return userRepo.changeActive(user.getIsActive(), user.getUserId());
	}

	public UsersEditModel getEditById(String userId) {
		return UserMapper.toEdit(userRepo.findById(userId).orElseThrow(() -> new UserNotFoundException("User not Found --Id - " + userId)));
	}

	public List<UsersModel> getManagers() {
		return UserMapper.toModelList(userRepo.findByRole(Role.MANAGER));
	}

	public List<UsersModel> getStaff() {
		return UserMapper.toModelList(userRepo.findByRole(Role.STAFF));
	}


    public List<UsersModel> getEmployees() {
        return UserMapper.toModelList(
                userRepo.findByRoleInAndIsActiveTrueAndIsFiredFalse(List.of(Role.STAFF, Role.MANAGER)));
    }

    public List<UsersModel> getFiredEmployees() {
        return UserMapper.toModelList(userRepo.findByIsActiveFalse().stream()
                .filter(user -> Boolean.TRUE.equals(user.getIsFired())).toList());
    }

    public void fireEmployee(String userId) {
        Users target = userRepo.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (target.getRole() == Role.OWNER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An owner account cannot be fired here");
        }
        target.setIsActive(false);
        target.setIsFired(true);
        userRepo.save(target);
    }

    public void rehireEmployee(String userId) {
        Users target = userRepo.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (!Boolean.TRUE.equals(target.getIsFired())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Employee is not marked as fired");
        }
        if (target.getRole() == Role.OWNER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Owner accounts cannot be rehired here");
        }
        target.setIsFired(false);
        target.setIsActive(true);
        userRepo.save(target);
    }

	public UserProfileResponse getMyProfile(String email) {

		Users user = userRepo.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

		return new UserProfileResponse(user.getUserId(), user.getFullname(), user.getEmail(), user.getProfileImgPath());
	}

	public UserProfileResponse selfUpdate(String email, UsersEditModel model) throws IOException {

		Users user = userRepo.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

		// Validate fullname here, not on the shared model.
		if (model.getFullname() == null || model.getFullname().isBlank()) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Full name is required");
		}

		String fullname = model.getFullname().trim();

		if (fullname.length() > 50) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Full name must not exceed 50 characters");
		}

		user.setFullname(fullname);

		// Only replace the existing image when a new one is uploaded.
		if (model.getProfileImage() != null && !model.getProfileImage().isEmpty()) {

			String profileImgPath = fileSaveUtil.saveProfileImage(model.getProfileImage());

			user.setProfileImgPath(profileImgPath);
		}

		Users updatedUser = userRepo.save(user);

		return new UserProfileResponse(updatedUser.getUserId(), updatedUser.getFullname(), updatedUser.getEmail(), updatedUser.getProfileImgPath());
	}
	
	

}
