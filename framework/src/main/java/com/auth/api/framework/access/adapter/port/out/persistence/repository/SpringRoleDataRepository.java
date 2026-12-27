package com.auth.api.framework.access.adapter.port.out.persistence.repository;

import com.auth.api.framework.access.adapter.port.out.persistence.entity.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface SpringRoleDataRepository extends JpaRepository<RoleEntity, Long> {

    Optional<RoleEntity> findByName(String name);

    boolean existsByName(String name);

    List<RoleEntity> findAllByNameIn(Collection<String> names);
}
