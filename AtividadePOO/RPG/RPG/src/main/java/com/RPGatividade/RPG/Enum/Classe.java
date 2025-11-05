package com.RPGatividade.RPG.Enum;

public enum Classe {



    TECNOMANTE("Tecnomante", 120, 35, 15, 10, 0.75),


    XAMA_SOMBRIO("Xamã-Sombrio", 150, 25, 5, 30, 0.85),


    GUARDIAN_RUNICO("Guardião-Rúnico", 200, 20, 25, 5, 0.60);

    private final String nome;
    private final int vidaMaxima;
    private final int ataque;
    private final int defesa;
    private final int cura;
    private final double taxaSucesso;

    Classe(String nome, int vidaMaxima, int ataque, int defesa, int cura, double taxaSucesso) {
        this.nome = nome;
        this.vidaMaxima = vidaMaxima;
        this.ataque = ataque;
        this.defesa = defesa;
        this.cura = cura;
        this.taxaSucesso = taxaSucesso;
    }


    public String getNome(){
        return nome;
    }

    public int getVidaMaxima(){
        return vidaMaxima;
    }
    public int getAtaque(){
        return ataque;
    }

    public int getDefesa(){
        return defesa;
    }
    public int getCura() { return cura; }
    public double getTaxaSucesso() { return taxaSucesso; }
}