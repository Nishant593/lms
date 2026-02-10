package org.lms.repository;

import org.lms.model.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Integer> {
    Page<Member> findByIsDeletedFalse(Pageable pageable);
    Optional<Member> findByEmail(String email);
}