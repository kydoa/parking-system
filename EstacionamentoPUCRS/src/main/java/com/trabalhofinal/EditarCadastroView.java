package com.trabalhofinal;

import java.util.Set;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;

@Route("editar-cadastro")

public class EditarCadastroView extends VerticalLayout {
    private CadastroClientes cadastro = new CadastroClientes();
    private VerticalLayout containerPlacas;
    private HorizontalLayout containerColunas;
    private TextField campoNome;
    private TextField campoTelefone;
    private TextField campoTipoCliente;

    private Cliente clienteAtual; // Na tela
    private Button botaoAdicionarPlaca;

    public EditarCadastroView() {
        setDefaultHorizontalComponentAlignment(Alignment.CENTER);
        LeitorArquivos.carregaClientesLista("clientes-cadastro.txt", cadastro);

        Image logo = new Image("images/PUCRS.png", "Logo");
        logo.setWidth("250px");
        add(logo);

        TextField campoCPF = new TextField("Digite o CPF");
        campoCPF.setPlaceholder("Ex: 11111111111");
        campoCPF.setWidth("35em");

        Button botaoBuscar = new Button("Pesquisar");
        botaoBuscar.getStyle().set("margin-top", "2.3em");
        botaoBuscar.getStyle().set("background-color", "#3962a9ff");
        botaoBuscar.getStyle().set("color", "white");

        HorizontalLayout containerPesquisa = new HorizontalLayout(campoCPF, botaoBuscar);
        containerPesquisa.setAlignItems(Alignment.CENTER);
        containerPesquisa.setSpacing(true);
        containerPesquisa.setPadding(true);
        add(containerPesquisa);

        containerColunas = new HorizontalLayout();
        containerColunas.setVisible(false); // Começa sem aparecer
        containerColunas.setWidth("60em");
        containerColunas.getStyle().set("margin-left", "17em");
        add(containerColunas);

        FormLayout containerForm = new FormLayout();
        containerPlacas = new VerticalLayout();

        containerColunas.add(containerForm);
        containerColunas.add(containerPlacas);

        campoNome = new TextField("Nome:");
        campoNome.setWidth("20em");
        campoNome.setReadOnly(true);

        campoTelefone = new TextField("Telefone:");
        campoTelefone.setWidth("20em");
        campoTelefone.setReadOnly(true);

        campoTipoCliente = new TextField("Tipo de cliente:");
        campoTipoCliente.setWidth("20em");
        campoTipoCliente.setReadOnly(true);

        containerForm.add(campoNome);
        containerForm.add(campoTelefone);
        containerForm.add(campoTipoCliente);

        fazerBusca(botaoBuscar, campoCPF);
    }

    // Metodos

    private void fazerBusca(Button botao, TextField campoCPF) {
        botao.addClickListener(event -> {
            String cpf = campoCPF.getValue().trim();

            if (cpf.isEmpty()) {
                Notification.show("Digite um CPF para pesquisar.", 3000, Notification.Position.TOP_CENTER);
                containerColunas.setVisible(false);
                return;
            }

            Cliente cliente = cadastro.getPorCpf(cpf);

            if (!cpf.matches("\\d{11}")) {
                Notification.show("CPF inválido. Deve ter 11 dígitos.", 3000, Notification.Position.TOP_CENTER);
                containerColunas.setVisible(false);
                return;
            }

            if (cliente != null) {
                this.clienteAtual = cliente;

                atualizarCamposFormulario(cliente);
                mostrarPlacas(cliente.getVeiculos());
                containerColunas.setVisible(true);
            } else {
                this.clienteAtual = null;
                Notification.show("Cliente com CPF " + cpf + " não encontrado.", 3000, Notification.Position.TOP_CENTER);
                limparCamposEPlacas();
                containerColunas.setVisible(false);
            }
        });
    }

    private void atualizarCamposFormulario(Cliente cliente) {
        campoNome.setValue(cliente.getNome());
        campoTelefone.setValue(cliente.getCelular());
        campoTipoCliente.setValue(cliente.getTipo());
    }

    private void limparCamposEPlacas() {
        campoNome.clear();
        campoTelefone.clear();
        campoTipoCliente.clear();
        mostrarPlacas(null);
    }

    private void mostrarPlacas(Set<String> placas) {
        containerPlacas.removeAll();
        containerPlacas.add(new H4("Placas registradas"));

        botaoAdicionarPlaca = new Button("+", e -> adicionarNovaPlaca());
        botaoAdicionarPlaca.getStyle().set("background-color", "#3962a9ff");
        botaoAdicionarPlaca.getStyle().set("color", "white");

        HorizontalLayout barraAdd = new HorizontalLayout(botaoAdicionarPlaca);
        containerPlacas.add(barraAdd);

        if (placas != null) {
            for (String placa : placas) {
                criarComponentePlaca(placa);
            }
        }

        verificarLimiteDePlacas();
    }

    private void criarComponentePlaca(String placaValor) {
        TextField placaField = new TextField();

        placaField.setValue(placaValor != null ? placaValor : "");
        placaField.setReadOnly(placaValor != null);
        placaField.setWidth("10em");

        Button btnAcao = new Button(placaValor != null ? "Editar" : "Salvar");
        btnAcao.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);

        Button botaoRemoverPlaca = new Button("-");
        botaoRemoverPlaca.getStyle().set("background-color", "#4abbecff");
        botaoRemoverPlaca.getStyle().set("color", "white");

        HorizontalLayout placaContainer = new HorizontalLayout(placaField, btnAcao, botaoRemoverPlaca);
        placaContainer.setSpacing(true);
        placaContainer.setAlignItems(FlexComponent.Alignment.END);

        btnAcao.addClickListener(e -> {
            if (btnAcao.getText().equals("Editar")) {
                placaField.setReadOnly(false);
                btnAcao.setText("Salvar");
            } else {
                String novaPlaca = placaField.getValue().trim();
                if (novaPlaca.isEmpty()) {
                    Notification.show("A placa não pode ser vazia.");
                    return;
                }

                persistirPlaca(placaValor, novaPlaca, clienteAtual);

                placaField.setReadOnly(true);
                btnAcao.setText("Editar");
                verificarLimiteDePlacas();
            }
        });

        botaoRemoverPlaca.addClickListener(e -> {
            removerPlaca(placaField.getValue().trim(), clienteAtual);
            containerPlacas.remove(placaContainer);
            Notification.show("Placa removida: " + placaField.getValue());
            verificarLimiteDePlacas();
        });

        containerPlacas.add(placaContainer);
    }

    private void adicionarNovaPlaca() {
        String tipo = clienteAtual.getTipo();
        if (clienteAtual != null && (tipo.equals("ESTUDANTE") || tipo.equals("PUCRS")) && clienteAtual.getVeiculos().size() >= 2) {
            Notification.show("Limite máximo de 2 placas atingido para " + tipo + ".", 3000, Notification.Position.TOP_CENTER);
            return; // Impede a criação do campo.
        }

        criarComponentePlaca(null);
        verificarLimiteDePlacas();
    }

    private void verificarLimiteDePlacas() {
        if (clienteAtual == null || botaoAdicionarPlaca == null) return;

        int numPlacas = clienteAtual.getVeiculos().size();
        String tipo = clienteAtual.getTipo();

        boolean limiteAtingido = (tipo.equals("Funcionario") || tipo.equals("Estudante")) && numPlacas >= 2;
        botaoAdicionarPlaca.setEnabled(!limiteAtingido);

        if (limiteAtingido) {
            Notification.show("Limite máximo de placas atingido para " + tipo + ".");
        }
    }

    private void persistirPlaca(String placaAntiga, String novaPlaca, Cliente cliente) {
        if (cliente == null) return;

        boolean isNovaPlaca = (placaAntiga == null);

        if (!isNovaPlaca && placaAntiga != null && !placaAntiga.equals(novaPlaca)) {
            cliente.getVeiculos().remove(placaAntiga);
        }

        boolean sucesso = cliente.cadastraVeiculo(novaPlaca);

        if (sucesso) {
            LeitorArquivos.escreverClientesLista("clientes-cadastro.txt", cadastro);
            Notification.show("Placa salva: " + novaPlaca, 3000, Notification.Position.TOP_CENTER);
        } else {
            if (!isNovaPlaca && placaAntiga != null) {
                cliente.getVeiculos().add(placaAntiga); // Revertendo a remoção em caso de problema
            }
        }
    }

    private void removerPlaca(String placa, Cliente cliente) {
        if (cliente == null) return;
        cliente.getVeiculos().remove(placa);

        LeitorArquivos.escreverClientesLista("clientes-cadastro.txt", cadastro);
        Notification.show("Placa removida");// salvamento
        verificarLimiteDePlacas();
    }

}