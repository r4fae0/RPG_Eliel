const API_BASE_URL = 'http://localhost:8080/api/jogo';
let partidaId = null;
let logGeral = []; 


const CLASSES_DISPONIVEIS = [
    { nome: "Tecnomante", key: "TECNOMANTE", descricao: "Alto Ataque e Taxa de Sucesso, Defesa moderada." },
    { nome: "Xamã-Sombrio", key: "XAMA_SOMBRIO", descricao: "Alta Cura e Taxa de Sucesso, Defesa fraca." },
    { nome: "Guardião-Rúnico", key: "GUARDIAN_RUNICO", descricao: "Vida e Defesa altíssimas, baixo Ataque/Cura." }
];

document.addEventListener('DOMContentLoaded', () => {
    renderizarSelecaoClasses();
});



function renderizarSelecaoClasses() {
    const listaClasses = document.getElementById('lista-classes');
    listaClasses.classList.add('classes-grid');
    
    CLASSES_DISPONIVEIS.forEach(classe => {
        const div = document.createElement('div');
        div.className = 'classe-option';
        // Adicionando a descrição para melhor UX
        div.innerHTML = `<h3>${classe.nome}</h3>
                         <p>${classe.descricao}</p>`; 
        div.onclick = () => iniciarJogo(classe.key);
        listaClasses.appendChild(div);
    });
}

function atualizarUI(partida, logAcoesTurno) {
    const jogador = partida.jogador;
    const adversario = partida.adversario;
    const turnoAtual = partida.turno;

    document.getElementById('info-turno').innerText = `Turno: ${turnoAtual}`;
    document.getElementById('status-jogo').innerText = `Adversário: ${adversario.nomeClasse}`;

    // --- Atualização do Jogador ---
    document.getElementById('nome-jogador').innerText = `${jogador.nomeClasse}`;
    document.getElementById('vida-jogador').innerText = `${Math.max(0, jogador.vidaAtual)}/${jogador.vidaMaxima}`;
    document.getElementById('ultima-acao-jogador').innerText = `Última Ação: ${jogador.ultimaAcao || '-'}`;

    // --- Atualização do Adversário ---
    document.getElementById('nome-adversario').innerText = `${adversario.nomeClasse}`;
    document.getElementById('vida-adversario').innerText = `${Math.max(0, adversario.vidaAtual)}/${adversario.vidaMaxima}`;
    document.getElementById('ultima-acao-adversario').innerText = `Última Ação: ${adversario.ultimaAcao || '-'}`;

    // --- Atualização do Log ---
    if (logAcoesTurno && logAcoesTurno.length > 0) {
        // Se for um log de erro (não tem [TXX]), usa o turno atual.
        const turnoParaLog = logAcoesTurno[0].startsWith("ERRO") ? turnoAtual : (turnoAtual - 1);
        
        logGeral.push(...logAcoesTurno.map(log => 
            // Adiciona a formatação de turno e a cor de erro, se aplicável
            log.startsWith("ERRO") 
            ? `<span style="color: red;">[T${turnoParaLog}] ${log}</span>` 
            : `[T${turnoParaLog}] ${log}`
        ));
    }
    
    const logElement = document.getElementById('log-acoes');
    logElement.innerHTML = logGeral.slice().reverse().map(log => `<li>${log}</li>`).join('');

    const btnCurar = document.getElementById('btn-curar');
    btnCurar.disabled = (jogador.ultimaAcao === 'Curar');

    if (partida.status !== 'Em Jogo') {
        document.getElementById('status-jogo').innerHTML = `<span style="color: yellow;">FIM DE JOGO: ${partida.status}!</span>`;
        // Desabilita botões de ação
        document.querySelector('.acoes').style.display = 'none';
        document.getElementById('btn-novo-jogo').style.display = 'block';
    }
}



async function iniciarJogo(classe) {
    try {
        const response = await fetch(`${API_BASE_URL}/iniciar?classeJogadorNome=${classe}`, { method: 'POST' });
        
        if (!response.ok) throw new Error(`Falha ao iniciar jogo. Status: ${response.status}`);
        
        const data = await response.json();
        
        partidaId = data.id;
        logGeral = []; 
        
        document.getElementById('tela-selecao').style.display = 'none';
        document.getElementById('tela-jogo').style.display = 'block';

        atualizarUI(data, ["Partida iniciada! Escolha sua primeira ação."]);

    } catch (error) {
        console.error("Erro ao iniciar:", error);
        alert('Erro ao iniciar o jogo. Verifique se o Spring Boot está rodando em http://localhost:8080.');
    }
}

async function realizarAcao(acao) {
    if (!partidaId) return;

    try {
        const response = await fetch(`${API_BASE_URL}/${partidaId}/jogar`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ acao: acao })
        });
        
        const data = await response.json();

        if (!response.ok) {
            // Trata o erro de regra (Status 400 Bad Request do JogoController)
            if (response.status === 400 && data.logAcoesTurno) {
                // O log de erro já vem formatado do Controller
                atualizarUI(data.partida, data.logAcoesTurno); 
                return;
            }
            throw new Error(`Erro na API: ${response.status}`);
        }
        
        // Sucesso: Atualiza o estado
        atualizarUI(data.partida, data.logAcoesTurno);

    } catch (error) {
        console.error("Erro ao jogar turno:", error);
        alert('Erro de comunicação com o servidor. Verifique o console para mais detalhes.');
    }
}