package com.RPGatividade.RPG.Entity;

import com.RPGatividade.RPG.Enum.Classe;
import jakarta.persistence.*;

@Entity
@Table(name = "TB_PERSONAGEM") // Corrigido TB_PEROSNAGEM para TB_PERSONAGEM
public class Personagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nomeClasse;
    private int vidaMaxima;
    private int ataque;
    private int defesa;
    private int cura;
    private double taxaSucesso;

    private int vidaAtual;
    private String ultimaAcao = "";

    public Personagem() {
    }

    public Personagem(Classe classe) {

        this.nomeClasse = classe.getNome();
        this.vidaMaxima = classe.getVidaMaxima();
        this.ataque = classe.getAtaque();
        this.defesa = classe.getDefesa();
        this.cura = classe.getCura();
        this.taxaSucesso = classe.getTaxaSucesso();
        this.vidaAtual = classe.getVidaMaxima();
        this.ultimaAcao = "Nenhuma";
    }


    public Long getId(){
        return id;
    }

    public void setId(Long id){
        this.id = id;
    }

    public String getNomeClasse(){
        return nomeClasse;
    }

    public void setNomeClasse(String nomeClasse){
        this.nomeClasse = nomeClasse;
    }

    public int getVidaMaxima(){
        return vidaMaxima;
    }

    public void setVidaMaxima(int vidaMaxima){
        this.vidaMaxima = vidaMaxima;
    }

    public int getDefesa(){
        return defesa;
    }

    public void setDefesa(int defesa){
        this.defesa = defesa;
    }
    public int getAtaque(){
        return ataque;
    }
    public void setAtaque(int ataque){
        this.ataque = ataque;
    }
    public int getCura(){
        return cura;
    }
    public void setCura(int cura){
        this.cura = cura;
    }
    public double getTaxaSucesso() {
        return taxaSucesso;
    }
    public void setTaxaSucesso(double taxaSucesso){
        this.taxaSucesso = taxaSucesso;
    }
    public String getUltimaAcao(){
        return ultimaAcao;
    }
    public void setUltimaAcao(String ultimaAcao){
        this.ultimaAcao = ultimaAcao;
    }
    public int getVidaAtual(){
        return vidaAtual;
    }
    public void setVidaAtual(int vidaAtual){
        this.vidaAtual = vidaAtual;
    }
}
