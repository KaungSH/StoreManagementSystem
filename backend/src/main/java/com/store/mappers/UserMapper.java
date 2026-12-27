package com.store.mappers;

import java.util.List;

import com.store.entities.Users;
import com.store.models.RegisterModel;
import com.store.models.UsersEditModel;
import com.store.models.UsersModel;

public class UserMapper {

    public static Users fromModel(UsersModel model) {

        Users user = new Users();

        user.setUserId(model.getUserId());
        user.setFullname(model.getFullname());
        user.setEmail(model.getEmail());
        user.setPassword(model.getPassword());
        user.setProfileImgPath(model.getProfileImgPath());
        user.setSalary(model.getSalary());
        user.setRole(model.getRole());
        user.setIsActive(model.getIsActive());

        return user;
    }

    public static UsersModel toModel(Users user) {

        UsersModel model = new UsersModel();

        model.setUserId(user.getUserId());
        model.setFullname(user.getFullname());
        model.setEmail(user.getEmail());

        // Never expose passwords in API responses.
        model.setPassword(null);

        model.setProfileImgPath(user.getProfileImgPath());
        model.setSalary(user.getSalary());
        model.setRole(user.getRole());
        model.setIsActive(user.getIsActive());
        model.setIsFired(user.getIsFired());

        model.setActivatedBy(user.getActivatedBy() != null ? user.getActivatedBy().getUserId() : null);

        return model;
    }
    
    public static List<UsersModel> toModelList(List<Users> users) {
    	return users.stream().map(UserMapper::toModel).toList();
    }

    public static RegisterModel toRegister(Users user) {

        RegisterModel model = new RegisterModel();

        model.setFullName(user.getFullname());
        model.setEmail(user.getEmail());
        model.setPassword(null);

        return model;
    }

    public static Users fromRegister(RegisterModel model) {

        Users user = new Users();

        user.setFullname(model.getFullName());
        user.setEmail(model.getEmail());
        user.setPassword(model.getPassword());

        return user;
    }
    
    public static UsersEditModel toEdit(Users user) {
    	UsersEditModel edit = new UsersEditModel();
    	
    	edit.setFullname(user.getFullname());
    	edit.setUserId(user.getUserId());
    	edit.setProfileImgPath(user.getProfileImgPath());
    	edit.setRole(user.getRole());
    	edit.setSalary(user.getSalary());
    	edit.setIsActive(user.getIsActive());
    	
    	return edit;
    }
    
}