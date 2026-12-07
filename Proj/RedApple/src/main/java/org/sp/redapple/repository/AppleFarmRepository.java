package org.sp.redapple.repository;

import org.sp.redapple.model.AppleFarm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AppleFarmRepository extends JpaRepository<AppleFarm, Long> {
}
