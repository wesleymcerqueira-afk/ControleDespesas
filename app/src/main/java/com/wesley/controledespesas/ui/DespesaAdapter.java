package com.wesley.controledespesas.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.wesley.controledespesas.R;
import com.wesley.controledespesas.model.Despesa;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Adapter responsável por vincular a lista de despesas aos cartões da RecyclerView.
 */
public class DespesaAdapter extends RecyclerView.Adapter<DespesaAdapter.DespesaViewHolder> {

    public interface OnDespesaActionListener {
        void onDetalhesClick(Despesa despesa);
        void onEditarClick(Despesa despesa);
        void onExcluirClick(Despesa despesa);
    }

    private List<Despesa> listaDespesas;
    private final OnDespesaActionListener listener;
    private final NumberFormat moedaFormat = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public DespesaAdapter(List<Despesa> listaDespesas, OnDespesaActionListener listener) {
        this.listaDespesas = listaDespesas;
        this.listener = listener;
    }

    public void atualizarLista(List<Despesa> novaLista) {
        this.listaDespesas = novaLista;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DespesaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_despesa, parent, false);
        return new DespesaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DespesaViewHolder holder, int position) {
        Despesa despesa = listaDespesas.get(position);
        holder.tvCategoria.setText(despesa.getCategoria().toUpperCase(Locale.ROOT));
        holder.tvDescricao.setText(despesa.getDescricao());
        holder.tvData.setText(despesa.getData());
        holder.tvValor.setText(moedaFormat.format(despesa.getValor()));

        holder.itemView.setOnClickListener(v -> listener.onDetalhesClick(despesa));
        holder.btnEditar.setOnClickListener(v -> listener.onEditarClick(despesa));
        holder.btnExcluir.setOnClickListener(v -> listener.onExcluirClick(despesa));
    }

    @Override
    public int getItemCount() {
        return listaDespesas != null ? listaDespesas.size() : 0;
    }

    static class DespesaViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoria, tvDescricao, tvData, tvValor, btnEditar, btnExcluir;

        public DespesaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoria = itemView.findViewById(R.id.tvItemCategoria);
            tvDescricao = itemView.findViewById(R.id.tvItemDescricao);
            tvData = itemView.findViewById(R.id.tvItemData);
            tvValor = itemView.findViewById(R.id.tvItemValor);
            btnEditar = itemView.findViewById(R.id.btnItemEditar);
            btnExcluir = itemView.findViewById(R.id.btnItemExcluir);
        }
    }
}