package md.club.sportiv;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Activity 1 – lista membrilor clubului, căutare, filtrare și statistică.
 */
public class MainActivity extends AppCompatActivity {

    public static final int REQUEST_ADD = 1;
    public static final int REQUEST_EDIT = 2;
    public static final int REQUEST_DETAILS = 3;

    private DatabaseHelper dbHelper;
    private final List<Member> allMembers = new ArrayList<>();
    private final List<Member> shownMembers = new ArrayList<>();
    private MemberAdapter adapter;

    private EditText editSearch;
    private Spinner spinnerFilter;
    private TextView textStats;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        editSearch = findViewById(R.id.editSearch);
        spinnerFilter = findViewById(R.id.spinnerFilter);
        textStats = findViewById(R.id.textStats);
        ListView listMembers = findViewById(R.id.listMembers);
        TextView textEmpty = findViewById(R.id.textEmpty);

        adapter = new MemberAdapter(this, shownMembers);
        listMembers.setAdapter(adapter);
        listMembers.setEmptyView(textEmpty);

        // Spinner pentru filtrarea după sport
        ArrayAdapter<CharSequence> filterAdapter = ArrayAdapter.createFromResource(this,
                R.array.sports_filter, android.R.layout.simple_spinner_item);
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(filterAdapter);
        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                applyFilter();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        // Căutare după nume sau telefon
        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        // Selectarea unui membru -> ecranul de detalii (transmitere date prin Intent)
        listMembers.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Member m = shownMembers.get(position);
                Intent intent = new Intent(MainActivity.this, DetailActivity.class);
                intent.putExtra("id", m.getId());
                intent.putExtra("name", m.getName());
                intent.putExtra("phone", m.getPhone());
                intent.putExtra("sport", m.getSport());
                startActivityForResult(intent, REQUEST_DETAILS);
            }
        });

        // Meniu contextual la apăsare lungă
        registerForContextMenu(listMembers);

        findViewById(R.id.buttonAdd).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openAddScreen();
            }
        });

        loadMembers();
    }

    private void openAddScreen() {
        Intent intent = new Intent(this, EditMemberActivity.class);
        startActivityForResult(intent, REQUEST_ADD);
    }

    /** Citește toți membrii din SQLite. */
    private void loadMembers() {
        allMembers.clear();
        allMembers.addAll(dbHelper.getAllMembers());
        applyFilter();
    }

    /** Filtrare după text și sport + recalcularea statisticii. */
    private void applyFilter() {
        String query = editSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        String sport = spinnerFilter.getSelectedItem() == null
                ? "Toate" : spinnerFilter.getSelectedItem().toString();

        shownMembers.clear();
        for (Member m : allMembers) {
            boolean matchText = query.isEmpty()
                    || m.getName().toLowerCase(Locale.ROOT).contains(query)
                    || (m.getPhone() != null && m.getPhone().contains(query));
            boolean matchSport = sport.equals("Toate") || sport.equals(m.getSport());
            if (matchText && matchSport) {
                shownMembers.add(m);
            }
        }
        adapter.notifyDataSetChanged();
        updateStats();
    }

    /** Indicatori: număr membri, activi, suma încasărilor. */
    private void updateStats() {
        int active = 0;
        double total = 0;
        for (Member m : shownMembers) {
            if (m.isActive()) active++;
            total += m.getTotalPrice();
        }
        textStats.setText(String.format(Locale.US,
                "Membri: %d   Activi: %d   Total abonamente: %.0f lei",
                shownMembers.size(), active, total));
    }

    // ---------- Meniul aplicației ----------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_add) {
            openAddScreen();
            return true;
        } else if (id == R.id.action_stats) {
            showStatistics();
            return true;
        } else if (id == R.id.action_about) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.app_name)
                    .setMessage("Evidența membrilor, antrenamentelor și abonamentelor unui club sportiv.\nVersiunea 1.0")
                    .setPositiveButton("OK", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showStatistics() {
        String[] sports = getResources().getStringArray(R.array.sports);
        StringBuilder sb = new StringBuilder();
        int trainingsWeek = 0;
        for (String s : sports) {
            int count = 0;
            for (Member m : allMembers) {
                if (s.equals(m.getSport())) count++;
            }
            sb.append(s).append(": ").append(count).append(" membri\n");
        }
        for (Member m : allMembers) {
            if (m.isActive()) trainingsWeek += m.getTrainingsPerWeek();
        }
        sb.append("\nAntrenamente pe săptămână (membri activi): ").append(trainingsWeek);
        new AlertDialog.Builder(this)
                .setTitle("Statistica clubului")
                .setMessage(sb.toString())
                .setPositiveButton("Închide", null)
                .show();
    }

    // ---------- Meniul contextual ----------

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.context_menu, menu);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        final Member m = shownMembers.get(info.position);
        int id = item.getItemId();
        if (id == R.id.action_edit) {
            Intent intent = new Intent(this, EditMemberActivity.class);
            intent.putExtra("id", m.getId());
            startActivityForResult(intent, REQUEST_EDIT);
            return true;
        } else if (id == R.id.action_delete) {
            confirmDelete(m);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    /** Ștergere cu confirmare (AlertDialog). */
    private void confirmDelete(final Member m) {
        new AlertDialog.Builder(this)
                .setTitle("Ștergere")
                .setMessage("Ștergeți membrul " + m.getName() + "?")
                .setPositiveButton("Da", (dialog, which) -> {
                    dbHelper.delete(m.getId());
                    Toast.makeText(this, "Membrul a fost șters", Toast.LENGTH_SHORT).show();
                    loadMembers();
                })
                .setNegativeButton("Nu", null)
                .show();
    }

    // ---------- Rezultatul din alte Activity ----------

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (data != null && data.hasExtra("message")) {
                Toast.makeText(this, data.getStringExtra("message"), Toast.LENGTH_SHORT).show();
            }
            loadMembers();
        }
    }
}
