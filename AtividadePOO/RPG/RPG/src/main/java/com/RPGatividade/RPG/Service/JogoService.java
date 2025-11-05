package com.RPGatividade.RPG.Service;

import com.RPGatividade.RPG.Entity.Partida;
import com.RPGatividade.RPG.Entity.Personagem;
import com.RPGatividade.RPG.Enum.Classe;
import com.RPGatividade.RPG.Reposity.PartidaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class JogoService {

    @Autowired
    private PartidaRepository partidaRepository;

    private final Random random = new Random();
    private final List<String> logAcoesTurno = new ArrayList<>();

    public List<String> getLogAcoesTurno() {
        return logAcoesTurno;
    }

    public Partida getPartidaAtual(Long partidaId) {
        return partidaRepository.findById(partidaId)
                .orElseThrow(() -> new IllegalArgumentException("Partida não encontrada."));
    }

    public Partida iniciarNovoJogo(String classeJogadorNome) {
        Classe classeJogador = Classe.valueOf(classeJogadorNome.toUpperCase());

        List<Classe> classesDisponiveis = Arrays.stream(Classe.values())
                .filter(c -> !c.name().equals(classeJogador.name()))
                .collect(Collectors.toList());

        Classe adversarioClasse = classesDisponiveis.get(random.nextInt(classesDisponiveis.size()));

        Partida partida = new Partida();

        partida.setJogador(new Personagem(classeJogador));
        partida.setAdversario(new Personagem(adversarioClasse));

        return partidaRepository.save(partida);
    }

    public Partida jogarTurno(Long partidaId, String acaoJogador) throws IllegalStateException {
        Partida partida = getPartidaAtual(partidaId);
        logAcoesTurno.clear();

        if (!partida.getStatus().equals("Em Jogo")) {
            logAcoesTurno.add("Jogo já finalizado. Status: " + partida.getStatus());
            return partida;
        }

        processarAcaoJogador(partida, acaoJogador);

        if (partida.getStatus().equals("Em Jogo")) {
            processarAcaoAdversario(partida);
        }


        if (partida.getStatus().equals("Em Jogo")) {
            partida.setTurno(partida.getTurno() + 1);
        }

        return partidaRepository.save(partida);
    }

    private String calcularDano(Personagem atacante, Personagem defensor) {

        if (random.nextDouble() < atacante.getTaxaSucesso()) {

            int danoBruto = Math.max(0, atacante.getAtaque() - defensor.getDefesa());


            int variacao = random.nextInt(danoBruto / 5 + 1);
            int danoFinal = danoBruto + (random.nextBoolean() ? variacao : -variacao);
            danoFinal = Math.max(1, danoFinal);

            defensor.setVidaAtual(defensor.getVidaAtual() - danoFinal);

            return String.format("%s ACERTOU! Dano causado: %d (Ataque: %d vs Defesa: %d).",
                    atacante.getNomeClasse(), danoFinal, atacante.getAtaque(), defensor.getDefesa());
        } else {
            return String.format("%s ERROU o ataque! (Taxa de Sucesso: %.0f%% não alcançada).",
                    atacante.getNomeClasse(), atacante.getTaxaSucesso() * 100);
        }
    }

    private String curarSe(Personagem personagem) {

        if (random.nextDouble() < personagem.getTaxaSucesso()) {
            int curaBruta = personagem.getCura();


            int variacao = random.nextInt(curaBruta / 4 + 1);
            int curaFinal = curaBruta + (random.nextBoolean() ? variacao : -variacao);

            int novaVida = personagem.getVidaAtual() + curaFinal;
            personagem.setVidaAtual(Math.min(personagem.getVidaMaxima(), novaVida));

            return String.format("%s CURA BEM-SUCEDIDA! Recuperou %d de vida (Cura base: %d).",
                    personagem.getNomeClasse(), curaFinal, personagem.getCura());
        } else {
            return String.format("%s tentou se curar, mas FALHOU! (Taxa de Sucesso: %.0f%% não alcançada).",
                    personagem.getNomeClasse(), personagem.getTaxaSucesso() * 100);
        }
    }

    private void processarAcaoJogador(Partida partida, String acaoJogador) {
        Personagem jogador = partida.getJogador();
        Personagem adversario = partida.getAdversario();


        if ("Curar".equalsIgnoreCase(acaoJogador) && "Curar".equals(jogador.getUltimaAcao())) {
            throw new IllegalStateException("CurarDuasVezes");
        }

        String log;
        if ("Atacar".equalsIgnoreCase(acaoJogador)) {
            log = calcularDano(jogador, adversario);
        } else if ("Curar".equalsIgnoreCase(acaoJogador)) {
            log = curarSe(jogador);
        } else {
            throw new IllegalArgumentException("Ação do jogador inválida.");
        }

        jogador.setUltimaAcao("Curar".equalsIgnoreCase(acaoJogador) ? "Curar" : "Atacar");
        logAcoesTurno.add(String.format("Turno %d - JOGADOR (%s): %s", partida.getTurno(), jogador.getNomeClasse(), log));


        if (adversario.getVidaAtual() <= 0) {
            partida.setStatus("Jogador Venceu");
        }
    }

    private void processarAcaoAdversario(Partida partida) {
        Personagem adversario = partida.getAdversario();
        Personagem jogador = partida.getJogador();
        String acaoAdversario = "Atacar";

        if (adversario.getVidaAtual() < (adversario.getVidaMaxima() * 0.4) && !adversario.getUltimaAcao().equals("Curar")) {
            acaoAdversario = "Curar";
        }

        String log;
        if ("Atacar".equals(acaoAdversario)) {
            log = calcularDano(adversario, jogador);
        } else {
            log = curarSe(adversario);
        }

        adversario.setUltimaAcao(acaoAdversario);
        logAcoesTurno.add(String.format("Turno %d - ADVERSÁRIO (%s, Ação: %s): %s", partida.getTurno(), adversario.getNomeClasse(), acaoAdversario, log));


        if (jogador.getVidaAtual() <= 0) {
            partida.setStatus("Adversario Venceu");
        }
    }
}