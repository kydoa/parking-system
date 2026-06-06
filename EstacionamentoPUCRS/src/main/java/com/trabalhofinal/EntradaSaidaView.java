package com.trabalhofinal;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;

@Route("entrada-saida")
public class EntradaSaidaView extends VerticalLayout {

    private ServicoDeEstacionamento servico = new ServicoDeEstacionamento();
    private CadastroClientes cadastro = new CadastroClientes();
    private Grid<RegistroEstacionamento> grid;

    // Mapa que guarda todos os registros (inclusive os que já saíram)
    private Map<String, RegistroEstacionamento> todosRegistros = new HashMap<>();

    public EntradaSaidaView() {

        Image logo = new Image("images/PUCRS.png", "Logo");
        logo.setWidth("250px");
        add(logo);

        // Carrega dados dos arquivos
        LeitorArquivos.carregaClientesLista("clientes-cadastro.txt", cadastro);
        Map<String, LocalDateTime> entradas = LeitorArquivos.carregaDeEntradasMap("entradas-cadastro.txt");
        servico.carregarEntradas(entradas, cadastro);

        // Adiciona registros iniciais no mapa "todosRegistros"
        for (Map.Entry<String, RegistroEstacionamento> e : servico.getVeiculosNoPatio().entrySet()) {
            todosRegistros.put(e.getKey(), e.getValue());
        }

        TextField placa = new TextField("Placa do veículo");
        placa.setPlaceholder("Ex: ABC1D23");
        placa.setWidth("180px");

        // Botão de registrar entrada
        Button entradaBtn = new Button("Registrar entrada", e -> {
            String placaValor = placa.getValue().trim().toUpperCase();
            if (placaValor.isEmpty()) {
                Notification.show("Digite uma placa.");
                return;
            }

            // Tenta buscar o cliente pelo cadastro
            Cliente cliente = cadastro.getPorPlaca(placaValor);

            // Se não achou, tenta recuperar do último registro
            if (cliente == null) {
                RegistroEstacionamento antigo = todosRegistros.get(placaValor);
                if (antigo != null) {
                    cliente = antigo.getCliente();
                }
            }

            if (cliente == null) {
                Notification.show("Cliente não encontrado para a placa " + placaValor);
                return;
            }

            final String cpfDoCliente = cliente.getCpf();

            boolean jaTemCarro = servico.getVeiculosNoPatio().values().stream()
                    .anyMatch(reg -> reg.getCliente() != null && reg.getCliente().getCpf().equals(cpfDoCliente));

            if (jaTemCarro) {
                Notification.show("Este cliente já possui um veículo no pátio. Entrada não permitida.");
                return;
            }

            // Se já está no pátio, evita duplicar entrada
            if (servico.getVeiculosNoPatio().containsKey(placaValor)) {
                Notification.show("Veículo já está no pátio!");
                return;
            }

            // Registra entrada no serviço e na tabela
            servico.entrada(placaValor, cliente.getCpf());

            RegistroEstacionamento registro = new RegistroEstacionamento(cliente, LocalDateTime.now(ZoneId.of("America/Sao_Paulo")));

            todosRegistros.put(placaValor, registro);

            Notification.show("Entrada registrada para " + placaValor);
            atualizarGrid();
        });

        // Botão de registrar saída
        Button saidaBtn = new Button("Registrar saída", e -> {
            String placaValor = placa.getValue().trim().toUpperCase();
            if (placaValor.isEmpty()) {
                Notification.show("Digite uma placa.");
                return;
            }

            RegistroEstacionamento registro = todosRegistros.get(placaValor);
            if (registro == null) {
                Notification.show("Veículo não encontrado na lista de registros.");
                return;
            }

            if (registro.getSaida() != null) {
                Notification.show("Este veículo já teve saída registrada!");
                return;
            }

            String resultado = servico.saida(placaValor);

            if (resultado.contains("PERNOITE")) {
                Notification.show(resultado);
                atualizarGrid();
                return;
            }

            registro.setSaida(LocalDateTime.now());

            Notification.show(resultado);
            atualizarGrid();
        });

        // Layout horizontal
        HorizontalLayout barraAcoes = new HorizontalLayout(logo, placa, entradaBtn, saidaBtn);
        barraAcoes.setAlignItems(Alignment.END);
        barraAcoes.setSpacing(true);
        barraAcoes.setPadding(true);
        barraAcoes.setWidthFull();

        // Configuração da tabela
        grid = new Grid<>(RegistroEstacionamento.class, false);
        grid.addColumn(r -> r.getCliente().getNome()).setHeader("Cliente");
        grid.addColumn(r -> r.getCliente().getCpf()).setHeader("CPF");
        grid.addColumn(r -> String.join(", ", r.getCliente().getVeiculos())).setHeader("Veículos");
        grid.addColumn(r -> formatarHora(r.getEntrada())).setHeader("Entrada");
        grid.addColumn(r -> formatarHora(r.getSaida())).setHeader("Saída");
        grid.addColumn(r -> r.getCliente().getTipo()).setHeader("Tipo do Cliente");
        grid.addColumn(RegistroEstacionamento::getValorPagar).setHeader("Valor a Pagar (R$)");

        grid.setWidthFull();
        grid.getStyle().set("margin-top", "10px");

        add(barraAcoes, grid);
        atualizarGrid();
    }

    // Atualiza a tabela com os dados atuais
    private void atualizarGrid() {
        List<RegistroEstacionamento> registros = todosRegistros.values().stream().collect(Collectors.toList());

        for (Cliente cliente : cadastro.getMapaClientes().values()) {
            boolean temRegistro = registros.stream()
                    .anyMatch(r -> r.getCliente() != null && r.getCliente().getCpf().equals(cliente.getCpf()));

            if (!temRegistro) {
                RegistroEstacionamento temp = new RegistroEstacionamento(cliente, null);
                registros.add(temp);
            }
        }

        grid.setItems(registros);
        grid.getDataProvider().refreshAll();
    }

    // Formata hora para exibição
    private String formatarHora(LocalDateTime hora) {
        if (hora == null) return "-";
        return hora.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
}
