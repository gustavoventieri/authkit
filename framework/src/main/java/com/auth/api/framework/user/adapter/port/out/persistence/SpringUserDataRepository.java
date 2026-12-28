package com.auth.api.framework.user.adapter.port.out.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SpringUserDataRepository extends JpaRepository<UserEntity, String> {
    Optional<UserEntity> findByEmail(String email);

    boolean existsByRole_Id(Long roleId);

    /** A role vem no mesmo SELECT (sem uma consulta extra por usuário). */
    @EntityGraph(attributePaths = "role")
    @Query("SELECT u FROM UserEntity u")
    Page<UserEntity> findPage(Pageable pageable);

    /** pattern já vem em minúsculas, com % nas pontas e os curingas do usuário escapados com '\\'. */
    @EntityGraph(attributePaths = "role")
    @Query("""
            SELECT u FROM UserEntity u
            WHERE LOWER(u.email) LIKE :pattern ESCAPE '\\' OR LOWER(u.name) LIKE :pattern ESCAPE '\\'
            """)
    Page<UserEntity> searchPage(@Param("pattern") String pattern, Pageable pageable);
}
