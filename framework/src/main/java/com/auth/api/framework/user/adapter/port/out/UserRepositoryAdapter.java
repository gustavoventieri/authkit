package com.auth.api.framework.user.adapter.port.out;


import com.auth.api.framework.access.adapter.port.out.persistence.repository.SpringRoleDataRepository;
import com.auth.api.core.user.domain.UserDomain;
import com.auth.api.framework.user.adapter.cast.UserCast;
import com.auth.api.framework.user.adapter.port.out.persistence.SpringUserDataRepository;
import com.auth.api.core.user.application.dto.UserPage;
import com.auth.api.core.user.application.port.out.UserAuthenticationPersistencePort;
import com.auth.api.core.user.application.port.out.UserListingPersistencePort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import com.auth.api.framework.user.adapter.port.out.persistence.UserEntity;

import java.util.Locale;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepositoryAdapter implements UserAuthenticationPersistencePort, UserListingPersistencePort {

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

    @Override
    public UserPage search(String search, int page, int size) {
        // Mais recentes primeiro; o id desempata para a ordem não mudar entre páginas
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("id")));
        Page<UserEntity> result = search == null
                ? springUserDataRepository.findPage(pageable)
                : springUserDataRepository.searchPage(likePattern(search), pageable);

        return new UserPage(
                result.getContent().stream().map(UserCast::toDomain).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    /** "50%_off" busca literalmente por 50%_off: o que o usuário digita nunca vira curinga do LIKE. */
    static String likePattern(String search) {
        String escaped = search.toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
