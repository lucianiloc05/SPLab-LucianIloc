package org.sp.redapple.repository;

import org.sp.redapple.model.BaseFarmElement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FarmElementRepository extends JpaRepository<BaseFarmElement, Long> {

    List<BaseFarmElement> findByParentId(Long parentId);
}
