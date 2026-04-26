package com.PodCarthage.FlexBidaya.Services;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.PodCarthage.FlexBidaya.Entity.User;
import com.PodCarthage.FlexBidaya.Interfaces.Iuserservice;
import com.PodCarthage.FlexBidaya.Repository.UserRepository;

@Service
public class UserServiceImpl implements Iuserservice {

    @Autowired
    UserRepository userRepository;

    @Override
    public Optional<User> getUserById(Long userId) {
        return userRepository.findById(userId);
    }

    @Override
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public List<User> getalluser() {
        return userRepository.findAll();
    }

    // Corrigé pour retourner un Optional cohérent avec le Repository
    public Optional<User> findUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public String generateResetToken() {
        return UUID.randomUUID().toString();
    }

    public boolean isPasswordAlreadyInUse(String password) {
        return userRepository.existsByPassword(password);
    }
}
