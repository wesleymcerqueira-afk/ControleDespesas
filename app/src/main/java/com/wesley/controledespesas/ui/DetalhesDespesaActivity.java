package com.wesley.controledespesas.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.wesley.controledespesas.R;
import com.wesley.controledespesas.dao.DespesaDao;
import com.wesley.controledespesas.model.Despesa;
import com.wesley.controledespesas.validator.DespesaValidator;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Tela que exibe os detalhes completos de uma despesa buscada pelo ID (RF04, RF06).
 */
public class DetalhesDespesaActivity extends AppCompatActivity {

    private DespesaDao despesaDao;
    private DespesaValidator validator;
    private long despesaId;
    private Despesa despesaAtual;

    private TextView tvDetalheId, tvDetalheValor, tvDetalheTipo, tvDetalheDescricao, tvDetalheCategoria, tvDetalheData;
    private final NumberFormat moedaFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhes_despesa);

        despesaDao = new DespesaDao(this);
        validator = new DespesaValidator();

        tvDetalheId = findViewById(R.id.tvDetalheId);
        tvDetalheValor = findViewById(R.id.tvDetalheValor);
        tvDetalheTipo = findViewById(R.id.tvDetalheTipo);
        tvDetalheDescricao = findViewById(R.id.tvDetalheDescricao);
        tvDetalheCategoria = findViewById(R.id.tvDetalheCategoria);
        tvDetalheData = findViewById(R.id.tvDetalheData);

        despesaId = getIntent().getLongExtra("DESPESA_ID", -1);

        MaterialButton btnEditar = findViewById(R.id.btnDetalheEditar);
        btnEditar.setOnClickListener(v -> {
            Intent intent = new Intent(this, FormularioDespesaActivity.class);
            intent.putExtra("DESPESA_ID", despesaId);
            startActivity(intent);
        });

        MaterialButton btnExcluir = findViewById(R.id.btnDetalheExcluir);
        btnExcluir.setOnClickListener(v -> confirmarExclusao());

        MaterialButton btnVoltar = findViewById(R.id.btnDetalheVoltar);
        btnVoltar.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarDetalhes();
    }

    private void carregarDetalhes() {
        despesaAtual = despesaDao.buscarPorId(despesaId);
        if (despesaAtual == null) {
            Toast.makeText(this, "Registro não encontrado.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvDetalheId.setText(String.format(Locale.getDefault(), "REGISTRO #%02d", despesaAtual.getId()));
        tvDetalheValor.setText(moedaFormat.format(despesaAtual.getValor()));
        tvDetalheDescricao.setText(despesaAtual.getDescricao());
        tvDetalheCategoria.setText(despesaAtual.getCategoria());
        tvDetalheData.setText(despesaAtual.getData());

        if (validator.isCategoriaEssencial(despesaAtual.getCategoria())) {
            tvDetalheTipo.setText("DESPESA ESSENCIAL");
        } else {
            tvDetalheTipo.setText("LAZER & OUTROS");
        }
    }

    private void confirmarExclusao() {
        if (despesaAtual == null) return;
        new AlertDialog.Builder(this)
                .setTitle("Confirmar Exclusão")
                .setMessage("Deseja excluir permanentemente \"" + despesaAtual.getDescricao() + "\"?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    if (despesaDao.excluir(despesaId)) {
                        Toast.makeText(this, "Registro excluído.", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Erro ao excluir registro.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}