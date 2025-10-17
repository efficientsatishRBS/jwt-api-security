package com.main.order.mgmt.repo;

import java.util.Optional;

import com.main.order.mgmt.model.RefreshToken;
import com.main.order.mgmt.model.UserEntity;

public interface RefreshTokenRepository extends BaseRepository<RefreshToken, Long> {
	Optional<RefreshToken> findByToken(String token);

	void deleteAllByUser(UserEntity user);
}
