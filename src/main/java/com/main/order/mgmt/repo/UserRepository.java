package com.main.order.mgmt.repo;

import java.util.Optional;

import com.main.order.mgmt.model.UserEntity;

public interface UserRepository extends BaseRepository<UserEntity, Long>{
	
	Optional<UserEntity> findByUsername(String username);
}
