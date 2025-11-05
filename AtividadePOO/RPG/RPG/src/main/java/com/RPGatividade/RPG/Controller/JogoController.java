package com.RPGatividade.RPG.Controller;

import com.RPGatividade.RPG.Entity.Partida;
import com.RPGatividade.RPG.Service.JogoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jogo")

@CrossOrigin(origins = "http://127.0.0.1:3000")
public class JogoController {

    @Autowired
    private JogoService jogoService;

    @PostMapping("/iniciar")
    public Partida iniciar(@RequestParam String classeJogadorNome) {
        return jogoService.iniciarNovoJogo(classeJogadorNome);
    }

    @PostMapping("/{partidaId}/jogar")
    public ResponseEntity<Map<String, Object>> jogar(
            @PathVariable Long partidaId,
            @RequestBody Map<String, String> payload) {

        String acao = payload.get("acao");
        Map<String, Object> resposta = new HashMap<>();
        Partida partida;

        try {
            partida = jogoService.jogarTurno(partidaId, acao);

        } catch (IllegalStateException e) {
            if (e.getMessage().equals("CurarDuasVezes")) {
                partida = jogoService.getPartidaAtual(partidaId);

                resposta.put("partida", partida);
                List<String> logErro = List.of("ERRO DE REGRA: Não é permitido Curar-se duas vezes seguidas. Ação ignorada. Escolha outra ação.");
                resposta.put("logAcoesTurno", logErro);

                return ResponseEntity.badRequest().body(resposta);
            }
            throw e;
        }

        resposta.put("partida", partida);
        resposta.put("logAcoesTurno", jogoService.getLogAcoesTurno());

        return ResponseEntity.ok(resposta);
    }
}