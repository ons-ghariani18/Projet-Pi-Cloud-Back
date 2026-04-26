package com.PodCarthage.FlexBidaya.Interfaces;

import java.util.List;
import java.util.Optional;

import com.PodCarthage.FlexBidaya.Entity.User;


public interface Iuserservice {
    Optional<User> getUserById(Long userId);
    public boolean isPasswordAlreadyInUse(String password) ;
	public List<User> getalluser() ;
	//public User addUserFile(Long id, MultipartFile file) throws IOException;
    void deleteUser(Long id);

}
