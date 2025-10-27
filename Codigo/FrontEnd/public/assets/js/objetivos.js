// Configuração da API - Backend Java
const API_BASE_URL = 'http://localhost:3003';
const OBJETIVOS_API_URL = `${API_BASE_URL}/objetivos`;

let currentAction = null;
let currentId = null;

// Serviço de API - Encapsula todas as chamadas para o backend
const objetivoService = {
    // Buscar todos os objetivos
    getAll: () => {
        return fetch(OBJETIVOS_API_URL)
            .then(response => {
                if (!response.ok) throw new Error('Erro ao buscar objetivos');
                return response.json();
            });
    },

    // Buscar objetivo por ID
    getById: (id) => {
        return fetch(`${OBJETIVOS_API_URL}/${id}`)
            .then(response => {
                if (!response.ok) throw new Error('Objetivo não encontrado');
                return response.json();
            });
    },

    // Criar novo objetivo
    create: (objetivo) => {
        return fetch(OBJETIVOS_API_URL, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(objetivo)
        }).then(response => {
            if (!response.ok) throw new Error('Erro ao criar objetivo');
            return response.json();
        });
    },

    // Atualizar objetivo
    update: (id, objetivo) => {
        return fetch(`${OBJETIVOS_API_URL}/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(objetivo)
        }).then(response => {
            if (!response.ok) throw new Error('Erro ao atualizar objetivo');
            return response.json();
        });
    },

    // Deletar objetivo
    delete: (id) => {
        return fetch(`${OBJETIVOS_API_URL}/${id}`, {
            method: 'DELETE'
        }).then(response => {
            if (!response.ok) throw new Error('Erro ao deletar objetivo');
            return response.json();
        });
    },

    // Adicionar depósito
    addDeposito: (id, deposito) => {
        return fetch(`${OBJETIVOS_API_URL}/${id}/depositos`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(deposito)
        }).then(response => {
            if (!response.ok) throw new Error('Erro ao adicionar depósito');
            return response.json();
        });
    }
};

// Exibe o modal de confirmação
function showConfirmationModal(action, id) {
    currentAction = action;
    currentId = id;

    const confirmationModal = new bootstrap.Modal(document.getElementById('confirmationModal'));
    const confirmationMessage = document.getElementById('confirmationMessage');

    if (action === 'delete') {
        confirmationMessage.textContent = 'Você realmente deseja deletar esse objetivo?';
        document.getElementById('confirmationModalLabel').textContent = 'Deletar objetivo';
    } else if (action === 'complete') {
        confirmationMessage.textContent = 'Você realmente deseja concluir esse objetivo?';
        document.getElementById('confirmationModalLabel').textContent = 'Concluir objetivo';
    }

    confirmationModal.show();
}

// Configura evento do botão de confirmação
document.getElementById('confirmActionBtn').addEventListener('click', () => {
    const confirmationModal = bootstrap.Modal.getInstance(document.getElementById('confirmationModal'));

    if (currentAction === 'delete') {
        removerObjetivo(currentId);
    } else if (currentAction === 'complete') {
        concluirObjetivo(currentId);
    }

    confirmationModal.hide();
});

// Função para exibir notificações
function showNotification(type, message) {
    const notification = document.getElementById('notification');
    const icon = notification.querySelector('i');
    const messageSpan = notification.querySelector('.message');

    notification.className = `notification ${type} visible`;
    messageSpan.textContent = message;

    switch (type) {
        case 'success':
        case 'success-delete':
            icon.className = 'bi bi-check-circle';
            break;
        case 'error':
            icon.className = 'bi bi-exclamation-circle';
            break;
        case 'info':
            icon.className = 'bi bi-info-circle';
            break;
        default:
            icon.className = '';
    }

    setTimeout(() => {
        notification.className = `notification ${type} hidden`;
    }, 3000);
}

// Configura evento do botão salvar
document.querySelector('.btn-save').addEventListener('click', () => {
    const btnSalvar = document.querySelector('.btn-save');
    const mode = btnSalvar.getAttribute('data-mode');
    const id = btnSalvar.getAttribute('data-id');

    if (mode === 'edit' && id) {
        salvarEdicao(id);
    } else {
        salvarNovoObjetivo();
    }
});

// Função para salvar um novo objetivo
async function salvarNovoObjetivo() {
    try {
        const objetivoData = getFormData();
        
        if (!validarFormulario(objetivoData)) {
            showNotification('error', 'Por favor, preencha todos os campos obrigatórios.');
            return;
        }

        const novoObjetivo = {
            nome: objetivoData.nome,
            valor: objetivoData.valorObjetivo,
            valorInicial: objetivoData.valorInicial || 0,
            data: objetivoData.data,
            cor: objetivoData.cor,
            descricao: objetivoData.descricao,
            icone: objetivoData.icone
        };

        await objetivoService.create(novoObjetivo);
        showNotification('success', 'Objetivo salvo com sucesso!');
        await carregarObjetivos();
        fecharModal();
        
    } catch (error) {
        console.error('Erro ao salvar objetivo:', error);
        showNotification('error', 'Erro ao salvar o objetivo.');
    }
}

// Função para salvar edição de objetivo
async function salvarEdicao(id) {
    try {
        const objetivoData = getFormData();
        
        if (!validarFormulario(objetivoData)) {
            showNotification('error', 'Por favor, preencha todos os campos obrigatórios.');
            return;
        }

        const objetivoAtualizado = {
            nome: objetivoData.nome,
            valor: objetivoData.valorObjetivo,
            valorInicial: objetivoData.valorInicial || 0,
            data: objetivoData.data,
            cor: objetivoData.cor,
            descricao: objetivoData.descricao,
            icone: objetivoData.icone
        };

        await objetivoService.update(id, objetivoAtualizado);
        showNotification('success', 'Objetivo atualizado com sucesso!');
        await carregarObjetivos();
        fecharModal();
        
    } catch (error) {
        console.error('Erro ao atualizar objetivo:', error);
        showNotification('error', 'Erro ao atualizar o objetivo.');
    }
}

// Função para carregar e renderizar objetivos
async function carregarObjetivos() {
    try {
        const objetivos = await objetivoService.getAll();
        renderizarObjetivos(objetivos);
    } catch (error) {
        console.error('Erro ao carregar objetivos:', error);
        showNotification('error', 'Erro ao carregar objetivos.');
    }
}

// Função para renderizar objetivos na tela
function renderizarObjetivos(objetivos) {
    const container = document.getElementById('objetivos-container');
    container.innerHTML = '';

    // Card para novo objetivo
    const novoObjetivoCard = `
        <div class="col-md-4">
            <div class="card custom-card text-center p-3" style="cursor: pointer;" data-bs-toggle="modal" data-bs-target="#novoObjetivoModal">
                <div>
                    <i class="bi bi-plus fs-1"></i>
                    <p class="mt-2">Novo objetivo</p>
                </div>
            </div>
        </div>
    `;
    container.innerHTML += novoObjetivoCard;

    if (objetivos.length === 0) {
        container.innerHTML += '<p class="text-center text-muted">Nenhum objetivo encontrado.</p>';
        return;
    }

    // Renderizar cada objetivo
    objetivos.forEach(objetivo => {
        const valor = parseFloat(objetivo.valor) || 0;
        const valorInicial = parseFloat(objetivo.valorInicial) || 0;
        const progresso = valor > 0 ? ((valorInicial / valor) * 100).toFixed(2) : 0;

        const card = `
            <div class="col-md-4">
                <div class="card p-3">
                    <div class="card-body">
                        <div class="d-flex align-items-center">
                            <div class="rounded-circle" style="width: 40px; height: 40px; background-color: ${objetivo.cor}; display: flex; align-items: center; justify-content: center;">
                                <i class="${objetivo.icone}" style="color: #fff; font-size: 20px;"></i>
                            </div>
                            <h5 class="card-title ms-3">${objetivo.nome}</h5>
                        </div>
                        <p class="card-text mt-3">
                            <strong>Data final do objetivo</strong><br>
                            ${formatarData(objetivo.data)}<br>
                            <span class="fw-bold">${progresso}%</span>
                        </p>
                        <div class="progress" style="height: 10px; border-radius: 5px;">
                            <div class="progress-bar" role="progressbar" style="width: ${progresso}%; background-color: ${objetivo.cor};" aria-valuenow="${progresso}" aria-valuemin="0" aria-valuemax="100"></div>
                        </div>
                        <p class="mt-2 text-muted">R$ ${valorInicial.toFixed(2)} / R$ ${valor.toFixed(2)}</p>
                        <div class="d-flex justify-content-between mt-3"> 
                            <i class="bi bi-pencil-square" style="cursor: pointer;" onclick="editarObjetivo(${objetivo.id})"></i>
                            <i class="bi bi-check" style="cursor: pointer; color: green;" onclick="showConfirmationModal('complete', ${objetivo.id})"></i>
                            <i class="bi bi-trash" style="cursor: pointer; color: red;" onclick="showConfirmationModal('delete', ${objetivo.id})"></i>
                            <i class="bi bi-graph-up-arrow" style="cursor: pointer;" onclick="detalharObjetivo(${objetivo.id})"></i>
                        </div>
                    </div>
                </div>
            </div>
        `;
        container.innerHTML += card;
    });
}

// Função para editar objetivo
async function editarObjetivo(id) {
    try {
        const objetivo = await objetivoService.getById(id);
        preencherFormularioEdicao(objetivo, id);
    } catch (error) {
        console.error('Erro ao carregar objetivo para edição:', error);
        showNotification('error', 'Erro ao carregar dados para edição.');
    }
}

// Função para remover objetivo
async function removerObjetivo(id) {
    try {
        await objetivoService.delete(id);
        showNotification('success-delete', 'Objetivo excluído!');
        await carregarObjetivos();
    } catch (error) {
        console.error('Erro ao excluir objetivo:', error);
        showNotification('error', 'Erro ao excluir o objetivo.');
    }
}

// Função para concluir objetivo
async function concluirObjetivo(id) {
    try {
        // Nota: Nosso backend atual não tem campo "concluido"
        // Você pode implementar esta funcionalidade se necessário
        showNotification('info', 'Funcionalidade de conclusão em desenvolvimento.');
    } catch (error) {
        console.error('Erro ao concluir objetivo:', error);
        showNotification('error', 'Erro ao concluir o objetivo.');
    }
}

// Função para detalhar objetivo
function detalharObjetivo(id) {
    window.location.href = `/objetivos/detalhes?id=${id}`;
}

// Funções auxiliares
function getFormData() {
    const nomeObjetivo = document.querySelector('input[placeholder="Novo objetivo"]').value.trim();
    const dataObjetivo = document.querySelector('input[type="date"]').value;
    const inputsValor = document.querySelectorAll('input.text-primary');
    const valorObjetivo = parseFloat(inputsValor[0]?.value.trim());
    const valorInicial = parseFloat(inputsValor[1]?.value.trim());
    const descricao = document.querySelector('textarea')?.value.trim();
    const corSelecionada = document.querySelector('.btn-color.active')?.style.backgroundColor || '#4caf50';
    const iconeSelecionado = document.querySelector('.icone-selecionado')?.dataset.icon || 'fas fa-question-circle';

    return {
        nome: nomeObjetivo,
        data: dataObjetivo,
        valorObjetivo: valorObjetivo,
        valorInicial: valorInicial,
        descricao: descricao,
        cor: corSelecionada,
        icone: iconeSelecionado
    };
}

function validarFormulario(data) {
    return data.nome && data.data && !isNaN(data.valorObjetivo);
}

function preencherFormularioEdicao(objetivo, id) {
    document.querySelector('input[placeholder="Novo objetivo"]').value = objetivo.nome;
    document.querySelector('input[type="date"]').value = objetivo.data;
    document.querySelectorAll('input.text-primary')[0].value = objetivo.valor;
    document.querySelectorAll('input.text-primary')[1].value = objetivo.valorInicial;
    document.querySelector('textarea').value = objetivo.descricao || '';

    document.querySelectorAll('.btn-color').forEach(btn => btn.classList.remove('active'));
    const corAtiva = document.querySelector(`.btn-color[style*="${objetivo.cor}"]`);
    if (corAtiva) corAtiva.classList.add('active');

    const btnSalvar = document.querySelector('.btn-save');
    btnSalvar.setAttribute('data-mode', 'edit');
    btnSalvar.setAttribute('data-id', id);
    btnSalvar.textContent = 'Salvar Alterações';

    const modal = new bootstrap.Modal(document.querySelector('#novoObjetivoModal'));
    modal.show();
}

function formatarData(dataString) {
    if (!dataString) return 'Data não definida';
    try {
        return new Date(dataString).toLocaleDateString('pt-BR');
    } catch (error) {
        return dataString;
    }
}

function fecharModal() {
    const modal = bootstrap.Modal.getInstance(document.querySelector('#novoObjetivoModal'));
    modal.hide();

    const btnSalvar = document.querySelector('.btn-save');
    btnSalvar.setAttribute('data-mode', 'add');
    btnSalvar.setAttribute('data-id', '');
    btnSalvar.textContent = 'Salvar';

    // Limpar formulário
    document.querySelector('input[placeholder="Novo objetivo"]').value = '';
    document.querySelector('input[type="date"]').value = '';
    document.querySelectorAll('input.text-primary').forEach(input => input.value = '');
    document.querySelector('textarea').value = '';
}

// Inicialização
document.addEventListener('DOMContentLoaded', function() {
    carregarObjetivos();
    
    // Configurar evento para fechar modal com Escape
    document.addEventListener('keydown', function(e) {
        if (e.key === 'Escape') {
            fecharModal();
        }
    });
});