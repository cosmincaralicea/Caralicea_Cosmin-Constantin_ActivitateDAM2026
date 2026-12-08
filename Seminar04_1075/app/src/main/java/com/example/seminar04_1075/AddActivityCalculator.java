package com.example.seminar04_1075;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddActivityCalculator extends AppCompatActivity {

    public static final String EXTRA_CALCULATOR = "extra_calculator";

    private EditText modelEt, pretEt;
    private Spinner marcaSp;
    private RatingBar performantaRb;
    private CheckBox esteNouCb;
    private Switch garantieSw;
    private RadioGroup tipRg;
    private Button salveazaBtn;

    private Calculator calculatorDeEditat = null;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_calculator);

        modelEt = findViewById(R.id.model_et);
        pretEt = findViewById(R.id.pret_et);
        marcaSp = findViewById(R.id.marca_sp);
        performantaRb = findViewById(R.id.performanta_rb);
        esteNouCb = findViewById(R.id.esteNou_cb);
        garantieSw = findViewById(R.id.garantie_sw);
        tipRg = findViewById(R.id.tip_rg);
        salveazaBtn = findViewById(R.id.salveaza_btn);

        String[] marci = {"Asus", "Dell", "Lenovo", "Apple", "HP"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, marci);
        marcaSp.setAdapter(adapter);

        Intent intent = getIntent();
        if (intent.hasExtra(EXTRA_CALCULATOR)) {
            calculatorDeEditat = intent.getParcelableExtra(EXTRA_CALCULATOR);
            if (calculatorDeEditat != null) {
                modelEt.setText(calculatorDeEditat.getModel());
                pretEt.setText(String.valueOf(calculatorDeEditat.getPret()));

                for (int i = 0; i < marci.length; i++) {
                    if (marci[i].equals(calculatorDeEditat.getMarca())) {
                        marcaSp.setSelection(i);
                        break;
                    }
                }

                performantaRb.setRating(calculatorDeEditat.getPerformanta());
                esteNouCb.setChecked(calculatorDeEditat.isEsteNou());
                garantieSw.setChecked(calculatorDeEditat.isAreGarantie());

                if ("Desktop PC".equals(calculatorDeEditat.getTipSistem())) {
                    tipRg.check(R.id.desktop_rb);
                } else {
                    tipRg.check(R.id.laptop_rb);
                }
            }
        }

        salveazaBtn.setOnClickListener(v -> salveazaDate());
    }

    private void salveazaDate() {
        String model = modelEt.getText().toString().trim();
        String pretStr = pretEt.getText().toString().trim();

        if (model.isEmpty() || pretStr.isEmpty()) {
            Toast.makeText(this, "Completați modelul și prețul!", Toast.LENGTH_SHORT).show();
            return;
        }

        double pret = Double.parseDouble(pretStr);
        String marca = marcaSp.getSelectedItem().toString();
        float performanta = performantaRb.getRating();
        boolean esteNou = esteNouCb.isChecked();
        boolean areGarantie = garantieSw.isChecked();

        String tipSistem = "Laptop";
        if (tipRg.getCheckedRadioButtonId() == R.id.desktop_rb) {
            tipSistem = "Desktop PC";
        }

        Calculator calculator = new Calculator(model, pret, marca, performanta, esteNou, tipSistem, areGarantie);
        if (calculatorDeEditat != null) {
            calculator.setId(calculatorDeEditat.getId());
        }

        executor.execute(() -> {
            CalculatorDao dao = AppDatabase.getInstance(getApplicationContext()).calculatorDao();
            if (calculatorDeEditat == null) {

                dao.insert(calculator);
            } else {

                dao.update(calculator);
            }

            handler.post(() -> {
                Toast.makeText(this,
                        calculatorDeEditat == null ? "Salvat în baza de date!" : "Actualizat în baza de date!",
                        Toast.LENGTH_SHORT).show();

                Intent intent = new Intent();
                Bundle bundle = new Bundle();
                bundle.putParcelable(EXTRA_CALCULATOR, calculator);
                intent.putExtras(bundle);

                setResult(RESULT_OK, intent);
                finish();
            });
        });
    }
}