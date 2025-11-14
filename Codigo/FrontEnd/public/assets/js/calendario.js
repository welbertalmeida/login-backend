// ============================
// Variáveis globais
// ============================
const API_URL = 'http://localhost:3003/calendario';

const modalOverlay = document.getElementById('modalOverlay');
const formLembrete = document.getElementById('formLembrete');
const modalDetalhes = document.getElementById('modalDetalhesOverlay');
const detalhesContent = document.getElementById('modalDetalhesContent');

const calendarioDiv = document.getElementById('calendario');
const mesAnoDiv = document.getElementById('mesAno');

let dataAtual = dayjs();
let dataSelecionada = null;
let eventoSelecionado = null;

// ============================
// Abrir/fechar modal de criação
// ============================
function abrirModal(data) {
  modalOverlay.classList.add('show');
  modalOverlay.classList.remove('hidden');
  document.getElementById('data').value = data;
  dataSelecionada = data;
}

function fecharModal() {
  modalOverlay.classList.remove('show');
  modalOverlay.classList.add('hidden');
  formLembrete.reset();
  dataSelecionada = null;
}

// ============================
// Buscar eventos por mês (otimizado)
// ============================
async function buscarEventosPorMes(ano, mes) {
  try {
    const resp = await fetch(`${API_URL}/mes/${ano}/${mes}`);
    if (!resp.ok) throw new Error('Erro ao buscar eventos do mês');
    return await resp.json();
  } catch (err) {
    console.error('Falha ao buscar eventos do mês:', err);
    return [];
  }
}

// ============================
// Gerar calendário
// ============================
async function gerarCalendario() {
  const mesAtual = dataAtual.month();
  const anoAtual = dataAtual.year();
  
  // Buscar eventos apenas do mês atual para otimização
  const eventos = await buscarEventosPorMes(anoAtual, mesAtual + 1);

  const primeiroDiaSemana = dayjs(new Date(anoAtual, mesAtual, 1)).day();
  const ultimoDia = dayjs(new Date(anoAtual, mesAtual + 1, 0)).date();

  calendarioDiv.innerHTML = '';
  mesAnoDiv.textContent = dataAtual.format('MMMM [de] YYYY');

  // Dias vazios antes do primeiro dia
  for (let i = 0; i < primeiroDiaSemana; i++) {
    const divVazia = document.createElement('div');
    calendarioDiv.appendChild(divVazia);
  }

  // Gerar os dias
  for (let dia = 1; dia <= ultimoDia; dia++) {
    const dateISO = dayjs(new Date(anoAtual, mesAtual, dia)).format('YYYY-MM-DD');
    const hojeISO = dayjs().format('YYYY-MM-DD');

    // Filtrar eventos do dia
    const eventosDoDia = eventos.filter(e => e.data === dateISO);

    // Definir a cor do quadrado baseado nos eventos
    let corDia = 'bg-gray-50'; // padrão sem evento
    if (eventosDoDia.length > 0) {
      const todosConcluidos = eventosDoDia.every(e => e.concludo === true);
      const algumPendente = eventosDoDia.some(e => e.concludo === false);

      if (todosConcluidos) {
        corDia = 'bg-green-200'; // todos concluídos
      } else if (algumPendente) {
        corDia = 'bg-red-200'; // algum pendente
      }
    }

    const divDia = document.createElement('div');
    divDia.className = `
      p-3 rounded-xl text-center relative cursor-pointer transition border
      ${hojeISO === dateISO ? 'border-blue-400 font-bold' : 'border-gray-300'}
      ${corDia} hover:bg-opacity-80
    `;

    // Número do dia
    const numero = document.createElement('div');
    numero.className = 'font-semibold';
    numero.textContent = dia;
    divDia.appendChild(numero);

    // Adiciona títulos dos eventos
    if (eventosDoDia.length > 0) {
      const eventosContainer = document.createElement('div');
      eventosContainer.className = 'mt-2 space-y-1 text-left';

      eventosDoDia.forEach(evento => {
        const item = document.createElement('div');
        item.className = `text-xs truncate cursor-pointer text-gray-900 font-medium ${
          evento.concludo ? 'line-through opacity-70' : ''
        }`;
        item.textContent = evento.titulo;

        // Clique no evento abre modal de detalhes
        item.addEventListener('click', (ev) => {
          ev.stopPropagation();
          abrirModalDetalhes(evento);
        });

        eventosContainer.appendChild(item);
      });

      divDia.appendChild(eventosContainer);
    }

    // Clique no quadrado abre modal para criar novo evento
    divDia.addEventListener('click', () => abrirModal(dateISO));

    calendarioDiv.appendChild(divDia);
  }
}

// ============================
// Modal de detalhes
// ============================
function abrirModalDetalhes(evento) {
  eventoSelecionado = evento;

  detalhesContent.innerHTML = `
    <h2 class="text-xl font-bold mb-4">Detalhes do Evento</h2>
    <p><strong>Título:</strong> ${evento.titulo}</p>
    <p><strong>Descrição:</strong> ${evento.descricao || 'Nenhuma descrição'}</p>
    <p><strong>Data:</strong> ${dayjs(evento.data).format('DD/MM/YYYY')}</p>
    <p><strong>Tipo:</strong> ${evento.tipo}</p>
    <p><strong>Concluído:</strong> ${evento.concludo ? 'Sim' : 'Não'}</p>
    ${evento.cor ? `<p><strong>Cor:</strong> <span style="color: ${evento.cor}">${evento.cor}</span></p>` : ''}
    ${evento.localizacao ? `<p><strong>Localização:</strong> ${evento.localizacao}</p>` : ''}
    ${evento.prioridade ? `<p><strong>Prioridade:</strong> ${evento.prioridade}</p>` : ''}
    <div class="mt-4 flex space-x-2">
      <button onclick="excluirEvento(${evento.id})"
        class="bg-red-600 text-white px-4 py-2 rounded hover:bg-red-700 transition">
        Excluir
      </button>
      ${!evento.concludo ? `
        <button onclick="marcarConcluido(${evento.id})"
          class="bg-green-600 text-white px-4 py-2 rounded hover:bg-green-700 transition">
          Marcar como Concluído
        </button>
      ` : `
        <button onclick="desfazerConclusao(${evento.id})"
          class="bg-yellow-600 text-white px-4 py-2 rounded hover:bg-yellow-700 transition">
          Desfazer Conclusão
        </button>
      `}
      <button onclick="fecharModalDetalhes()"
        class="bg-gray-400 text-white px-4 py-2 rounded hover:bg-gray-500 transition">
        Fechar
      </button>
    </div>
  `;

  modalDetalhes.classList.add('show');
  modalDetalhes.classList.remove('hidden');
}

function fecharModalDetalhes() {
  modalDetalhes.classList.remove('show');
  modalDetalhes.classList.add('hidden');
  detalhesContent.innerHTML = '';
  eventoSelecionado = null;
}

// ============================
// Excluir evento
// ============================
async function excluirEvento(id) {
  if (!confirm('Tem certeza que deseja excluir este evento?')) return;

  try {
    const response = await fetch(`${API_URL}/${id}`, { method: 'DELETE' });
    if (!response.ok) throw new Error('Erro ao excluir evento');

    alert('Evento excluído com sucesso!');
    fecharModalDetalhes();
    gerarCalendario();
  } catch (erro) {
    console.error('Erro ao excluir evento:', erro);
    alert('Não foi possível excluir o evento.');
  }
}

// ============================
// Marcar evento como concluído
// ============================
async function marcarConcluido(id) {
  try {
    const response = await fetch(`${API_URL}/${id}/concluir`, { 
      method: 'PUT' 
    });
    
    if (!response.ok) throw new Error('Erro ao marcar como concluído');

    alert('Evento marcado como concluído!');
    fecharModalDetalhes();
    gerarCalendario();
  } catch (erro) {
    console.error('Erro ao marcar como concluído:', erro);
    alert('Não foi possível marcar o evento como concluído.');
  }
}

// ============================
// Desfazer conclusão do evento
// ============================
async function desfazerConclusao(id) {
  try {
    const response = await fetch(`${API_URL}/${id}/desfazer-conclusao`, { 
      method: 'PUT' 
    });
    
    if (!response.ok) throw new Error('Erro ao desfazer conclusão');

    alert('Conclusão desfeita!');
    fecharModalDetalhes();
    gerarCalendario();
  } catch (erro) {
    console.error('Erro ao desfazer conclusão:', erro);
    alert('Não foi possível desfazer a conclusão do evento.');
  }
}

// ============================
// Salvar novo evento
// ============================
formLembrete.addEventListener('submit', async (event) => {
  event.preventDefault();

  const dadosEvento = {
    titulo: document.getElementById('titulo').value,
    descricao: document.getElementById('descricao').value,
    data: dataSelecionada,
    tipo: document.getElementById('tipo').value,
    concluido: document.getElementById('concluido').checked, // CORRIGIDO: concluido
    cor: document.getElementById('cor').value,
    localizacao: document.getElementById('localizacao').value,
    prioridade: "media",
    notificar: false,
    usuarioId: 1
  };

  console.log('Enviando dados:', dadosEvento);

  try {
    const response = await fetch(API_URL, {
      method: 'POST',
      headers: { 
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(dadosEvento),
    });

    const responseText = await response.text();
    console.log('Resposta completa:', responseText);

    if (!response.ok) {
      throw new Error(`Erro ${response.status}: ${responseText}`);
    }

    const result = JSON.parse(responseText);
    console.log('Evento salvo com sucesso:', result);
    
    alert('Evento salvo com sucesso!');
    fecharModal();
    gerarCalendario();
    
  } catch (erro) {
    console.error('Erro detalhado:', erro);
    alert('Erro ao salvar evento: ' + erro.message);
  }
});

// ============================
// Navegar entre meses
// ============================
function mudarMes(incremento) {
  dataAtual = dataAtual.add(incremento, 'month');
  gerarCalendario();
}

// ============================
// Inicializar
// ============================
window.addEventListener('DOMContentLoaded', gerarCalendario);