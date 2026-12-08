package com.example.seminar04_1075;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ListaCalculatoareActivity extends AppCompatActivity {

    private CalculatorAdapter adapter;
    private final ArrayList<Calculator> listaAfisata = new ArrayList<>();
    private ArrayList<Calculator> listaPrimita;
    private int pozitieModificata = -1;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final ActivityResultLauncher<Intent> editCalculatorLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle bundle = result.getData().getExtras();
                    if (bundle != null) {
                        Calculator calculatorModificat = bundle.getParcelable(AddActivityCalculator.EXTRA_CALCULATOR);
                        if (calculatorModificat != null && pozitieModificata != -1) {
                            executor.execute(() -> {
                                AppDatabase.getInstance(getApplicationContext())
                                        .calculatorDao()
                                        .update(calculatorModificat);

                                handler.post(() -> {
                                    listaAfisata.set(pozitieModificata, calculatorModificat);
                                    adapter.notifyDataSetChanged();
                                    Toast.makeText(this, "Modificat cu succes în baza de date!", Toast.LENGTH_SHORT).show();
                                });
                            });
                        }
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_calculatoare);

        EditText etCauta = findViewById(R.id.et_cauta_model);
        Button btnCauta = findViewById(R.id.btn_cauta_model);
        ListView listView = findViewById(R.id.lv_calculatoare);

        listaPrimita = getIntent().getParcelableArrayListExtra("LISTA_CALCULATOARE");

        adapter = new CalculatorAdapter(listaAfisata, this, R.layout.item_calculator);
        listView.setAdapter(adapter);

        incarcaDateDinBazaDeDate();

        btnCauta.setOnClickListener(v -> {
            String modelCautat = etCauta.getText().toString().trim();
            if (modelCautat.isEmpty()) {
                incarcaDateDinBazaDeDate();
                return;
            }

            executor.execute(() -> {
                Calculator gasit = AppDatabase.getInstance(getApplicationContext())
                        .calculatorDao()
                        .getByModel(modelCautat);

                handler.post(() -> {
                    if (gasit != null) {
                        listaAfisata.clear();
                        listaAfisata.add(gasit);
                        adapter.notifyDataSetChanged();
                        Toast.makeText(this, "Găsit: " + gasit.getMarca() + " " + gasit.getModel(), Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Nu s-a găsit modelul: " + modelCautat, Toast.LENGTH_SHORT).show();
                    }
                });
            });
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            pozitieModificata = position;
            Calculator calculatorSelectat = listaAfisata.get(position);
            Intent intent = new Intent(ListaCalculatoareActivity.this, AddActivityCalculator.class);
            intent.putExtra(AddActivityCalculator.EXTRA_CALCULATOR, calculatorSelectat);
            editCalculatorLauncher.launch(intent);
        });

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Calculator calculatorDeSters = listaAfisata.get(position);
            executor.execute(() -> {
                AppDatabase.getInstance(getApplicationContext())
                        .calculatorDao()
                        .delete(calculatorDeSters);

                handler.post(() -> {
                    listaAfisata.remove(position);
                    if (listaPrimita != null) {
                        listaPrimita.remove(calculatorDeSters);
                    }
                    adapter.notifyDataSetChanged();
                    Toast.makeText(ListaCalculatoareActivity.this, "Elementul a fost șters din baza de date!", Toast.LENGTH_SHORT).show();
                });
            });
            return true;
        });
    }

    private void incarcaDateDinBazaDeDate() {
        executor.execute(() -> {
            CalculatorDao dao = AppDatabase.getInstance(getApplicationContext()).calculatorDao();

            dao.deleteScumpe(999999.0);

            List<Calculator> dinBazaDeDate = dao.getAll();

            handler.post(() -> {
                listaAfisata.clear();
                listaAfisata.addAll(dinBazaDeDate);

                if (listaPrimita != null) {
                    for (Calculator c : listaPrimita) {
                        boolean existaDeja = false;
                        for (Calculator dbCalc : dinBazaDeDate) {
                            if (dbCalc.getModel().equals(c.getModel())
                                    && dbCalc.getPret() == c.getPret()
                                    && dbCalc.getMarca().equals(c.getMarca())) {
                                existaDeja = true;
                                break;
                            }
                        }
                        if (!existaDeja) {
                            listaAfisata.add(c);
                        }
                    }
                }

                adapter.notifyDataSetChanged();
            });
        });
    }
}