package com.auth.api.framework.access.adapter.port.out.persistence.repository;

import com.auth.api.framework.access.adapter.port.out.persistence.entity.LinkEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpringLinkDataRepository extends JpaRepository<LinkEntity, Long> {

    List<LinkEntity> findAllByOrderByNameAsc();

    List<LinkEntity> findAllByActiveTrueOrderByNameAsc();
}
