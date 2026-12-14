package com.example.projetfinal20;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.projetfinal20.network.ApiErrorParser;
import com.example.projetfinal20.ui.auth.AuthFragment;
import com.example.projetfinal20.ui.evenements.EvenementsFragment;
import com.example.projetfinal20.ui.inscriptions.MesInscriptionsFragment;
import com.example.projetfinal20.ui.organisateur.EvenementFormFragment;
import com.example.projetfinal20.ui.organisateur.MesEvenementsFragment;
import com.example.projetfinal20.ui.profil.ProfilFragment;
import com.example.projetfinal20.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private MaterialToolbar toolbar;
    private BottomNavigationView bottomNavigation;
    private boolean isRebuildingMenu = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        sessionManager = new SessionManager(this);
        toolbar = findViewById(R.id.toolbar_main);
        bottomNavigation = findViewById(R.id.bottom_navigation);

        bottomNavigation.setOnItemSelectedListener(item -> {
            if (isRebuildingMenu) {
                return true;
            }
            return navigateToItem(item.getItemId());
        });

        boolean redirectConnexion = getIntent() != null
                && getIntent().getBooleanExtra(ApiErrorParser.EXTRA_REDIRECT_CONNEXION, false);

        configureNavigationForCurrentRole(redirectConnexion);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent != null && intent.getBooleanExtra(ApiErrorParser.EXTRA_REDIRECT_CONNEXION, false)) {
            configureNavigationForCurrentRole(true);
        }
    }

    public void onSessionChanged() {
        configureNavigationForCurrentRole(false);
    }

    public void navigateToMesEvenements() {
        if (sessionManager.isOrganisateur()) {
            bottomNavigation.setSelectedItemId(R.id.nav_mes_evenements);
        }
    }

    private void configureNavigationForCurrentRole(boolean openConnexionIfVisitor) {
        isRebuildingMenu = true;
        bottomNavigation.getMenu().clear();

        int defaultItemId;
        if (sessionManager.isOrganisateur()) {
            bottomNavigation.inflateMenu(R.menu.menu_nav_organisateur);
            defaultItemId = R.id.nav_mes_evenements;
        } else if (sessionManager.isEtudiant()) {
            bottomNavigation.inflateMenu(R.menu.menu_nav_etudiant);
            defaultItemId = R.id.nav_evenements;
        } else {
            bottomNavigation.inflateMenu(R.menu.menu_nav_visiteur);
            defaultItemId = openConnexionIfVisitor ? R.id.nav_connexion : R.id.nav_evenements;
        }

        bottomNavigation.setSelectedItemId(defaultItemId);
        isRebuildingMenu = false;
        navigateToItem(defaultItemId);
    }

    private boolean navigateToItem(int itemId) {
        Fragment fragment;
        int titleRes;

        if (itemId == R.id.nav_evenements) {
            fragment = new EvenementsFragment();
            titleRes = R.string.evenements_titre;
        } else if (itemId == R.id.nav_connexion) {
            fragment = new AuthFragment();
            titleRes = R.string.nav_connexion;
        } else if (itemId == R.id.nav_mes_inscriptions) {
            fragment = new MesInscriptionsFragment();
            titleRes = R.string.mes_inscriptions_titre;
        } else if (itemId == R.id.nav_mes_evenements) {
            fragment = new MesEvenementsFragment();
            titleRes = R.string.mes_evenements_titre;
        } else if (itemId == R.id.nav_creer) {
            fragment = new EvenementFormFragment();
            titleRes = R.string.form_titre_creer;
        } else if (itemId == R.id.nav_profil) {
            fragment = new ProfilFragment();
            titleRes = R.string.profil_titre;
        } else {
            return false;
        }

        toolbar.setTitle(titleRes);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
        return true;
    }
}
