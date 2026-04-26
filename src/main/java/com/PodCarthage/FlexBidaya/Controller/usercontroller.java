package com.PodCarthage.FlexBidaya.Controller;

import java.util.List;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.PodCarthage.FlexBidaya.Entity.User;
import com.PodCarthage.FlexBidaya.Repository.UserRepository;
import com.PodCarthage.FlexBidaya.Services.UserServiceImpl;
import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class usercontroller {

	private final UserServiceImpl userServicee;
	private final UserRepository userRepository;

	@GetMapping("/{id}")
	public Optional<User> getUserById(@PathVariable Long id) {
		return userServicee.getUserById(id);
	}

	@GetMapping("/getalluser")
	public List<User> getalluser() {
		return userServicee.getalluser();
	}

	@GetMapping("/findByEmail")
	public ResponseEntity<User> findByEmail(@RequestParam String email) {
		// Corrigé pour utiliser l'Optional retourné par le Repository
		return userRepository.findByEmail(email)
				.map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public void deleteUser(@PathVariable Long id) {
		userServicee.deleteUser(id);
	}
}
