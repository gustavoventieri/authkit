package com.auth.api.framework.user.adapter.port.out;


import com.auth.api.framework.access.adapter.port.out.persistence.repository.SpringRoleDataRepository;
import com.auth.api.core.user.domain.UserDomain;
import com.auth.api.framework.user.adapter.cast.UserCast;
import com.auth.api.framework.user.adapter.port.out.persistence.SpringUserDataRepository;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepositoryAdapter implements UserAuthenticationPersistencePort {

    private final SpringUserDataRepository springUserDataRepository;
    private final SpringRoleDataRepository springRoleDataRepository;

    public UserRepositoryAdapter(
            SpringUserDataRepository springUserDataRepository,
            SpringRoleDataRepository springRoleDataRepository
    ) {
        this.springUserDataRepository = springUserDataRepository;
        this.springRoleDataRepository = springRoleDataRepository;
    }

    @Override
    public Optional<UserDomain> findByEmail(String email) {
        return springUserDataRepository.findByEmail(email).map(UserCast::toDomain);
    }

    @Override
    public UserDomain save(UserDomain userDomain) {
        return UserCast.toDomain(
                springUserDataRepository.save(UserCast.toEntity(
                        userDomain,
                        // Referência sem SELECT: a role já existe (veio do banco)
                        springRoleDataRepository.getReferenceById(userDomain.role().id())
                ))
        );
    }

    @Override
    public Optional<UserDomain> findById(String id) {
        return springUserDataRepository.findById(id).map(UserCast::toDomain);
    }
}
