package com.wesley.controledespesas.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.wesley.controledespesas.model.Despesa;

import java.util.ArrayList;
import java.util.List;

/**
 * Objeto de Acesso a Dados (DAO) responsável pelas operações CRUD da entidade Despesa no SQLite.
 */
public class DespesaDao {

    private static final String TAG = "DespesaDao";
    private final DatabaseHelper dbHelper;

    /**
     * Inicializa o DAO com o contexto da aplicação.
     *
     * @param context Contexto Android para acesso ao SQLiteOpenHelper.
     */
    public DespesaDao(Context context) {
        this.dbHelper = new DatabaseHelper(context);
    }

    /**
     * Insere uma nova despesa no banco de dados.
     *
     * @param despesa Objeto Despesa a ser persistido.
     * @return ID gerado pelo banco ou -1 em caso de falha.
     */
    public long inserir(Despesa despesa) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues values = preencherContentValues(despesa);
            return db.insertOrThrow(DatabaseHelper.TABLE_DESPESAS, null, values);
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao inserir despesa no banco de dados", e);
            return -1;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    /**
     * Atualiza os dados de uma despesa existente identificada pelo seu ID.
     *
     * @param despesa Objeto Despesa com os dados atualizados e ID válido.
     * @return true se a atualização afetou ao menos um registro; false em caso de erro.
     */
    public boolean atualizar(Despesa despesa) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            ContentValues values = preencherContentValues(despesa);
            String where = DatabaseHelper.COL_ID + " = ?";
            String[] whereArgs = {String.valueOf(despesa.getId())};
            int linhasAfetadas = db.update(DatabaseHelper.TABLE_DESPESAS, values, where, whereArgs);
            return linhasAfetadas > 0;
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao atualizar despesa ID: " + despesa.getId(), e);
            return false;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    /**
     * Exclui permanentemente uma despesa do banco de dados pelo seu ID.
     *
     * @param id Identificador único da despesa.
     * @return true se o registro foi removido; false caso contrário.
     */
    public boolean excluir(long id) {
        SQLiteDatabase db = null;
        try {
            db = dbHelper.getWritableDatabase();
            String where = DatabaseHelper.COL_ID + " = ?";
            String[] whereArgs = {String.valueOf(id)};
            int linhasRemovidas = db.delete(DatabaseHelper.TABLE_DESPESAS, where, whereArgs);
            return linhasRemovidas > 0;
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao excluir despesa ID: " + id, e);
            return false;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    /**
     * Busca uma despesa específica pelo seu identificador único.
     *
     * @param id ID da despesa procurada.
     * @return Objeto Despesa preenchido ou null se não encontrado.
     */
    public Despesa buscarPorId(long id) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            String selection = DatabaseHelper.COL_ID + " = ?";
            String[] selectionArgs = {String.valueOf(id)};
            cursor = db.query(
                    DatabaseHelper.TABLE_DESPESAS,
                    null,
                    selection,
                    selectionArgs,
                    null, null, null
            );

            if (cursor != null && cursor.moveToFirst()) {
                return extrairDespesaDoCursor(cursor);
            }
            return null;
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao buscar despesa por ID: " + id, e);
            return null;
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }
    }

    /**
     * Lista todas as despesas ou filtra por trecho da descrição usando parâmetros seguros.
     *
     * @param filtroTexto Texto opcional para filtrar pela descrição (vazio ou null lista tudo).
     * @return Lista de despesas ordenadas da mais recente para a mais antiga.
     */
    public List<Despesa> listar(String filtroTexto) {
        List<Despesa> lista = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = dbHelper.getReadableDatabase();
            String selection = null;
            String[] selectionArgs = null;

            if (filtroTexto != null && !filtroTexto.trim().isEmpty()) {
                selection = DatabaseHelper.COL_DESCRICAO + " LIKE ?";
                selectionArgs = new String[]{"%" + filtroTexto.trim() + "%"};
            }

            cursor = db.query(
                    DatabaseHelper.TABLE_DESPESAS,
                    null,
                    selection,
                    selectionArgs,
                    null, null,
                    DatabaseHelper.COL_ID + " DESC"
            );

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    lista.add(extrairDespesaDoCursor(cursor));
                } while (cursor.moveToNext());
            }
        } catch (SQLException e) {
            Log.e(TAG, "Erro ao listar despesas", e);
        } finally {
            if (cursor != null) cursor.close();
            if (db != null && db.isOpen()) db.close();
        }
        return lista;
    }

    private ContentValues preencherContentValues(Despesa despesa) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_DESCRICAO, despesa.getDescricao().trim());
        values.put(DatabaseHelper.COL_VALOR, despesa.getValor());
        values.put(DatabaseHelper.COL_CATEGORIA, despesa.getCategoria());
        values.put(DatabaseHelper.COL_DATA, despesa.getData().trim());
        return values;
    }

    private Despesa extrairDespesaDoCursor(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
        String descricao = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DESCRICAO));
        double valor = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_VALOR));
        String categoria = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CATEGORIA));
        String data = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATA));
        return new Despesa(id, descricao, valor, categoria, data);
    }
}