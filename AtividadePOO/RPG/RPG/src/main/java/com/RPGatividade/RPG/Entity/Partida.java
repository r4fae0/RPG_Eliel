package com.RPGatividade.RPG.Entity;

import jakarta.persistence.*;

@Entity
public class Partida {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int turno = 1;
    private String status = "Em Jogo";

    @OneToOne(cascade = CascadeType.ALL)
    private Personagem jogador;

    @OneToOne(cascade = CascadeType.ALL)
    private Personagem adversario;

    public Partida() {}

    public Long getId(){
        return id;
    }

    public int getTurno(){
        return turno;
    }
    public void setTurno(int turno){
        this.turno = turno;
    }

    public String getStatus(){
        return status;
    }

    public void setStatus(String status){
        this.status = status;
    }

    public Personagem getJogador(){
        return jogador;
    }

    public void setJogador(Personagem jogador){
        this.jogador = jogador;
    }

    public Personagem getAdversario(){
        return adversario;
    }

    public void setAdversario(Personagem adversario) {
        this.adversario = adversario;
    }
}