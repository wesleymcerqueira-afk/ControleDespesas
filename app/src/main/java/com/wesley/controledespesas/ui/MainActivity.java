package com.wesley.controledespesas.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.wesley.controledespesas.R;
import com.wesley.controledespesas.dao.DespesaDao;
import com.wesley.controledespesas.model.Despesa;
import com.wesley.controledespesas.validator.DespesaValidator;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Tela principal contendo o resumo financeiro, filtro mensal, busca por descrição ou ID, abas de filtro e lista de despesas (RF03, RF04, RF06, RF08).
 */
public class MainActivity extends AppCompatActivity implements DespesaAdapter.OnDespesaActionListener {

    private DespesaDao despesaDao;
    private DespesaValidator validator;
    private DespesaAdapter adapter;

    private TextView tvValorTotal, tvLabelTotal;
    private EditText etBusca;
    private TabLayout tabLayoutCategorias;

    private int abaSelecionada = 0; // 0 = Todas, 1 = Essenciais, 2 = Lazer & Outros
    private String mesAnoSelecionado = "TODOS";
    private final NumberFormat moedaFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        despesaDao = new DespesaDao(this);
        validator = new DespesaValidator();

        tvValorTotal = findViewById(R.id.tvValorTotal);
        tvLabelTotal = findViewById(R.id.tvLabelTotal);
        etBusca = findViewById(R.id.etBusca);
        tabLayoutCategorias = findViewById(R.id.tabLayoutCategorias);

        RecyclerView rvDespesas = findViewById(R.id.rvDespesas);
        rvDespesas.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DespesaAdapter(new ArrayList<>(), this);
        rvDespesas.setAdapter(adapter);

        MaterialButton btnRelatorio = findViewById(R.id.btnRelatorio);
        btnRelatorio.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ResumoCategoriasActivity.class)));

        ExtendedFloatingActionButton fabNovaDespesa = findViewById(R.id.fabNovaDespesa);
        fabNovaDespesa.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, FormularioDespesaActivity.class)));

        // Ao tocar no título do total ("TOTAL GERAL ▾"), abre o seletor de mês/ano
        tvLabelTotal.setOnClickListener(v -> abrirSeletorMes());

        configurarAbas();
        configurarBusca();
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizarTela();
    }

    private void abrirSeletorMes() {
        List<Despesa> todasNoBanco = despesaDao.listar("");
        List<String> opcoes = new ArrayList<>();
        opcoes.add("TODOS");

        for (Despesa d : todasNoBanco) {
            String data = d.getData(); // Formato esperado: DD/MM/AAAA
            if (data != null && data.length() == 10) {
                String mesAno = data.substring(3); // Extrai "MM/AAAA"
                if (!opcoes.contains(mesAno)) {
                    opcoes.add(mesAno);
                }
            }
        }

        String[] itensExibicao = new String[opcoes.size()];
        itensExibicao[0] = "Todos os meses (Histórico completo)";
        for (int i = 1; i < opcoes.size(); i++) {
            itensExibicao[i] = "Mês " + opcoes.get(i);
        }

        new AlertDialog.Builder(this)
                .setTitle("Filtrar Período")
                .setItems(itensExibicao, (dialog, which) -> {
                    mesAnoSelecionado = opcoes.get(which);
                    atualizarTela();
                })
                .show();
    }

    private void configurarAbas() {
        tabLayoutCategorias.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                abaSelecionada = tab.getPosition();
                atualizarTela();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
    }

    private void configurarBusca() {
        etBusca.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                atualizarTela();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void atualizarTela() {
        String termoBusca = etBusca.getText().toString().trim();
        List<Despesa> todas = new ArrayList<>();

        // Verifica se a busca é numérica (ex: "1", "12" ou "#1") para pesquisar direto pelo ID no banco
        String termoLimpo = termoBusca.startsWith("#") ? termoBusca.substring(1).trim() : termoBusca;
        if (!termoLimpo.isEmpty() && termoLimpo.matches("\\d+")) {
            try {
                int idBuscado = Integer.parseInt(termoLimpo);
                Despesa encontrada = despesaDao.buscarPorId(idBuscado);
                if (encontrada != null) {
                    todas.add(encontrada);
                }
            } catch (NumberFormatException ignored) {
                // Caso o número ultrapasse o limite de Integer, retorna lista vazia sem travar
            }
        } else {
            todas = despesaDao.listar(termoBusca);
        }

        // Aplica o filtro de mês/ano selecionado
        todas = validator.filtrarPorMesAno(todas, mesAnoSelecionado);

        List<Despesa> filtradas = new ArrayList<>();
        for (Despesa d : todas) {
            boolean isEssencial = validator.isCategoriaEssencial(d.getCategoria());
            if (abaSelecionada == 0) {
                filtradas.add(d);
            } else if (abaSelecionada == 1 && isEssencial) {
                filtradas.add(d);
            } else if (abaSelecionada == 2 && !isEssencial) {
                filtradas.add(d);
            }
        }

        adapter.atualizarLista(filtradas);

        double total = validator.calcularTotal(filtradas);
        tvValorTotal.setText(moedaFormat.format(total));

        todas = validator.filtrarPorMesAno(todas, mesAnoSelecionado);

        String sufixoPeriodo = mesAnoSelecionado.equals("TODOS") ? "" : " (" + mesAnoSelecionado + ")";
        if (abaSelecionada == 0) {
            tvLabelTotal.setText("TOTAL GERAL" + sufixoPeriodo + " ▾");
        } else if (abaSelecionada == 1) {
            tvLabelTotal.setText("TOTAL ESSENCIAIS" + sufixoPeriodo + " ▾");
        } else {
            tvLabelTotal.setText("TOTAL LAZER & OUTROS" + sufixoPeriodo + " ▾");
        }
    }

    @Override
    public void onDetalhesClick(Despesa despesa) {
        Intent intent = new Intent(this, DetalhesDespesaActivity.class);
        intent.putExtra("DESPESA_ID", despesa.getId());
        startActivity(intent);
    }

    @Override
    public void onEditarClick(Despesa despesa) {
        Intent intent = new Intent(this, FormularioDespesaActivity.class);
        intent.putExtra("DESPESA_ID", despesa.getId());
        startActivity(intent);
    }

    @Override
    public void onExcluirClick(Despesa despesa) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar Exclusão")
                .setMessage("Deseja realmente excluir a despesa \"" + despesa.getDescricao() + "\"?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    boolean removido = despesaDao.excluir(despesa.getId());
                    if (removido) {
                        Toast.makeText(this, "Despesa excluída com sucesso.", Toast.LENGTH_SHORT).show();
                        atualizarTela();
                    } else {
                        Toast.makeText(this, "Erro ao excluir despesa.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}