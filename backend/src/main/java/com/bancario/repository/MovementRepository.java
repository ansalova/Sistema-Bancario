
package com.bancario.repository;

import com.bancario.entity.Movement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MovementRepository extends JpaRepository<Movement, Long> {

    List<Movement> findByAccount_IdOrderByMovementDateDesc(Long accountId);
}
