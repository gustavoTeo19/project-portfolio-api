package com.code.group.controller;

import com.code.group.dto.request.MemberCreateRequest;
import com.code.group.dto.response.MemberResponse;
import com.code.group.service.MockMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/external-api/members")
@RequiredArgsConstructor
@Tag(name = "External Member API (Mock)", description = "API externa mockada para gerenciamento de membros")
public class MockMemberController {

    private final MockMemberService mockMemberService;

    @PostMapping
    @Operation(summary = "Criar membro")
    public ResponseEntity<MemberResponse> create(@Valid @RequestBody MemberCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mockMemberService.create(request));
    }

    @GetMapping
    @Operation(summary = "Listar todos os membros")
    public ResponseEntity<List<MemberResponse>> findAll() {
        return ResponseEntity.ok(mockMemberService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar membro por ID")
    public ResponseEntity<MemberResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(mockMemberService.findById(id));
    }
}