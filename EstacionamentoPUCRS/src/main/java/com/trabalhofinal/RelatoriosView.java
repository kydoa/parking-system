package com.trabalhofinal;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;

@Route("relatorios")
public class RelatoriosView extends VerticalLayout {

    private RelatorioEstacionamento relatorio;

    private DatePicker dataInicio = new DatePicker("Data inicial");
    private DatePicker dataFim = new DatePicker("Data final");

    private TextField cpfField = new TextField("CPF do cliente");
    private TextField anoField = new TextField("Ano");
    private TextField mesField = new TextField("Mês (1-12)");

    // Grid genérica que usaremos para diversos tipos de dados
    private Grid<Object> grid = new Grid<>();

    public RelatoriosView() {
        setSpacing(true);
        setPadding(true);

        add(new H2("📊 Relatórios do Estacionamento"));


        // --- Carrega dados (cria um servico local, não altera o global) ---
        //CadastroClientes cadastro = new CadastroClientes();
        // carrega clientes do arquivo para o cadastro local
        //LeitorArquivos.carregaClientesLista("clientes-cadastro.txt", cadastro);
        // carrega entradas e cria um serviço local com registros
        //Map<String, LocalDateTime> entradas = LeitorArquivos.carregaDeEntradasMap("entradas-cadastro.txt");
        //ServicoDeEstacionamento servicoLocal = new ServicoDeEstacionamento();
        //servicoLocal.carregarEntradas(entradas, cadastro);

        // --- Carrega dados (cria um cadastro local) ---
        CadastroClientes cadastro = new CadastroClientes();
        LeitorArquivos.carregaClientesLista("clientes-cadastro.txt", cadastro);

// Carrega todas as entradas do arquivo
        Map<String, LocalDateTime> entradas = LeitorArquivos.carregaDeEntradasMap("entradas-cadastro.txt");

// Cria um mapa com TODOS os registros (históricos)
        Map<String, RegistroEstacionamento> todosRegistros = new HashMap<>();

        for (Map.Entry<String, LocalDateTime> entrada : entradas.entrySet()) {
            String placa = entrada.getKey();
            LocalDateTime horaEntrada = entrada.getValue();

            Cliente cliente = cadastro.getPorPlaca(placa);
            if (cliente != null) {
                RegistroEstacionamento registro = new RegistroEstacionamento(cliente, horaEntrada);
                registro.setPlaca(placa);
                todosRegistros.put(placa, registro);
            }
        }

// Agora inicializa o relatório com TODOS os registros
        relatorio = new RelatorioEstacionamento(cadastro, todosRegistros);

        // usa os dados carregados para inicializar o gerador de relatórios
        relatorio = new RelatorioEstacionamento(cadastro, todosRegistros);

        // --- Layouts ---
        HorizontalLayout datasLayout = new HorizontalLayout(dataInicio, dataFim);
        HorizontalLayout filtrosExtras = new HorizontalLayout(cpfField, anoField, mesField);

        Button btnEntradasPorTipo = new Button("Entradas por Tipo", e -> gerarRelatorioEntradasPorTipo());
        Button btnRelatorioUsuario = new Button("Relatório por Usuário", e -> gerarRelatorioUsuario());
        Button btnReceitaMensal = new Button("Receita Mensal", e -> gerarReceitaMensal());
        Button btnTempoMedio = new Button("Tempo Médio de Permanência", e -> gerarTempoMedio());
        Button btnEntradasDia = new Button("Entradas por Dia", e -> gerarEntradasPorDia());

        VerticalLayout botoes = new VerticalLayout(
                btnEntradasPorTipo,
                btnRelatorioUsuario,
                btnReceitaMensal,
                btnTempoMedio,
                btnEntradasDia
        );
        botoes.setSpacing(true);

        add(datasLayout, filtrosExtras, botoes, grid);
    }

    // ================================================================
    // 1. RELATÓRIO — Entradas por tipo (usa Grid<Map.Entry<String,Long>>)
    // ================================================================
    private void gerarRelatorioEntradasPorTipo() {
        if (!datasValidas()) return;

        Map<String, Long> resultado =
                relatorio.entradasPorTipo(dataInicio.getValue(), dataFim.getValue());

        // Grid tipado para mostrar entradas por tipo
        Grid<Map.Entry<String, Long>> g = new Grid<>();
        g.addColumn(Map.Entry::getKey).setHeader("Tipo");
        g.addColumn(Map.Entry::getValue).setHeader("Total");
        g.setItems(resultado.entrySet());

        replaceGrid(g);
    }

    // ================================================================
    // 2. RELATÓRIO — Por usuário
    // ================================================================
    private void gerarRelatorioUsuario() {
        String cpf = cpfField.getValue().trim();
        if (cpf.isEmpty()) {
            Notification.show("Digite um CPF.");
            return;
        }
        if (!datasValidas()) return;

        List<RegistroEstacionamento> lista =
                relatorio.registrosPorUsuario(cpf, dataInicio.getValue(), dataFim.getValue());

        Grid<RegistroEstacionamento> g = new Grid<>(RegistroEstacionamento.class, false);
        g.addColumn(r -> r.getCliente().getNome()).setHeader("Cliente");
        g.addColumn(r -> r.getCliente().getCpf()).setHeader("CPF");
        g.addColumn(RegistroEstacionamento::getEntrada).setHeader("Entrada");
        g.addColumn(RegistroEstacionamento::getSaida).setHeader("Saída");
        g.addColumn(RegistroEstacionamento::getValorPagar).setHeader("Valor Pago");
        g.setItems(lista);

        replaceGrid(g);
    }

    // ================================================================
    // 3. RELATÓRIO — Receita mensal
    // ================================================================
    private void gerarReceitaMensal() {
        try {
            int ano = Integer.parseInt(anoField.getValue().trim());
            int mes = Integer.parseInt(mesField.getValue().trim());
            double total = relatorio.receitaMensal(ano, Month.of(mes));

            Grid<String> g = new Grid<>();
            g.addColumn(s -> s).setHeader("Receita Total (R$)");
            g.setItems(String.format("R$ %.2f", total));

            replaceGrid(g);
        } catch (Exception e) {
            Notification.show("Ano e mês inválidos.");
        }
    }

    // ================================================================
    // 4. RELATÓRIO — Tempo médio
    // ================================================================
    private void gerarTempoMedio() {
        double horas = relatorio.tempoMedioDePermanenciaHoras();

        Grid<String> g = new Grid<>();
        g.addColumn(s -> s).setHeader("Tempo Médio (horas)");
        g.setItems(String.format("%.2f horas", horas));

        replaceGrid(g);
    }

    // ================================================================
    // 5. RELATÓRIO — Entradas por dia
    // ================================================================
    private void gerarEntradasPorDia() {
        Map<java.time.LocalDate, Long> resultado = relatorio.entradasPorDia();

        Grid<Map.Entry<java.time.LocalDate, Long>> g = new Grid<>();
        g.addColumn(e -> e.getKey().toString()).setHeader("Data");
        g.addColumn(Map.Entry::getValue).setHeader("Total Entradas");
        g.setItems(resultado.entrySet());

        replaceGrid(g);
    }

    // Substitui o grid atual pelo novo (preserva o componente parent)
    private <T> void replaceGrid(Grid<T> novo) {
        // remove o grid velho do layout e adiciona o novo no mesmo lugar
        remove(grid);
        grid = (Grid<Object>) novo; // safe cast para armazenar no campo genérico
        add(grid);
    }

    private boolean datasValidas() {
        if (dataInicio.getValue() == null || dataFim.getValue() == null) {
            Notification.show("Selecione as duas datas.");
            return false;
        }
        return true;
    }
}
