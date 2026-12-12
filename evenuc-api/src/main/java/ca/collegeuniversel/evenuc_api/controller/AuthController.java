package ca.collegeuniversel.evenuc_api.controller;

import ca.collegeuniversel.evenuc_api.dto.AuthResponse;
import ca.collegeuniversel.evenuc_api.dto.ConnexionRequest;
import ca.collegeuniversel.evenuc_api.dto.InscriptionRequest;
import ca.collegeuniversel.evenuc_api.dto.UtilisateurResponse;
import ca.collegeuniversel.evenuc_api.entity.Utilisateur;
import ca.collegeuniversel.evenuc_api.exception.ApiException;
import ca.collegeuniversel.evenuc_api.repository.UtilisateurRepository;
import ca.collegeuniversel.evenuc_api.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(
            UtilisateurRepository utilisateurRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/auth/inscription")
    public ResponseEntity<AuthResponse> inscription(@Valid @RequestBody InscriptionRequest req) {
        String courrielNormalise = req.courriel().trim().toLowerCase();
        if (utilisateurRepository.existsByCourriel(courrielNormalise)) {
            throw new ApiException(HttpStatus.CONFLICT, "Un compte existe déjà avec ce courriel");
        }

        Utilisateur user = new Utilisateur();
        user.setNom(req.nom().trim());
        user.setCourriel(courrielNormalise);
        user.setMotDePasse(passwordEncoder.encode(req.motDePasse()));
        user.setRole(req.role());

        Utilisateur saved = utilisateurRepository.save(user);
        String token = jwtService.generateToken(saved.getCourriel(), saved.getRole());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthResponse(token, "Bearer", saved.getNom(), saved.getRole()));
    }

    @PostMapping("/auth/connexion")
    public ResponseEntity<AuthResponse> connexion(@Valid @RequestBody ConnexionRequest req) {
        String courrielNormalise = req.courriel().trim().toLowerCase();
        Utilisateur user = utilisateurRepository.findByCourriel(courrielNormalise)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Courriel ou mot de passe invalide"));

        if (!passwordEncoder.matches(req.motDePasse(), user.getMotDePasse())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Courriel ou mot de passe invalide");
        }

        String token = jwtService.generateToken(user.getCourriel(), user.getRole());
        return ResponseEntity.ok(new AuthResponse(token, "Bearer", user.getNom(), user.getRole()));
    }

    @GetMapping("/moi")
    public ResponseEntity<UtilisateurResponse> moi(Authentication authentication) {
        String courriel = authentication.getName();
        Utilisateur user = utilisateurRepository.findByCourriel(courriel)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));

        return ResponseEntity.ok(new UtilisateurResponse(
                user.getId(),
                user.getNom(),
                user.getCourriel(),
                user.getRole(),
                user.getDateCreation()
        ));
    }
}