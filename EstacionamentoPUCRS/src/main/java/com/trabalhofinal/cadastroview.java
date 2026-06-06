package com.trabalhofinal;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;

@Route("cadastro")
public class cadastroview extends VerticalLayout {


    // relaciona cadastroView com dadastroCliente
    private CadastroClientes cadastro = new CadastroClientes();
    public cadastroview() {

        // bloco de texto para CPF
        TextField cpf = new TextField("CPF");
        cpf.setAllowedCharPattern("\\d");
        cpf.setHelperText("Apenas números. Deve ter 11 dígitos.");

        // bloco de texto para o nome
        TextField nome = new TextField("Nome");
        nome.setAllowedCharPattern("[a-zA-Z\\s]");
        nome.setHelperText("Apenas letras. Deve ter no mínimo 3 dígitos.");

        TextField celular = new TextField("Celular");
        celular.setAllowedCharPattern("\\d");
        celular.setHelperText("Apenas números. Deve ter 8 dígitos.");

        TextField veiculo = new TextField("Placa do veiculo");
        veiculo.setHelperText("Deve ter 7 dígitos");

        // Botão para retornar
        Button retorno = new Button("Retornar");
        retorno.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        retorno.getStyle().set("background-color", "#003263");
        retorno.getStyle().set("color", "rgba(255, 255, 255, 0.87)");
        retorno.addClickListener(clickEvent -> {
            UI.getCurrent().navigate(MainView.class);
        });

        //decide o tipo de cliente
        ComboBox<String> tipoClienteComboBox = new ComboBox<>("Tipo de Cliente");
        tipoClienteComboBox.setItems("ESTUDANTE", "PUCRS", "TECNOPUC");
        tipoClienteComboBox.setPlaceholder("Selecione...");

        // Mensagem avisando que o cliente foi cadastrado
        Button salvar = new Button("Salvar");
        salvar.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        salvar.getStyle().set("background-color", "#5caeecda");
        salvar.getStyle().set("color", "rgba(255, 255, 255, 0.87)");

        // Lógica para salvar os valores adicionados
        salvar.addClickListener(event -> {
            LeitorArquivos.carregaClientesLista("clientes-cadastro.txt", cadastro);
            String Cpf = cpf.getValue();
            String Nome = nome.getValue();
            String Celular = celular.getValue();
            String Placa = veiculo.getValue();
            String tipoSelecionado = tipoClienteComboBox.getValue();

            // Não aceita se algo estiver vazio
            if (Cpf.isEmpty() || Nome.isEmpty() || Celular.isEmpty() || Placa.isEmpty()|| tipoSelecionado == null) {
                Notification.show("Todos os campos são obrigatórios", 3000, Notification.Position.MIDDLE);
                return;
            }

            if (Cpf.length()!=11 || Nome.length()<3 || Celular.length()!=8 || Placa.length()!=7){
                Notification.show("Revise os dados ", 3000, Notification.Position.MIDDLE);
                return;
            }

            if (cadastro.getPorCpf(Cpf) != null) {
                Notification.show("Erro: Já existe um cliente cadastrado com este CPF!", 3000, Notification.Position.MIDDLE);
                return;
            }

            // VALIDAÇÃO DE PLACA DUPLICADA
            if (cadastro.getPorPlaca(Placa) != null) {
                Notification.show("Erro: Já existe um cliente com este veículo (Placa: " + Placa + ") cadastrado!", 3000, Notification.Position.MIDDLE);
                return;
            }

            try {
                Cliente novoCliente = null;


                // cria o cliente com bade no que foi selecionado e inicializa o saldo
                if (tipoSelecionado.equals("ESTUDANTE")) {
                    novoCliente = new Estudante(Cpf, Nome, Celular, 0.0);
                } else if (tipoSelecionado.equals("PUCRS")) {
                    novoCliente = new Pucrs(Cpf, Nome, Celular);
                } else if (tipoSelecionado.equals("TECNOPUC")) {
                    novoCliente = new Tecnopuc(Cpf, Nome, Celular, 0.0);
                }
                // Cadastra o veiculo
                if (novoCliente != null) {
                    if (!Placa.isEmpty()) {
                        cadastro.cadastrarCliente(novoCliente);
                        novoCliente.cadastraVeiculo(Placa);
                        LeitorArquivos.escreverClientesLista("clientes-cadastro.txt",cadastro);
                    }

                    // Mensagem aparece se estiver tudo certo e o cliente for cadastrado
                    cadastro.cadastrarCliente(novoCliente);
                    Notification.show("Cliente " + Nome + " cadastrado com sucesso como " + tipoSelecionado + "!", 3000, Notification.Position.MIDDLE);

                    // Limpa os campos após o cadastro
                    cpf.clear();
                    nome.clear();
                    celular.clear();
                    veiculo.clear();
                    tipoClienteComboBox.clear();
                } else {
                    Notification.show("Erro ao criar o cliente. Tipo inválido.", 3000, Notification.Position.MIDDLE);
                }

            } catch (Exception e) {
                Notification.show("Erro durante o cadastro: " + e.getMessage(), 5000, Notification.Position.MIDDLE);
            }
        });

        add(cpf, nome, celular, tipoClienteComboBox, veiculo, salvar, retorno);

        // Alinha no centro
        setAlignItems(Alignment.CENTER);
        setSizeFull();
    }
}