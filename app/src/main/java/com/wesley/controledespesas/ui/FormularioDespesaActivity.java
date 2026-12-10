package com.wesley.controledespesas.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.wesley.controledespesas.R;
import com.wesley.controledespesas.dao.DespesaDao;
import com.wesley.controledespesas.exception.DespesaInvalidaException;
import com.wesley.controledespesas.model.Despesa;
import com.wesley.controledespesas.validator.DespesaValidator;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Tela de cadastro e edição de despesas com validação de regras de negócio (RF02, RF05, RF08).
 */
public class FormularioDespesaActivity extends AppCompatActivity {

    private static final String[] CATEGORIAS = {
            "Alimentação", "Moradia", "Saúde", "Transporte", "Lazer", "Outros"
    };

    private TextInputEditText etDescricao, etValor, etData;
    private Spinner spCategoria;
    private TextView tvTituloFormulario;

    private DespesaDao despesaDao;
    private DespesaValidator validator;
    private long despesaIdEdicao = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario_despesa);

        despesaDao = new DespesaDao(this);
        validator = new DespesaValidator();

        tvTituloFormulario = findViewById(R.id.tvTituloFormulario);
        etDescricao = findViewById(R.id.etDescricao);
        etValor = findViewById(R.id.etValor);
        etData = findViewById(R.id.etData);
        spCategoria = findViewById(R.id.spCategoria);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, CATEGORIAS);
        spCategoria.setAdapter(spinnerAdapter);

        // Preenche data atual como sugestão inicial
        String dataHoje = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        etData.setText(dataHoje);

        // Verifica se recebeu ID para edição
        if (getIntent().hasExtra("DESPESA_ID")) {
            despesaIdEdicao = getIntent().getLongExtra("DESPESA_ID", -1);
            carregarDadosEdicao(despesaIdEdicao);
        }

        MaterialButton btnSalvar = findViewById(R.id.btnSalvarDespesa);
        btnSalvar.setOnClickListener(v -> salvarDespesa());

        MaterialButton btnCancelar = findViewById(R.id.btnCancelarForm);
        btnCancelar.setOnClickListener(v -> finish());
    }

    private void carregarDadosEdicao(long id) {
        Despesa despesa = despesaDao.buscarPorId(id);
        if (despesa == null) {
            Toast.makeText(this, "Registro não encontrado.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvTituloFormulario.setText("Editar Despesa");
        etDescricao.setText(despesa.getDescricao());
        etValor.setText(String.valueOf(despesa.getValor()));
        etData.setText(despesa.getData());

        for (int i = 0; i < CATEGORIAS.length; i++) {
            if (CATEGORIAS[i].equalsIgnoreCase(despesa.getCategoria())) {
                spCategoria.setSelection(i);
                break;
            }
        }
    }

    private void salvarDespesa() {
        String descricao = etDescricao.getText() != null ? etDescricao.getText().toString() : "";
        String valorTexto = etValor.getText() != null ? etValor.getText().toString().replace(",", ".") : "";
        String data = etData.getText() != null ? etData.getText().toString() : "";
        String categoria = spCategoria.getSelectedItem().toString();

        double valor = 0.0;
        if (!valorTexto.trim().isEmpty()) {
            try {
                valor = Double.parseDouble(valorTexto.trim());
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Informe um valor numérico válido.", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Despesa despesa = new Despesa(descricao, valor, categoria, data);

        try {
            validator.validar(despesa);

            if (despesaIdEdicao == -1) {
                long novoId = despesaDao.inserir(despesa);
                if (novoId != -1) {
                    Toast.makeText(this, "Despesa cadastrada com sucesso!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Falha ao gravar no banco de dados.", Toast.LENGTH_SHORT).show();
                }
            } else {
                despesa.setId(despesaIdEdicao);
                boolean atualizado = despesaDao.atualizar(despesa);
                if (atualizado) {
                    Toast.makeText(this, "Despesa atualizada com sucesso!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Falha ao atualizar registro.", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (DespesaInvalidaException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}