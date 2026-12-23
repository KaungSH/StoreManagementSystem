package com.store.mappers;

import com.store.entities.Users;
import com.store.models.UsersModel;

public class UserMapper {
	
	public static Users toEntity(UsersModel model) {
		return new Users(model.getUserId(), model.getFullname(), model.getEmail(), model.getPassword(), model.getProfileImgPath(), model.getSalary(), model.getRole());
	}
	
	public static UsersModel toModel(Users user) {
		return new UsersModel(user.getUserId(), user.getFullName(), user.getEmail(), user.getPassword(), user.getProfileImgPath(), user.getSalary(), user.getRole());
	}

}
