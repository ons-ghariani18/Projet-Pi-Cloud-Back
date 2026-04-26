package com.PodCarthage.FlexBidaya.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.PodCarthage.FlexBidaya.Entity.Role;
import com.PodCarthage.FlexBidaya.Interfaces.IRoleService;


@CrossOrigin(origins = "http://localhost:4200")

@RestController
public class RoleController {

	@Autowired
	IRoleService roleServ;
	@PostMapping("/addRole")
	public Role addRole(@RequestBody Role r)
	{
		return roleServ.addRole(r);
	}
	
}
