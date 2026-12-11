package md.club.sportiv;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Date;
import java.util.Locale;

/**
 * Activity 3 – detaliile membrului: abonament, zile rămase, modificare, ștergere.
 */
public class DetailActivity extends AppCompatActivity {

    private static final int REQUEST_EDIT = 10;

    private DatabaseHelper dbHelper;
    private long memberId;
    private boolean changed = false;

    private ImageView imageSport;
    private TextView textName, textPhone, textDetails, textExpiry, textPrice;
    private ProgressBar progressSubscription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        setTitle("Detalii membru");

        dbHelper = new DatabaseHelper(this);

        imageSport = findViewById(R.id.imageSport);
        textName = findViewById(R.id.textName);
        textPhone = findViewById(R.id.textPhone);
        textDetails = findViewById(R.id.textDetails);
        textExpiry = findViewById(R.id.textExpiry);
        textPrice = findViewById(R.id.textPrice);
        progressSubscription = findViewById(R.id.progressSubscription);
        Button buttonEdit = findViewById(R.id.buttonEdit);
        Button buttonDelete = findViewById(R.id.buttonDelete);
        Button buttonRenew = findViewById(R.id.buttonRenew);
        Button buttonBack = findViewById(R.id.buttonBack);

        // Recepționarea datelor transmise prin Intent
        Intent intent = getIntent();
        memberId = intent.getLongExtra("id", -1);
        textName.setText(intent.getStringExtra("name"));
        textPhone.setText("Telefon: " + intent.getStringExtra("phone"));
        imageSport.setImageResource(SportUtils.iconFor(intent.getStringExtra("sport")));

        showMember();

        buttonEdit.setOnClickListener(v -> {
            Intent edit = new Intent(this, EditMemberActivity.class);
            edit.putExtra("id", memberId);
            startActivityForResult(edit, REQUEST_EDIT);
        });

        buttonRenew.setOnClickListener(v -> confirmRenew());
        buttonDelete.setOnClickListener(v -> confirmDelete());
        buttonBack.setOnClickListener(v -> goBack());
    }

    /** Citește membrul din baza de date și afișează informația completă. */
    private void showMember() {
        Member m = dbHelper.getMember(memberId);
        if (m == null) {
            Toast.makeText(this, "Membrul nu a fost găsit", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        textName.setText(m.getName());
        textPhone.setText("Telefon: " + m.getPhone());
        imageSport.setImageResource(SportUtils.iconFor(m.getSport()));

        StringBuilder sb = new StringBuilder();
        sb.append("Vârsta: ").append(m.getAge()).append(" ani\n");
        sb.append("Sport: ").append(m.getSport()).append("\n");
        sb.append("Abonament: ").append(m.getSubscription()).append("\n");
        sb.append("Data începerii: ").append(m.getStartDate()).append("\n");
        sb.append("Antrenamente/săptămână: ").append(m.getTrainingsPerWeek()).append("\n");
        sb.append("Servicii: ");
        if (!m.isSauna() && !m.isPersonalTrainer()) sb.append("—");
        if (m.isSauna()) sb.append("Saună ");
        if (m.isPersonalTrainer()) sb.append("Antrenor personal");
        sb.append("\nStatut: ").append(m.isActive() ? "activ" : "inactiv");
        textDetails.setText(sb.toString());

        Date exp = SportUtils.expiryDate(m);
        long days = SportUtils.daysLeft(m);
        String expText = exp == null ? "-" : SportUtils.formatDate(exp);
        if (days > 0) {
            textExpiry.setText("Expiră la: " + expText + "  (rămân " + days + " zile)");
        } else {
            textExpiry.setText("Abonamentul a expirat la " + expText);
        }
        progressSubscription.setProgress(SportUtils.usedPercent(m));

        int totalTrainings = m.getTrainingsPerWeek() * 4 * m.getMonths();
        textPrice.setText(String.format(Locale.US,
                "Cost: %.0f lei  •  ~%d antrenamente  •  %.1f lei/antrenament",
                m.getTotalPrice(), totalTrainings, m.getTotalPrice() / totalTrainings));
    }

    /** Reînnoirea abonamentului: data începerii devine azi. */
    private void confirmRenew() {
        final String[] options = {"Lunar", "Trimestrial", "Anual"};
        new AlertDialog.Builder(this)
                .setTitle("Reînnoire abonament (de azi)")
                .setItems(options, (dialog, which) -> {
                    Member m = dbHelper.getMember(memberId);
                    m.setSubscription(options[which]);
                    m.setStartDate(SportUtils.formatDate(new Date()));
                    m.setActive(true);
                    dbHelper.update(m);
                    changed = true;
                    showMember();
                    Toast.makeText(this, "Abonament reînnoit: " + options[which],
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Anulare", null)
                .show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Confirmare")
                .setMessage("Sigur doriți să ștergeți acest membru?")
                .setPositiveButton("Șterge", (dialog, which) -> {
                    dbHelper.delete(memberId);
                    Intent result = new Intent();
                    result.putExtra("message", "Membrul a fost șters");
                    setResult(RESULT_OK, result);
                    finish();
                })
                .setNegativeButton("Anulare", null)
                .show();
    }

    private void goBack() {
        setResult(changed ? RESULT_OK : RESULT_CANCELED);
        finish();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_EDIT && resultCode == RESULT_OK) {
            changed = true;
            showMember();
            if (data != null && data.hasExtra("message")) {
                Toast.makeText(this, data.getStringExtra("message"), Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        goBack();
        return true;
    }

    @Override
    public void onBackPressed() {
        setResult(changed ? RESULT_OK : RESULT_CANCELED);
        super.onBackPressed();
    }
}
