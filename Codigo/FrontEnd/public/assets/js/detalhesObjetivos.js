// Configuração da API - Backend Java
const API_BASE_URL = 'http://localhost:3003';
const OBJETIVOS_API_URL = `${API_BASE_URL}/objetivos`;

// Obtém o ID do objetivo pela URL
const urlParams = new URLSearchParams(window.location.search);
const objetivoId = urlParams.get("id");

// Serviço de API
const objetivoService = {
    // Buscar objetivo por ID
    getById: (id) => {
        return fetch(`${OBJETIVOS_API_URL}/${id}`)
            .then(response => {
                if (!response.ok) throw new Error('Objetivo não encontrado');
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
    },

    // Remover depósito (precisaremos ajustar o backend para esta funcionalidade)
    removeDeposito: (objetivoId, depositoId) => {
        // Nota: Esta funcionalidade requer ajuste no backend
        // Por enquanto, vamos implementar uma versão simplificada
        return objetivoService.getById(objetivoId)
            .then(objetivo => {
                const depositoRemovido = objetivo.depositos.find(d => d.id == depositoId);
                const novoValorInicial = objetivo.valorInicial - depositoRemovido.valor;
                
                // Atualizar o objetivo sem o depósito removido
                const objetivoAtualizado = {
                    ...objetivo,
                    valorInicial: novoValorInicial,
                    depositos: objetivo.depositos.filter(d => d.id != depositoId)
                };
                
                return fetch(`${OBJETIVOS_API_URL}/${objetivoId}`, {
                    method: 'PUT',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(objetivoAtualizado)
                });
            });
    }
};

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

// Carrega os detalhes do objetivo
async function carregarDetalhes() {
    try {
        if (!objetivoId) {
            showNotification('error', 'ID do objetivo não encontrado na URL');
            return;
        }

        const objetivo = await objetivoService.getById(objetivoId);
        renderizarDetalhesObjetivo(objetivo);
        
    } catch (error) {
        console.error('Erro ao carregar detalhes:', error);
        showNotification('error', 'Erro ao carregar detalhes do objetivo');
    }
}

// Renderiza os detalhes do objetivo na tela
function renderizarDetalhesObjetivo(objetivo) {
    document.getElementById("titulo-objetivo").textContent = `Detalhes: ${objetivo.nome}`;
    document.getElementById("nome-objetivo").textContent = objetivo.nome;
    document.getElementById("data-objetivo").textContent = `Data final: ${formatarData(objetivo.data)}`;
    document.getElementById("valor-total").textContent = `R$ ${objetivo.valor.toFixed(2)}`;
    document.getElementById("valor-atual").textContent = `R$ ${objetivo.valorInicial.toFixed(2)}`;

    // Calcula e exibe o progresso
    const progresso = calcularProgresso(objetivo.valorInicial, objetivo.valor);
    atualizarBarraProgresso(progresso, objetivo.cor);

    // Exibe os depósitos
    exibirDepositos(objetivo.depositos || []);
}

// Calcula o progresso do objetivo
function calcularProgresso(valorAtual, valorTotal) {
    if (valorTotal > 0) {
        return (valorAtual / valorTotal) * 100;
    }
    return 0;
}

// Atualiza a barra de progresso
function atualizarBarraProgresso(progresso, cor) {
    const progressBar = document.getElementById("progresso");
    const progressBarFill = document.querySelector(".progress-bar");

    if (progressBar) {
        progressBar.textContent = `${Math.round(progresso)}%`;
    }

    if (progressBarFill) {
        progressBarFill.style.width = `${progresso}%`;
        progressBarFill.style.backgroundColor = cor || '#4caf50';
    }
}

// Abre o modal para adicionar depósito
function abrirModalDeposito() {
    // Limpar formulário
    document.getElementById("valor-deposito").value = '';
    document.getElementById("data-deposito").value = '';
    
    const modalDeposito = new bootstrap.Modal(document.getElementById("modalDeposito"));
    modalDeposito.show();
}

// Fecha o modal de depósito
function fecharModalDeposito() {
    const modalDeposito = bootstrap.Modal.getInstance(document.getElementById("modalDeposito"));
    modalDeposito.hide();
}

// Função para salvar o depósito
async function adicionarDeposito() {
    try {
        const valorDeposito = parseFloat(document.getElementById("valor-deposito").value);
        const dataDeposito = document.getElementById("data-deposito").value;

        if (!validarDeposito(valorDeposito, dataDeposito)) {
            return;
        }

        const deposito = {
            valor: valorDeposito,
            data: dataDeposito
        };

        await objetivoService.addDeposito(objetivoId, deposito);
        
        showNotification('success', 'Depósito adicionado com sucesso!');
        fecharModalDeposito();
        await carregarDetalhes(); // Recarrega os dados atualizados
        
    } catch (error) {
        console.error('Erro ao adicionar depósito:', error);
        showNotification('error', 'Erro ao adicionar depósito');
    }
}

// Valida os dados do depósito
function validarDeposito(valor, data) {
    if (isNaN(valor) || valor <= 0) {
        showNotification('error', 'Por favor, insira um valor válido!');
        return false;
    }

    if (!data) {
        showNotification('error', 'Por favor, insira uma data!');
        return false;
    }

    // Verificar se a data não é futura
    const dataDeposito = new Date(data);
    const hoje = new Date();
    hoje.setHours(0, 0, 0, 0);

    if (dataDeposito > hoje) {
        showNotification('error', 'A data do depósito não pode ser futura!');
        return false;
    }

    return true;
}

// Exibe a lista de depósitos
function exibirDepositos(depositos) {
    const listaDepositos = document.getElementById("lista-depositos");
    
    if (!listaDepositos) {
        console.error('Elemento lista-depositos não encontrado');
        return;
    }

    listaDepositos.innerHTML = "";

    if (depositos.length === 0) {
        listaDepositos.innerHTML = `
            <div class="text-center text-muted py-3">
                <i class="bi bi-piggy-bank fs-1"></i>
                <p class="mt-2">Nenhum depósito registrado</p>
            </div>
        `;
        return;
    }

    // Ordenar depósitos por data (mais recente primeiro)
    depositos.sort((a, b) => new Date(b.data) - new Date(a.data));

    depositos.forEach((deposito) => {
        const depositoItem = document.createElement("div");
        depositoItem.className = "d-flex justify-content-between align-items-center mb-3 p-3 border rounded";
        depositoItem.innerHTML = `
            <div class="d-flex align-items-center">
                <i class="bi bi-arrow-down-circle text-success fs-4 me-3"></i>
                <div>
                    <div class="fw-bold">${formatarData(deposito.data)}</div>
                    <small class="text-muted">Depósito realizado</small>
                </div>
            </div>
            <div class="d-flex align-items-center">
                <span class="text-success fw-bold me-3">R$ ${deposito.valor.toFixed(2)}</span>
                <button class="btn btn-sm btn-outline-danger" onclick="removerDeposito(${deposito.id})" title="Remover depósito">
                    <i class="bi bi-trash"></i>
                </button>
            </div>
        `;
        listaDepositos.appendChild(depositoItem);
    });
}

// Função para remover depósito
async function removerDeposito(depositoId) {
    if (!confirm('Tem certeza que deseja remover este depósito?')) {
        return;
    }

    try {
        // Nota: Esta é uma implementação temporária
        // Em produção, o backend deveria ter um endpoint específico para remover depósitos
        await objetivoService.removeDeposito(objetivoId, depositoId);
        
        showNotification('success-delete', 'Depósito removido com sucesso!');
        await carregarDetalhes();
        
    } catch (error) {
        console.error('Erro ao remover depósito:', error);
        showNotification('error', 'Erro ao remover depósito');
    }
}

// Função para formatar data
function formatarData(dataString) {
    if (!dataString) return 'Data não informada';
    
    try {
        return new Date(dataString).toLocaleDateString('pt-BR');
    } catch (error) {
        return dataString;
    }
}

// Função para voltar à página anterior
function voltarParaObjetivos() {
    window.location.href = '/objetivos';
}

// Configuração de eventos quando a página carrega
document.addEventListener('DOMContentLoaded', function() {
    // Configurar evento do botão de adicionar depósito
    const btnAdicionarDeposito = document.getElementById('btn-adicionar-deposito');
    if (btnAdicionarDeposito) {
        btnAdicionarDeposito.addEventListener('click', adicionarDeposito);
    }

    // Configurar evento do botão de abrir modal
    const btnAbrirModal = document.getElementById('btn-abrir-modal-deposito');
    if (btnAbrirModal) {
        btnAbrirModal.addEventListener('click', abrirModalDeposito);
    }

    // Configurar evento do botão voltar
    const btnVoltar = document.getElementById('btn-voltar');
    if (btnVoltar) {
        btnVoltar.addEventListener('click', voltarParaObjetivos);
    }

    // Configurar evento do formulário (submit com Enter)
    const formDeposito = document.getElementById('form-deposito');
    if (formDeposito) {
        formDeposito.addEventListener('submit', function(e) {
            e.preventDefault();
            adicionarDeposito();
        });
    }

    // Carregar detalhes do objetivo
    carregarDetalhes();
});

// Adicionar suporte para tecla Escape no modal
document.addEventListener('keydown', function(e) {
    if (e.key === 'Escape') {
        fecharModalDeposito();
    }
});