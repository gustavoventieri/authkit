package com.auth.api.framework.access.adapter.port.out.persistence.repository;

import com.auth.api.framework.access.adapter.port.out.persistence.entity.PermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface SpringPermissionDataRepository extends JpaRepository<PermissionEntity, Long> {

    Optional<PermissionEntity> findByName(String name);

    boolean existsByName(String name);

    List<PermissionEntity> findAllByNameIn(Collection<String> names);

    @Query(value = """
            select p.* from tb_permissions p
              join tb_user_permissions up on up.permission_id = p.id
             where up.user_id = :userId
             order by p.name
            """, nativeQuery = true)
    List<PermissionEntity> findByUserId(@Param("userId") String userId);

    @Modifying
    @Query(value = """
            insert into tb_user_permissions (user_id, permission_id)
            values (:userId, :permissionId)
            on conflict do nothing
            """, nativeQuery = true)
    void grantToUser(@Param("userId") String userId, @Param("permissionId") Long permissionId);

    @Modifying
    @Query(value = "delete from tb_user_permissions where user_id = :userId and permission_id = :permissionId",
            nativeQuery = true)
    void revokeFromUser(@Param("userId") String userId, @Param("permissionId") Long permissionId);
}
