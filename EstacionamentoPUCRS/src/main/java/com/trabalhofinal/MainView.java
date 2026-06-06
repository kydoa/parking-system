package com.trabalhofinal;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

@Route("")
public class MainView extends VerticalLayout {

    public MainView() {
        getStyle().set("background-image", "url('images/Campus-da-PUCRS-1.jpg')");
        getStyle().set("background-size", "cover");
        getStyle().set("background-repeat", "no-repeat");
        getStyle().set("background-position", "center");
        getStyle().set("background-color", "rgba(255,255,255,0.5)");
        getStyle().set("background-blend-mode", "lighten");
        setSizeFull();

        Button controle = new Button("Entrada / Saída");
        controle.getStyle().set("background-color", "#3962a9ff");
        controle.getStyle().set("color", "rgba(255, 255, 255, 0.87)");

        Button financeiro = new Button("Financeiro");
        financeiro.getStyle().set("background-color", "#3962a9ff");

        financeiro.getStyle().set("color", "rgba(255, 255, 255, 0.87)");

        Button gerencial = new Button("Cadastrar Cliente");
        gerencial.getStyle().set("background-color", "#3962a9ff");
        gerencial.getStyle().set("color", "rgba(255, 255, 255, 0.87)");

        Button edicao = new Button("Editar Cadastro");
        edicao.getStyle().set("background-color", "#3962a9ff");
        edicao.getStyle().set("color", "rgba(255, 255, 255, 0.87)");

        Button relatorio = new Button("Gerência");
        relatorio.getStyle().set("background-color", "#3962a9ff");
        relatorio.getStyle().set("color", "rgba(255, 255, 255, 0.87)");

        VerticalLayout botoesLayout = new VerticalLayout(controle, financeiro, gerencial, edicao, relatorio);
        botoesLayout.setSpacing(true);
        botoesLayout.setPadding(true);
        botoesLayout.setAlignItems(Alignment.CENTER);
        botoesLayout.setWidth("100%");

        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        add(botoesLayout);

        gerencial.addClickListener(click -> UI.getCurrent().navigate(cadastroview.class));
        controle.addClickListener(click -> UI.getCurrent().navigate(EntradaSaidaView.class));
        financeiro.addClickListener(clickEvent -> UI.getCurrent().navigate(FinanceiroView.class));
        relatorio.addClickListener(clickEvent -> UI.getCurrent().navigate(RelatoriosView.class));
        edicao.addClickListener(clickEvent -> UI.getCurrent().navigate(EditarCadastroView.class));
    }
}