package com.example.projetfinal20.ui.organisateur;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.projetfinal20.R;
import com.google.android.material.appbar.MaterialToolbar;

public class EvenementFormActivity extends AppCompatActivity {

    public static final String EXTRA_EVENEMENT_ID = "extra_form_evenement_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_evenement_form);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.form_activity_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int evenementId = getIntent().getIntExtra(EXTRA_EVENEMENT_ID, -1);
        boolean isModeEdition = evenementId > 0;

        MaterialToolbar toolbar = findViewById(R.id.toolbar_form);
        toolbar.setTitle(isModeEdition ? R.string.form_titre_modifier : R.string.form_titre_creer);
        toolbar.setNavigationOnClickListener(v -> finish());

        if (savedInstanceState == null) {
            EvenementFormFragment fragment = isModeEdition
                    ? EvenementFormFragment.newInstance(evenementId)
                    : new EvenementFormFragment();

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.form_fragment_container, fragment)
                    .commit();
        }
    }
}
