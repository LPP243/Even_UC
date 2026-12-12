package ca.collegeuniversel.evenuc_api.controller;

import ca.collegeuniversel.evenuc_api.dto.InscriptionResponse;
import ca.collegeuniversel.evenuc_api.dto.StatutInscriptionRequest;
import ca.collegeuniversel.evenuc_api.service.InscriptionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class InscriptionController {

    private final InscriptionService inscriptionService;

    public InscriptionController(InscriptionService inscriptionService) {
        this.inscriptionService = inscriptionService;
    }

    @PostMapping("/evenements/{id}/inscriptions")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<InscriptionResponse> inscrire(
            @PathVariable Integer id,
            Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inscriptionService.demanderInscription(id, auth.getName()));
    }

    @GetMapping("/moi/inscriptions")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<List<InscriptionResponse>> mesInscriptions(Authentication auth) {
        return ResponseEntity.ok(inscriptionService.mesInscriptions(auth.getName()));
    }

    @GetMapping("/evenements/{id}/inscriptions")
    @PreAuthorize("hasRole('ORGANISATEUR')")
    public ResponseEntity<List<InscriptionResponse>> inscritsEvenement(
            @PathVariable Integer id,
            Authentication auth) {
        return ResponseEntity.ok(inscriptionService.inscriptionsPourEvenement(id, auth.getName()));
    }

    @PatchMapping("/inscriptions/{id}/statut")
    @PreAuthorize("hasAnyRole('ETUDIANT', 'ORGANISATEUR')")
    public ResponseEntity<InscriptionResponse> changerStatut(
            @PathVariable Integer id,
            @Valid @RequestBody StatutInscriptionRequest req,
            Authentication auth) {
        return ResponseEntity.ok(inscriptionService.changerStatut(id, req.statut(), auth.getName()));
    }
}