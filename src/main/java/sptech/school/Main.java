package sptech.school;

import sptech.school.banco.BancoDados;
import sptech.school.menu.Menu;

public class Main {

    public static void main(String[] args) {
        Menu menu = new Menu(new BancoDados());
        menu.iniciar();
    }
}
