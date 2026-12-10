# Controle de Despesas (Finança // Minimal)

# Controle de Despesas (Finança // Minimal)

* **Aluno:** Wesley Moreira Cerqueira
* **Turma:** [G101662]


Aplicativo Android nativo desenvolvido em **Java** com arquitetura em camadas, persistência local via **SQLite** e interface minimalista monocromática...

Aplicativo Android nativo desenvolvido em **Java** com arquitetura em camadas, persistência local via **SQLite** e interface minimalista monocromática (Preto, Branco e Grafite) baseada nos componentes **Material Design**.

---

## 1. Arquitetura do Projeto

O código-fonte está organizado no pacote `com.wesley.controledespesas` seguindo a separação de responsabilidades:

* **`model/Despesa.java`**: Entidade de domínio representando um lançamento financeiro (`id`, `descricao`, `valor`, `categoria`, `data`).
* **`exception/DespesaInvalidaException.java`**: Exceção verificada customizada para violações de regras de negócio.
* **`validator/DespesaValidator.java`**: Camada de regras de negócio responsável pela validação de entradas, soma de totais, classificação de despesas essenciais e verificação de teto mensal.
* **`dao/DatabaseHelper.java` & `dao/DespesaDao.java`**: Camada de persistência SQLite utilizando `SQLiteOpenHelper`, `ContentValues` e consultas parametrizadas (`?`) para prevenção contra SQL Injection.
* **`ui/`**: Camada de apresentação composta por 5 *Activities* e 1 *RecyclerView Adapter*:
    1. `SplashActivity`: Tela de apresentação inicial e acesso ao painel.
    2. `MainActivity`: Painel principal com totalizador dinâmico, busca em tempo real, abas de filtro (`Todas`, `Essenciais`, `Lazer & Outros`) via `TabLayout` e listagem via `RecyclerView`.
    3. `FormularioDespesaActivity`: Cadastro e edição de despesas com validação de campos.
    4. `DetalhesDespesaActivity`: Visualização detalhada de um registro buscado por `ID` com ações de edição e exclusão confirmada.
    5. `ResumoCategoriasActivity`: Consolidação de gastos por categoria e monitoramento de meta mensal persistida via `SharedPreferences`.

---

## 2. Requisitos Funcionais e Matriz de Rastreabilidade

| Código | Requisito Funcional | Classes / Layouts Envolvidos | Caso de Teste |
| :--- | :--- | :--- | :--- |
| **RF01** | Exibir tela de abertura minimalista e navegar para o painel principal via `Intent` explícita. | `SplashActivity`, `activity_splash.xml` | `CT01` |
| **RF02** | Permitir o cadastro de novas despesas validando descrição, valor positivo, categoria e data (`DD/MM/AAAA`). | `FormularioDespesaActivity`, `DespesaValidator`, `DespesaDao` | `CT02` |
| **RF03** | Listar despesas cadastradas em ordem decrescente e filtrar por abas (`Todas`, `Essenciais`, `Lazer & Outros`). | `MainActivity`, `DespesaAdapter`, `DespesaDao` | `CT03` |
| **RF04** | Exibir os detalhes completos de uma despesa selecionada buscando-a pelo seu `ID` no SQLite. | `DetalhesDespesaActivity`, `DespesaDao.buscarPorId()` | `CT04` |
| **RF05** | Permitir a edição de despesas existentes preenchendo o formulário com os dados atuais do banco. | `FormularioDespesaActivity`, `DespesaDao.atualizar()` | `CT05` |
| **RF06** | Excluir despesas mediante diálogo de confirmação (`AlertDialog`), atualizando a listagem e os totais. | `MainActivity`, `DetalhesDespesaActivity`, `DespesaDao.excluir()` | `CT06` |
| **RF07** | Calcular gastos consolidados por categoria e alertar caso o teto mensal definido seja ultrapassado. | `ResumoCategoriasActivity`, `DespesaValidator.verificarMetaEstourada()` | `CT07` |
| **RF08** | Filtrar despesas em tempo real por trecho da descrição utilizando consultas SQL parametrizadas. | `MainActivity`, `DespesaDao.listar(filtroTexto)` | `CT08` |

---

## 3. Testes Unitários (JUnit 4)

A suíte automatizada localizada em `app/src/test/java/com/wesley/controledespesas/DespesaValidatorTest.java` valida:
* Aceitação de objetos `Despesa` íntegros;
* Lançamento de `DespesaInvalidaException` para objeto nulo, descrição com menos de 3 caracteres, valor zero/negativo e data fora do padrão `DD/MM/AAAA`;
* Cálculo preciso de somatórios em listas preenchidas, vazias e nulas;
* Classificação de categorias essenciais (`Moradia`, `Alimentação`, `Saúde`);
* Comparação entre gasto acumulado e teto mensal.

---

## 4. Relato de Depuração e Correção de Defeito

* **Sintoma observado:** Ao digitar valores decimais utilizando vírgula como separador (ex.: `120,50`) no formulário de cadastro e edição (`FormularioDespesaActivity`), o aplicativo rejeitava a entrada ou lançava `NumberFormatException` durante a conversão via `Double.parseDouble()`.
* **Diagnóstico com o Debugger:** Foi inserido um *breakpoint* no método `salvarDespesa()` da classe `FormularioDespesaActivity`. Ao inspecionar a variável `valorTexto` na aba *Variables* do Android Studio durante a execução passo a passo (*Step Over*), constatou-se que o teclado numérico em português enviava a string `"120,50"`, incompatível com o formato padrão ponto flutuante do Java.
* **Correção aplicada:** Normalização da entrada textual antes do *parsing* numérico (`etValor.getText().toString().replace(",", ".")`), garantindo compatibilidade tanto com ponto quanto com vírgula sem perda de precisão.