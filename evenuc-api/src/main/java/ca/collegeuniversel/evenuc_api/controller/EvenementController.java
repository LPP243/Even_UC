package ca.collegeuniversel.evenuc_api.controller;

import ca.collegeuniversel.evenuc_api.dto.CategorieResponse;
import ca.collegeuniversel.evenuc_api.dto.EvenementRequest;
import ca.collegeuniversel.evenuc_api.dto.EvenementResponse;
import ca.collegeuniversel.evenuc_api.service.EvenementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class EvenementController {

    private final EvenementService evenementService;

    public EvenementController(EvenementService evenementService) {
        this.evenementService = evenementService;
    }

    @GetMapping("/categories")
    public ResponseEntity<List<CategorieResponse>> categories() {
        return ResponseEntity.ok(evenementService.listerCategories());
    }

    @GetMapping("/evenements")
    public ResponseEntity<List<EvenementResponse>> listePublic(
            @RequestParam(required = false) Integer categorie,
            @RequestParam(required = false) String recherche) {
        return ResponseEntity.ok(evenementService.listerEvenementsPublics(categorie, recherche));
    }

    @GetMapping("/evenements/{id}")
    public ResponseEntity<EvenementResponse> detail(@PathVariable Integer id) {
        return ResponseEntity.ok(evenementService.obtenirEvenement(id));
    }

    @GetMapping("/organisateur/evenements")
    @PreAuthorize("hasRole('ORGANISATEUR')")
    public ResponseEntity<List<EvenementResponse>> mesEvenements(Authentication auth) {
        return ResponseEntity.ok(evenementService.listerMesEvenements(auth.getName()));
    }

    @PostMapping("/evenements")
    @PreAuthorize("hasRole('ORGANISATEUR')")
    public ResponseEntity<EvenementResponse> creer(
            @Valid @RequestBody EvenementRequest req,
            Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(evenementService.creerEvenement(req, auth.getName()));
    }

    @PutMapping("/evenements/{id}")
    @PreAuthorize("hasRole('ORGANISATEUR')")
    public ResponseEntity<EvenementResponse> modifier(
            @PathVariable Integer id,
            @Valid @RequestBody EvenementRequest req,
            Authentication auth) {
        return ResponseEntity.ok(evenementService.modifierEvenement(id, req, auth.getName()));
    }

    @PatchMapping("/evenements/{id}/annuler")
    @PreAuthorize("hasRole('ORGANISATEUR')")
    public ResponseEntity<EvenementResponse> annuler(
            @PathVariable Integer id,
            Authentication auth) {
        return ResponseEntity.ok(evenementService.annulerEvenement(id, auth.getName()));
    }

    @DeleteMapping("/evenements/{id}")
    @PreAuthorize("hasRole('ORGANISATEUR')")
    public ResponseEntity<Void> supprimer(
            @PathVariable Integer id,
            Authentication auth) {
        evenementService.supprimerEvenement(id, auth.getName());
        return ResponseEntity.noContent().build();
    }
}