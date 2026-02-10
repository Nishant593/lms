package org.lms.service;

import org.lms.model.Member;
import org.lms.repository.MemberRepository;
import org.lms.repository.BookRentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final BookRentRepository bookRentRepository;

    // 1. SELECT (Paginated & Filtered)
    public Page<Member> getAllActiveMembers(Pageable pageable) {
        return memberRepository.findByIsDeletedFalse(pageable);
    }

    public Member getMemberById(Integer id) {
        return memberRepository.findById(id)
                .filter(m -> !m.getIsDeleted())
                .orElseThrow(() -> new RuntimeException("Member not found or inactive"));
    }

    public List<Member> getMembersByIds(List<Integer> ids) {
        return memberRepository.findAllById(ids)
                .stream().filter(member -> !member.getIsDeleted()).collect(Collectors.toList());
    }

    // 2. CREATE
    @Transactional
    public Member createMember(Member member) {
        // Business Rule: Check if email is already taken by an active member
        memberRepository.findByEmail(member.getEmail())
                .ifPresent(m -> {
                    if (!m.getIsDeleted()) throw new RuntimeException("Email already exists");
                });

        member.setIsDeleted(false);
        return memberRepository.save(member);
    }

    // 3. UPDATE
    @Transactional
    public Member updateMember(Integer id, Member memberDetails) {
        Member existingMember = getMemberById(id);

        existingMember.setFirstName(memberDetails.getFirstName());
        existingMember.setLastName(memberDetails.getLastName());
        existingMember.setPhone(memberDetails.getPhone());
        existingMember.setEmail(memberDetails.getEmail());

        return memberRepository.save(existingMember);
    }

    // 4. SOFT DELETE with Business Validation
    @Transactional
    public void softDeleteMember(Integer id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Member not found"));

        // Business Rule: Cannot delete a member with active rentals
        boolean hasActiveRentals = bookRentRepository.existsByMemberMemberIdAndRentalReturnDateIsNull(id);
        if (hasActiveRentals) {
            throw new RuntimeException("Cannot delete member: They still have outstanding book rentals.");
        }

        member.setIsDeleted(true);
        member.setDeletedAt(LocalDateTime.now());
        memberRepository.save(member);
    }
}