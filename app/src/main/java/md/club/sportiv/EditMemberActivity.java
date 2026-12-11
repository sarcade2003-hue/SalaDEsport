package md.club.sportiv;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Activity 2 – adăugarea sau modificarea unui membru.
 */
public class EditMemberActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private long memberId = -1;

    private EditText editName, editPhone, editAge;
    private Spinner spinnerSport;
    private RadioGroup radioSubscription;
    private CheckBox checkSauna, checkTrainer;
    private TextView textDate, textTrainings, textPrice;
    private SeekBar seekTrainings;
    private SwitchCompat switchActive;

    private String[] sports;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_member);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        sports = getResources().getStringArray(R.array.sports);

        editName = findViewById(R.id.editName);
        editPhone = findViewById(R.id.editPhone);
        editAge = findViewById(R.id.editAge);
        spinnerSport = findViewById(R.id.spinnerSport);
        radioSubscription = findViewById(R.id.radioSubscription);
        checkSauna = findViewById(R.id.checkSauna);
        checkTrainer = findViewById(R.id.checkTrainer);
        textDate = findViewById(R.id.textDate);
        textTrainings = findViewById(R.id.textTrainings);
        textPrice = findViewById(R.id.textPrice);
        seekTrainings = findViewById(R.id.seekTrainings);
        switchActive = findViewById(R.id.switchActive);
        Button buttonDate = findViewById(R.id.buttonDate);
        Button buttonSave = findViewById(R.id.buttonSave);
        Button buttonCancel = findViewById(R.id.buttonCancel);

        ArrayAdapter<String> sportAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, sports);
        sportAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSport.setAdapter(sportAdapter);

        // Prețul se recalculează la orice schimbare
        spinnerSport.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> p, View v, int pos, long id) {
                updatePrice();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> p) { }
        });
        radioSubscription.setOnCheckedChangeListener((group, checkedId) -> updatePrice());
        checkSauna.setOnCheckedChangeListener((b, isChecked) -> updatePrice());
        checkTrainer.setOnCheckedChangeListener((b, isChecked) -> updatePrice());
        switchActive.setOnCheckedChangeListener((b, isChecked) ->
                switchActive.setText(isChecked ? "Membru activ" : "Membru inactiv"));

        seekTrainings.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textTrainings.setText("Antrenamente pe săptămână: " + (progress + 1));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        buttonDate.setOnClickListener(v -> showDatePicker());
        buttonSave.setOnClickListener(v -> save());
        buttonCancel.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });

        // Modul: adăugare sau editare (id primit prin Intent)
        memberId = getIntent().getLongExtra("id", -1);
        if (memberId != -1) {
            setTitle("Modificare membru");
            fillForm(dbHelper.getMember(memberId));
        } else {
            setTitle("Membru nou");
            textDate.setText(SportUtils.formatDate(new Date()));
            seekTrainings.setProgress(2);
            textTrainings.setText("Antrenamente pe săptămână: 3");
            switchActive.setChecked(true);
            switchActive.setText("Membru activ");
        }
        updatePrice();
    }

    private void fillForm(Member m) {
        if (m == null) return;
        editName.setText(m.getName());
        editPhone.setText(m.getPhone());
        editAge.setText(String.valueOf(m.getAge()));
        for (int i = 0; i < sports.length; i++) {
            if (sports[i].equals(m.getSport())) spinnerSport.setSelection(i);
        }
        if ("Trimestrial".equals(m.getSubscription())) radioSubscription.check(R.id.radioQuarter);
        else if ("Anual".equals(m.getSubscription())) radioSubscription.check(R.id.radioYear);
        else radioSubscription.check(R.id.radioMonth);
        checkSauna.setChecked(m.isSauna());
        checkTrainer.setChecked(m.isPersonalTrainer());
        textDate.setText(m.getStartDate());
        seekTrainings.setProgress(m.getTrainingsPerWeek() - 1);
        textTrainings.setText("Antrenamente pe săptămână: " + m.getTrainingsPerWeek());
        switchActive.setChecked(m.isActive());
        switchActive.setText(m.isActive() ? "Membru activ" : "Membru inactiv");
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        Date current = SportUtils.parseDate(textDate.getText().toString());
        if (current != null) c.setTime(current);
        new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar chosen = Calendar.getInstance();
            chosen.set(year, month, day);
            textDate.setText(SportUtils.formatDate(chosen.getTime()));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private String selectedSubscription() {
        int id = radioSubscription.getCheckedRadioButtonId();
        if (id == R.id.radioQuarter) return "Trimestrial";
        if (id == R.id.radioYear) return "Anual";
        return "Lunar";
    }

    /** Construiește obiectul din valorile din formular. */
    private Member readForm() {
        Member m = new Member();
        m.setId(memberId);
        m.setName(editName.getText().toString().trim());
        m.setPhone(editPhone.getText().toString().trim());
        String age = editAge.getText().toString().trim();
        m.setAge(TextUtils.isEmpty(age) ? 0 : Integer.parseInt(age));
        m.setSport(spinnerSport.getSelectedItem().toString());
        m.setSubscription(selectedSubscription());
        m.setStartDate(textDate.getText().toString());
        m.setSauna(checkSauna.isChecked());
        m.setPersonalTrainer(checkTrainer.isChecked());
        m.setTrainingsPerWeek(seekTrainings.getProgress() + 1);
        m.setActive(switchActive.isChecked());
        return m;
    }

    private void updatePrice() {
        if (spinnerSport.getSelectedItem() == null) return;
        Member m = new Member();
        m.setSport(spinnerSport.getSelectedItem().toString());
        m.setSubscription(selectedSubscription());
        m.setSauna(checkSauna.isChecked());
        m.setPersonalTrainer(checkTrainer.isChecked());
        textPrice.setText(String.format(Locale.US, "Cost abonament: %.0f lei", m.getTotalPrice()));
    }

    /** Validarea datelor introduse. */
    private boolean validate() {
        boolean ok = true;
        String name = editName.getText().toString().trim();
        String phone = editPhone.getText().toString().trim();
        String age = editAge.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            editName.setError("Introduceți numele");
            ok = false;
        } else if (name.length() < 3) {
            editName.setError("Numele trebuie să aibă minim 3 caractere");
            ok = false;
        }

        if (TextUtils.isEmpty(phone)) {
            editPhone.setError("Introduceți telefonul");
            ok = false;
        } else if (!phone.matches("0\\d{8}")) {
            editPhone.setError("Format: 0XXXXXXXX (9 cifre)");
            ok = false;
        }

        if (TextUtils.isEmpty(age)) {
            editAge.setError("Introduceți vârsta");
            ok = false;
        } else {
            int a = Integer.parseInt(age);
            if (a < 6 || a > 90) {
                editAge.setError("Vârsta trebuie să fie între 6 și 90");
                ok = false;
            }
        }

        if (radioSubscription.getCheckedRadioButtonId() == -1) {
            textPrice.setError("Alegeți tipul abonamentului");
            ok = false;
        }
        return ok;
    }

    private void save() {
        if (!validate()) return;
        Member m = readForm();
        Intent result = new Intent();
        if (memberId == -1) {
            long newId = dbHelper.insert(m);
            result.putExtra("id", newId);
            result.putExtra("message", "Membrul " + m.getName() + " a fost adăugat");
        } else {
            dbHelper.update(m);
            result.putExtra("id", memberId);
            result.putExtra("message", "Datele au fost modificate");
        }
        // Returnarea rezultatului către Activity-ul apelant
        setResult(RESULT_OK, result);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        setResult(RESULT_CANCELED);
        finish();
        return true;
    }
}
