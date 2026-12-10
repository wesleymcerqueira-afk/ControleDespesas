package com.wesley.controledespesas.ui;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.wesley.controledespesas.R;
import com.wesley.controledespesas.dao.DespesaDao;
import com.wesley.controledespesas.model.Despesa;
import com.wesley.controledespesas.validator.DespesaValidator;

import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Tela de relatório consolidado por categoria e acompanhamento da meta mensal (RF07).
 */
public class ResumoCategoriasActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "FinancasPrefs";
    private static final String KEY_META = "meta_mensal";

    private DespesaDao despesaDao;
    private DespesaValidator validator;
    private SharedPreferences prefs;

    private TextView tvStatusMeta, tvResumoMetaValores, tvBreakdownCategorias;
    private EditText etMetaMensal;
    private final NumberFormat moedaFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resumo_categorias);

        despesaDao = new DespesaDao(this);
        validator = new DespesaValidator();
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        tvStatusMeta = findViewById(R.id.tvStatusMeta);
        tvResumoMetaValores = findViewById(R.id.tvResumoMetaValores);
        tvBreakdownCategorias = findViewById(R.id.tvBreakdownCategorias);
        etMetaMensal = findViewById(R.id.etMetaMensal);

        MaterialButton btnSalvarMeta = findViewById(R.id.btnSalvarMeta);
        btnSalvarMeta.setOnClickListener(v -> salvarNovaMeta());

        MaterialButton btnVoltar = findViewById(R.id.btnVoltarResumo);
        btnVoltar.setOnClickListener(v -> finish());

        atualizarRelatorio();
    }

    private void salvarNovaMeta() {
        String texto = etMetaMensal.getText().toString().replace(",", ".").trim();
        if (texto.isEmpty()) {
            Toast.makeText(this, "Digite um valor para a meta.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double novaMeta = Double.parseDouble(texto);
            if (novaMeta <= 0) {
                Toast.makeText(this, "A meta deve ser maior que zero.", Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.edit().putFloat(KEY_META, (float) novaMeta).apply();
            etMetaMensal.setText("");
            Toast.makeText(this, "Meta mensal atualizada!", Toast.LENGTH_SHORT).show();
            atualizarRelatorio();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Valor inválido.", Toast.LENGTH_SHORT).show();
        }
    }

    private void atualizarRelatorio() {
        List<Despesa> todas = despesaDao.listar(null);
        double totalGasto = validator.calcularTotal(todas);
        double metaAtual = prefs.getFloat(KEY_META, 2000.0f);

        boolean estourada = validator.verificarMetaEstourada(totalGasto, metaAtual);
        if (estourada) {
            tvStatusMeta.setText("ALERTA: Meta Ultrapassada");
        } else {
            tvStatusMeta.setText("Orçamento Dentro da Meta");
        }

        tvResumoMetaValores.setText("Gasto: " + moedaFormat.format(totalGasto) +
                " / Teto: " + moedaFormat.format(metaAtual));

        Map<String, Double> somaPorCategoria = new LinkedHashMap<>();
        somaPorCategoria.put("Alimentação", 0.0);
        somaPorCategoria.put("Moradia", 0.0);
        somaPorCategoria.put("Saúde", 0.0);
        somaPorCategoria.put("Transporte", 0.0);
        somaPorCategoria.put("Lazer", 0.0);
        somaPorCategoria.put("Outros", 0.0);

        for (Despesa d : todas) {
            double atual = somaPorCategoria.containsKey(d.getCategoria()) ? somaPorCategoria.get(d.getCategoria()) : 0.0;
            somaPorCategoria.put(d.getCategoria(), atual + d.getValor());
        }

        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Double> entry : somaPorCategoria.entrySet()) {
            sb.append("• ")
                    .append(entry.getKey())
                    .append(": ")
                    .append(moedaFormat.format(entry.getValue()))
                    .append("\n");
        }
        tvBreakdownCategorias.setText(sb.toString().trim());
    }
}