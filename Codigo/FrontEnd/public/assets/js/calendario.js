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
      const todosConcluidos = eventosDoDia.every(e => e.concluido === true);
      const algumPendente = eventosDoDia.some(e => e.concluido === false);

      if (todosConcluidos) {
        // VERDE - Todos os eventos do dia estão concluídos
        corDia = 'bg-green-100 border-green-300';
      } else if (algumPendente) {
        // VERMELHO - Pelo menos um evento pendente
        corDia = 'bg-red-100 border-red-300';
      }
    }

    const divDia = document.createElement('div');
    divDia.className = `
      p-3 rounded-xl text-center relative cursor-pointer transition border-2
      ${hojeISO === dateISO ? 'border-blue-400 font-bold bg-blue-50' : 'border-gray-200'}
      ${corDia} hover:shadow-md hover:scale-105 transform transition-all duration-200
    `;

    // Número do dia
    const numero = document.createElement('div');
    numero.className = `font-semibold ${hojeISO === dateISO ? 'text-blue-700' : 'text-gray-700'}`;
    numero.textContent = dia;
    divDia.appendChild(numero);

    // Adiciona títulos dos eventos com cores individuais
    if (eventosDoDia.length > 0) {
      const eventosContainer = document.createElement('div');
      eventosContainer.className = 'mt-2 space-y-1 text-left';

      eventosDoDia.forEach(evento => {
        const item = document.createElement('div');
        
        // Cor individual para cada evento baseada no status
        const corEvento = evento.concluido ? 'text-green-700 bg-green-50' : 'text-red-700 bg-red-50';
        
        item.className = `text-xs px-2 py-1 rounded cursor-pointer font-medium truncate ${corEvento} ${
          evento.concluido ? 'line-through opacity-80' : 'font-semibold'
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

    // Indicador visual de status no canto do dia
    if (eventosDoDia.length > 0) {
      const statusIndicator = document.createElement('div');
      statusIndicator.className = `absolute top-1 right-1 w-2 h-2 rounded-full ${
        eventosDoDia.every(e => e.concluido) ? 'bg-green-500' : 'bg-red-500'
      }`;
      divDia.appendChild(statusIndicator);
    }

    // Clique no quadrado abre modal para criar novo evento
    divDia.addEventListener('click', () => abrirModal(dateISO));

    calendarioDiv.appendChild(divDia);
  }
}

// ============================
// Modal de detalhes atualizado
// ============================
function abrirModalDetalhes(evento) {
  eventoSelecionado = evento;

  // Cor do badge baseada no status
  const statusBadge = evento.concluido 
    ? '<span class="bg-green-100 text-green-800 px-2 py-1 rounded-full text-sm font-medium">Concluído</span>'
    : '<span class="bg-red-100 text-red-800 px-2 py-1 rounded-full text-sm font-medium">Pendente</span>';

  detalhesContent.innerHTML = `
    <h2 class="text-xl font-bold mb-4 flex justify-between items-center">
      <span>Detalhes do Evento</span>
      ${statusBadge}
    </h2>
    
    <div class="space-y-3">
      <div class="flex items-start">
        <strong class="w-24 flex-shrink-0">Título:</strong>
        <span class="${evento.concluido ? 'line-through text-gray-600' : 'text-gray-800'}">${evento.titulo}</span>
      </div>
      
      <div class="flex items-start">
        <strong class="w-24 flex-shrink-0">Descrição:</strong>
        <span class="${evento.concluido ? 'line-through text-gray-600' : 'text-gray-800'}">${evento.descricao || 'Nenhuma descrição'}</span>
      </div>
      
      <div class="flex items-center">
        <strong class="w-24 flex-shrink-0">Data:</strong>
        <span>${dayjs(evento.data).format('DD/MM/YYYY')}</span>
      </div>
      
      <div class="flex items-center">
        <strong class="w-24 flex-shrink-0">Tipo:</strong>
        <span>${evento.tipo}</span>
      </div>
      
      <div class="flex items-center">
        <strong class="w-24 flex-shrink-0">Status:</strong>
        <span class="font-semibold ${evento.concluido ? 'text-green-600' : 'text-red-600'}">
          ${evento.concluido ? 'Concluído' : 'Pendente'}
        </span>
      </div>
    </div>

    ${evento.cor ? `
      <div class="flex items-center mt-3">
        <strong class="w-24 flex-shrink-0">Cor:</strong>
        <div class="w-6 h-6 rounded border" style="background-color: ${evento.cor}"></div>
        <span class="ml-2 text-sm">${evento.cor}</span>
      </div>
    ` : ''}
    
    ${evento.localizacao ? `
      <div class="flex items-start mt-3">
        <strong class="w-24 flex-shrink-0">Localização:</strong>
        <span>${evento.localizacao}</span>
      </div>
    ` : ''}
    
    ${evento.prioridade ? `
      <div class="flex items-center mt-3">
        <strong class="w-24 flex-shrink-0">Prioridade:</strong>
        <span class="capitalize">${evento.prioridade}</span>
      </div>
    ` : ''}

    <div class="mt-6 flex space-x-2 flex-wrap gap-2">
      <button id="btnExcluirEvento" class="bg-red-600 text-white px-4 py-2 rounded-lg hover:bg-red-700 transition flex-1 min-w-[120px]">
        <i class="bi bi-trash mr-2"></i>Excluir
      </button>
      
      ${!evento.concluido ? `
        <button id="btnConcluirEvento" class="bg-green-600 text-white px-4 py-2 rounded-lg hover:bg-green-700 transition flex-1 min-w-[120px]">
          <i class="bi bi-check-circle mr-2"></i>Concluir
        </button>
      ` : `
        <button id="btnReabrirEvento" class="bg-yellow-600 text-white px-4 py-2 rounded-lg hover:bg-yellow-700 transition flex-1 min-w-[120px]">
          <i class="bi bi-arrow-counterclockwise mr-2"></i>Reabrir
        </button>
      `}
      
      <button id="btnFecharDetalhes" class="bg-gray-500 text-white px-4 py-2 rounded-lg hover:bg-gray-600 transition flex-1 min-w-[120px]">
        <i class="bi bi-x-lg mr-2"></i>Fechar
      </button>
    </div>
  `;

  // Adicionar event listeners após criar o HTML
  adicionarEventListenersDetalhes(evento.id);

  modalDetalhes.classList.add('show');
  modalDetalhes.classList.remove('hidden');
}

function adicionarEventListenersDetalhes(eventoId) {
  // Botão Excluir
  const btnExcluir = document.getElementById('btnExcluirEvento');
  if (btnExcluir) {
    btnExcluir.addEventListener('click', () => excluirEvento(eventoId));
  }

  // Botão Concluir
  const btnConcluir = document.getElementById('btnConcluirEvento');
  if (btnConcluir) {
    btnConcluir.addEventListener('click', () => marcarConcluido(eventoId));
  }

  // Botão Reabrir
  const btnReabrir = document.getElementById('btnReabrirEvento');
  if (btnReabrir) {
    btnReabrir.addEventListener('click', () => desfazerConclusao(eventoId));
  }

  // Botão Fechar
  const btnFechar = document.getElementById('btnFecharDetalhes');
  if (btnFechar) {
    btnFechar.addEventListener('click', fecharModalDetalhes);
  }
}

// ============================
// Excluir evento
// ============================
async function excluirEvento(id) {
  if (!confirm('Tem certeza que deseja excluir este evento?')) return;

  try {
    const response = await fetch(`${API_URL}/${id}`, { method: 'DELETE' });
    
    if (!response.ok) {
      const errorText = await response.text();
      throw new Error(`Erro ${response.status}: ${errorText}`);
    }

    console.log('Evento excluído com sucesso');
    fecharModalDetalhes();
    gerarCalendario();
  } catch (erro) {
    console.error('Erro ao excluir evento:', erro);
    alert('Não foi possível excluir o evento: ' + erro.message);
  }
}

// ============================
// Marcar evento como concluído
// ============================
async function marcarConcluido(id) {
  try {
    console.log('Marcando evento como concluído:', id);
    
    const response = await fetch(`${API_URL}/${id}/concluir`, { 
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json'
      }
    });
    
    if (!response.ok) {
      const errorText = await response.text();
      throw new Error(`Erro ${response.status}: ${errorText}`);
    }

    console.log('Evento marcado como concluído com sucesso');
    fecharModalDetalhes();
    gerarCalendario();
  } catch (erro) {
    console.error('Erro ao marcar como concluído:', erro);
    alert('Não foi possível marcar o evento como concluído: ' + erro.message);
  }
}

// ============================
// Desfazer conclusão do evento
// ============================
async function desfazerConclusao(id) {
  try {
    console.log('Desfazendo conclusão do evento:', id);
    
    const response = await fetch(`${API_URL}/${id}/desfazer-conclusao`, { 
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json'
      }
    });
    
    if (!response.ok) {
      const errorText = await response.text();
      throw new Error(`Erro ${response.status}: ${errorText}`);
    }

    console.log('Conclusão desfeita com sucesso');
    fecharModalDetalhes();
    gerarCalendario();
  } catch (erro) {
    console.error('Erro ao desfazer conclusão:', erro);
    alert('Não foi possível desfazer a conclusão do evento: ' + erro.message);
  }
}

function fecharModalDetalhes() {
  modalDetalhes.classList.remove('show');
  modalDetalhes.classList.add('hidden');
  detalhesContent.innerHTML = '';
  eventoSelecionado = null;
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