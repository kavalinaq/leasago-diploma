package com.laesago.backend.application;

import jakarta.persistence.LockModeType;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.Repository;

interface ApplicationRepository extends Repository<LeaseApplication, Long> {
  LeaseApplication save(LeaseApplication application);

  Optional<LeaseApplication> findByIdAndApplicantId(long id, long applicant);

  List<LeaseApplication> findByApplicantIdOrderByIdDesc(long applicant);

  List<LeaseApplication> findAllByOrderByIdDesc();

  List<LeaseApplication> findByStatusOrderByIdDesc(LeaseApplication.Status status);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select a from LeaseApplication a where a.id=:id")
  Optional<LeaseApplication> lockById(long id);
}
