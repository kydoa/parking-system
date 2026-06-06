package com.trabalhofinal;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
// import java.io.InputStream; // Não utilizado, removido para clareza

@Route("financeiro")
public class FinanceiroView extends VerticalLayout {

    private CadastroClientes cadastro = new CadastroClientes();
    private Cliente cliente;

    public FinanceiroView() {

        // imagem da Pucrs no inicio da pagina
        Image logo = new Image("images/PUCRS.png", "Logo");
        logo.setWidth("250px");
        add(logo);

        // Botao retorno
        Button retorno = new Button("Retornar");
        // estilizacao do botao
        retorno.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        retorno.getStyle().set("background-color", "#003263");
        retorno.getStyle().set("color", "rgba(255, 255, 255, 0.87)");
        // retorna para a outra pagina
        retorno.addClickListener(clickEvent -> {
            UI.getCurrent().navigate(MainView.class);
        });


        // bloco de texto que permite escrever o CPF
        TextField cpf = new TextField("CPF");
        cpf.setAllowedCharPattern("\\d");// só deixa entrar numeros
        cpf.setHelperText("Apenas números"); // mensagem de apoio ao usuario

        // bloco de texto com o saldo atual do usuario
        TextField buscaSaldo = new TextField("Saldo Atual");
        buscaSaldo.setReadOnly(true); // apes permite a leitura nao a edicao

        // bloco de dados com os valores que podem ser adicionados
        ComboBox<Double> valorAdd = new ComboBox<>("Selecionar Valor");
        valorAdd.setItems(15.0, 50.0, 100.0, 150.0);
        valorAdd.setPlaceholder("Escolha um valor...");

        // botao que busca o cliente com base no CPF
        Button buscarCliente = new Button("Buscar");
        // estilizacao do botao
        buscarCliente.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        buscarCliente.getStyle().set("background-color", "#5caeecda");
        buscarCliente.getStyle().set("color", "rgba(255, 255, 255, 0.87)");
        // busca cliente tanto no arquivo TXT quanto no cadastroCliente
        LeitorArquivos.carregaClientesLista("clientes-cadastro.txt", cadastro);
        buscarCliente.addClickListener(clickEvent -> {
            String cpfDigitado = cpf.getValue(); // procura o cpf
            cliente = cadastro.getPorCpf(cpfDigitado); // busca o cliente assiciado a esse cliente

            // se nao encontrar o cliente retorna que nao foi encontrado
            if (cliente == null) {
                Notification.show("Cliente não encontrado.", 3000, Notification.Position.MIDDLE);
                buscaSaldo.clear();
                return;
            }
            // se for estudante mostra o saldo atual
            if (cliente instanceof Estudante estudante) {
                buscaSaldo.setValue("R$ " + estudante.getSaldoCreditos());
                // se for tecnopuc mostra o saldo atual
            } else if (cliente instanceof Tecnopuc tecnopuc) {
                buscaSaldo.setValue("R$ " + tecnopuc.getValorDebito());
                // se for pucrs retorna isento
            } else if (cliente instanceof Pucrs) {
                Notification.show("Funcionários PUCRS não possuem saldo.", 3000, Notification.Position.MIDDLE);
                buscaSaldo.setValue("Isento");
            }
        });

        // adiciona o valor no saldo atual
        Button adicionar = new Button("Adicionar");
        // estiliza o botao
        adicionar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        adicionar.getStyle().set("background-color", "#5caeecda");
        adicionar.getStyle().set("color", "rgba(255, 255, 255, 0.87)");
        // ativa a acao
        adicionar.addClickListener(clickEvent -> {
            // para se o cliente for null
            if (cliente == null) {
                Notification.show("Nenhum cliente selecionado.", 3000, Notification.Position.MIDDLE);
                return;
            }
            // se nao for null
            try {
                // se o valor a ser adicionado for nulo retorna uma mensagem
                Double valor = valorAdd.getValue();
                if (valor == null) {
                    Notification.show("Selecione um valor.", 3000, Notification.Position.MIDDLE);
                    return;
                }

                // se for estudade e o valor nao estiver nulo gera um boleto e adiciona o saldo
                if (cliente instanceof Estudante estudante) {
                    if (estudante.adicionaCreditos(valor)) {
                        Button dowload = new Button("Baixar Boleto");
                        dowload.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                        dowload.getStyle().set("background-color", "#003263");
                        dowload.getStyle().set("color", "rgba(255, 255, 255, 0.87)");
                        dowload.addClickListener(e -> UI.getCurrent().getPage().open("/Modelo-de-Boleto.pdf", "_blank"));
                        add(dowload); // se apertar no botao abre uma nova janela com o boleto
                        buscaSaldo.setValue("R$ " + estudante.getSaldoCreditos());
                        cadastro.cadastrarCliente(cliente);
                        LeitorArquivos.escreverClientesLista("clientes-cadastro.txt",cadastro);

                        Notification.show("Crédito adicionado com sucesso!", 3000, Notification.Position.MIDDLE);
                    } else {
                        Notification.show("Erro ao adicionar créditos (Estudante).", 3000, Notification.Position.MIDDLE);
                    }
                    // se for Tecnopuc e o valor nao estiver nulo gera um boleto e adiciona o saldo
                } else if (cliente instanceof Tecnopuc tecnopuc) {
                    // A lógica do boleto estava fora do bloco de sucesso e mal formada
                    if (tecnopuc.acumulaDebito(valor)) {
                        Button dowload = new Button("Baixar Boleto");
                        dowload.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                        dowload.getStyle().set("background-color", "#003263");
                        dowload.getStyle().set("color", "rgba(255, 255, 255, 0.87)");
                        dowload.addClickListener(e -> UI.getCurrent().getPage().open("/Modelo-de-Boleto.pdf", "_blank"));
                        add(dowload);
                        cadastro.cadastrarCliente(cliente);
                        LeitorArquivos.escreverClientesLista("clientes-cadastro.txt",cadastro);

                        buscaSaldo.setValue("R$ " + tecnopuc.getValorDebito());
                        Notification.show("Valor pago com sucesso!", 3000, Notification.Position.MIDDLE);
                    } else {
                        Notification.show("Erro ao adicionar valor (Tecnopuc).", 3000, Notification.Position.MIDDLE);
                    }
                } else if (cliente instanceof Pucrs) {
                    Notification.show("Funcionários PUCRS não precisam adicionar saldo.", 3000, Notification.Position.MIDDLE);
                }


            } catch (Exception e) {
                Notification.show("Erro ao adicionar créditos: " + e.getMessage(), 5000, Notification.Position.MIDDLE);
            }
        });

        // adiciona e alinha os componentes
        add(logo,retorno, cpf, buscarCliente, buscaSaldo, valorAdd, adicionar);
        setAlignItems(Alignment.CENTER);
        setSizeFull();
    }
}