package org.lms.controller;

import org.lms.model.Member;
import org.lms.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @GetMapping
    public ResponseEntity<Page<Member>> getAllMembers(Pageable pageable) {
        return ResponseEntity.ok(memberService.getAllActiveMembers(pageable));
    }

    @PostMapping(consumes = "application/json", produces = "application/json")
    public ResponseEntity<Member> registerMember(@RequestBody Member member) {
        return ResponseEntity.status(201).body(memberService.createMember(member));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Member> updateMember(@PathVariable Integer id, @RequestBody Member memberDetails) {
        return ResponseEntity.ok(memberService.updateMember(id, memberDetails));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeMember(@PathVariable Integer id) {
        memberService.softDeleteMember(id);
        return ResponseEntity.noContent().build();
    }
}