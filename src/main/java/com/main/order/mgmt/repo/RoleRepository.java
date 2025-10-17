package com.main.order.mgmt.repo;

import java.util.Optional;

import com.main.order.mgmt.model.Role;

public interface RoleRepository extends BaseRepository<Role, Long>{
	
	Optional<Role> findByRoleName(String roleName);

}
