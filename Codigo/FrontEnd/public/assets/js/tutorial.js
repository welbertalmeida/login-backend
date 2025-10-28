// Configuração da API - Backend Java
const API_BASE_URL = 'http://localhost:3003';
const TUTORIAIS_API_URL = `${API_BASE_URL}/tutoriais`;

// Serviço de API
const tutorialService = {
    // Buscar todos os tutoriais
    getAll: () => {
        return fetch(TUTORIAIS_API_URL)
            .then(response => {
                if (!response.ok) throw new Error('Erro ao buscar tutoriais');
                return response.json();
            });
    },

    // Buscar tutorial por ID
    getById: (id) => {
        return fetch(`${TUTORIAIS_API_URL}/${id}`)
            .then(response => {
                if (!response.ok) throw new Error('Tutorial não encontrado');
                return response.json();
            });
    },

    // Criar novo tutorial
    create: (tutorial) => {
        return fetch(TUTORIAIS_API_URL, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(tutorial)
        }).then(response => {
            if (!response.ok) throw new Error('Erro ao criar tutorial');
            return response.json();
        });
    },

    // Atualizar tutorial
    update: (id, tutorial) => {
        return fetch(`${TUTORIAIS_API_URL}/${id}`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(tutorial)
        }).then(response => {
            if (!response.ok) throw new Error('Erro ao atualizar tutorial');
            return response.json();
        });
    },

    // Deletar tutorial
    delete: (id) => {
        return fetch(`${TUTORIAIS_API_URL}/${id}`, {
            method: 'DELETE'
        }).then(response => {
            if (!response.ok) throw new Error('Erro ao deletar tutorial');
            return response.json();
        });
    }
};

// Variáveis globais
let currentEditId = null;

// Função para exibir notificações
function showNotification(type, message) {
    // Se já existe um sistema de notificação, use-o
    const notification = document.getElementById('notification');
    if (notification) {
        const icon = notification.querySelector('i');
        const messageSpan = notification.querySelector('.message');

        notification.className = `notification ${type} visible`;
        messageSpan.textContent = message;

        switch (type) {
            case 'success':
                icon.className = 'bi bi-check-circle';
                break;
            case 'error':
                icon.className = 'bi bi-exclamation-circle';
                break;
            case 'warning':
                icon.className = 'bi bi-exclamation-triangle';
                break;
            default:
                icon.className = 'bi bi-info-circle';
        }

        setTimeout(() => {
            notification.className = `notification ${type} hidden`;
        }, 4000);
    } else {
        // Fallback para alert simples
        const alertClass = type === 'success' ? 'alert-success' : 
                          type === 'error' ? 'alert-danger' : 'alert-warning';
        
        // Criar alerta temporário
        const alertDiv = document.createElement('div');
        alertDiv.className = `alert ${alertClass} alert-dismissible fade show position-fixed`;
        alertDiv.style.cssText = 'top: 20px; right: 20px; z-index: 1050; min-width: 300px;';
        alertDiv.innerHTML = `
            ${message}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        `;
        
        document.body.appendChild(alertDiv);
        
        // Remover após 4 segundos
        setTimeout(() => {
            if (alertDiv.parentNode) {
                alertDiv.parentNode.removeChild(alertDiv);
            }
        }, 4000);
    }
}

// Função para validar o formulário
function validateForm() {
    const url = document.getElementById("inputUrl").value.trim();
    const titulo = document.getElementById("inputTitulo").value.trim();
    const descricao = document.getElementById("inputDescricao").value.trim();
    const youtubeId = document.getElementById("inputYoutubeId").value.trim();
    const duracao = document.getElementById("inputDuracao").value.trim();

    if (!titulo) {
        showNotification('error', 'Título é obrigatório');
        document.getElementById("inputTitulo").focus();
        return false;
    }

    if (!descricao) {
        showNotification('error', 'Descrição é obrigatória');
        document.getElementById("inputDescricao").focus();
        return false;
    }

    if (duracao && isNaN(duracao)) {
        showNotification('error', 'Duração deve ser um número válido');
        document.getElementById("inputDuracao").focus();
        return false;
    }

    return true;
}

// Limpar formulário
function clearForm() {
    document.getElementById("inputUrl").value = "";
    document.getElementById("inputTitulo").value = "";
    document.getElementById("inputDescricao").value = "";
    document.getElementById("inputYoutubeId").value = "";
    document.getElementById("inputDuracao").value = "";
    currentEditId = null;
    
    // Restaurar botão de adicionar
    const updateBtn = document.getElementById("Update");
    const addBtn = document.getElementById("Add");
    if (updateBtn && addBtn) {
        updateBtn.style.display = 'none';
        addBtn.style.display = 'block';
    }
}

// Exibir dados na tabela
async function showData() {
    try {
        showLoading(true);
        const videoList = await tutorialService.getAll();
        renderTable(videoList);
    } catch (error) {
        console.error('Erro ao buscar dados:', error);
        showNotification('error', 'Erro ao carregar tutoriais');
    } finally {
        showLoading(false);
    }
}

// Renderizar tabela
function renderTable(videoList) {
    const tbody = document.querySelector("#crudTable tbody");
    if (!tbody) {
        console.error('Elemento #crudTable tbody não encontrado');
        return;
    }

    if (videoList.length === 0) {
        tbody.innerHTML = `
            <tr>
                <td colspan="7" class="text-center text-muted py-4">
                    <i class="bi bi-film fs-1"></i>
                    <p class="mt-2">Nenhum tutorial encontrado</p>
                </td>
            </tr>
        `;
        return;
    }

    let html = "";
    videoList.forEach((element) => {
        html += `<tr data-id="${element.id}">`;
        html += `<td>${truncateText(element.url || '', 50)}</td>`;
        html += `<td><strong>${escapeHtml(element.titulo)}</strong></td>`;
        html += `<td>${truncateText(element.descricao || '', 80)}</td>`;
        html += `<td><code>${escapeHtml(element.youtubeId || '')}</code></td>`;
        html += `<td>${element.duracao ? element.duracao + ' min' : '-'}</td>`;
        html += `<td>${formatDate(element.dataCriacao)}</td>`;
        html += `<td>
            <div class="btn-group btn-group-sm">
                <button onclick="editData(${element.id})" class="btn btn-warning" title="Editar">
                    <i class="bi bi-pencil"></i>
                </button>
                <button onclick="deleteData(${element.id})" class="btn btn-danger" title="Deletar">
                    <i class="bi bi-trash"></i>
                </button>
            </div>
        </td>`;
        html += "</tr>";
    });
    
    tbody.innerHTML = html;
}

// Adicionar novo tutorial
async function addData(event) {
    if (event) event.preventDefault();
    
    if (!validateForm()) {
        return;
    }

    try {
        showLoading(true);
        
        const tutorial = {
            url: document.getElementById("inputUrl").value.trim(),
            titulo: document.getElementById("inputTitulo").value.trim(),
            descricao: document.getElementById("inputDescricao").value.trim(),
            youtubeId: document.getElementById("inputYoutubeId").value.trim(),
            duracao: parseInt(document.getElementById("inputDuracao").value) || 0
        };

        await tutorialService.create(tutorial);
        
        showNotification('success', 'Tutorial adicionado com sucesso!');
        clearForm();
        await showData();
        
    } catch (error) {
        console.error('Erro ao adicionar tutorial:', error);
        showNotification('error', 'Erro ao adicionar tutorial');
    } finally {
        showLoading(false);
    }
}

// Carregar dados para edição
async function editData(id) {
    try {
        showLoading(true);
        const video = await tutorialService.getById(id);
        
        document.getElementById("inputUrl").value = video.url || '';
        document.getElementById("inputTitulo").value = video.titulo || '';
        document.getElementById("inputDescricao").value = video.descricao || '';
        document.getElementById("inputYoutubeId").value = video.youtubeId || '';
        document.getElementById("inputDuracao").value = video.duracao || '';

        currentEditId = id;
        
        // Mostrar botão de atualizar e esconder o de adicionar
        const updateBtn = document.getElementById("Update");
        const addBtn = document.getElementById("Add");
        if (updateBtn && addBtn) {
            updateBtn.style.display = 'block';
            addBtn.style.display = 'none';
        }
        
        // Scroll para o formulário
        document.querySelector('.container').scrollIntoView({ 
            behavior: 'smooth' 
        });
        
    } catch (error) {
        console.error('Erro ao carregar tutorial para edição:', error);
        showNotification('error', 'Erro ao carregar tutorial');
    } finally {
        showLoading(false);
    }
}

// Atualizar tutorial
async function updateData(event) {
    if (event) event.preventDefault();
    
    if (!currentEditId) {
        showNotification('error', 'Nenhum tutorial selecionado para edição');
        return;
    }

    if (!validateForm()) {
        return;
    }

    try {
        showLoading(true);
        
        const tutorial = {
            url: document.getElementById("inputUrl").value.trim(),
            titulo: document.getElementById("inputTitulo").value.trim(),
            descricao: document.getElementById("inputDescricao").value.trim(),
            youtubeId: document.getElementById("inputYoutubeId").value.trim(),
            duracao: parseInt(document.getElementById("inputDuracao").value) || 0
        };

        await tutorialService.update(currentEditId, tutorial);
        
        showNotification('success', 'Tutorial atualizado com sucesso!');
        clearForm();
        await showData();
        
    } catch (error) {
        console.error('Erro ao atualizar tutorial:', error);
        showNotification('error', 'Erro ao atualizar tutorial');
    } finally {
        showLoading(false);
    }
}

// Deletar tutorial
async function deleteData(id) {
    if (!confirm('Tem certeza que deseja deletar este tutorial?')) {
        return;
    }

    try {
        showLoading(true);
        await tutorialService.delete(id);
        showNotification('success', 'Tutorial deletado com sucesso!');
        await showData();
    } catch (error) {
        console.error('Erro ao deletar tutorial:', error);
        showNotification('error', 'Erro ao deletar tutorial');
    } finally {
        showLoading(false);
    }
}

// Cancelar edição
function cancelEdit() {
    clearForm();
    showNotification('info', 'Edição cancelada');
}

// Funções auxiliares
function showLoading(show) {
    const loading = document.getElementById('loadingTutoriais');
    if (loading) {
        loading.style.display = show ? 'block' : 'none';
    }
}

function truncateText(text, maxLength) {
    if (!text) return '';
    if (text.length <= maxLength) return escapeHtml(text);
    return escapeHtml(text.substring(0, maxLength)) + '...';
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function formatDate(dateString) {
    if (!dateString) return '-';
    try {
        const date = new Date(dateString);
        return date.toLocaleDateString('pt-BR');
    } catch (error) {
        return dateString;
    }
}

// Extrair YouTube ID da URL automaticamente
function extractYoutubeId() {
    const url = document.getElementById("inputUrl").value.trim();
    if (!url) return;

    const videoId = extractYouTubeIdFromUrl(url);
    if (videoId) {
        document.getElementById("inputYoutubeId").value = videoId;
        showNotification('info', 'YouTube ID extraído automaticamente da URL');
    }
}

function extractYouTubeIdFromUrl(url) {
    const regExp = /^.*((youtu.be\/)|(v\/)|(\/u\/\w\/)|(embed\/)|(watch\?))\??v?=?([^#&?]*).*/;
    const match = url.match(regExp);
    return (match && match[7].length === 11) ? match[7] : null;
}

// Inicialização quando a página carrega
document.addEventListener('DOMContentLoaded', function() {
    // Configurar eventos
    const addBtn = document.getElementById("Add");
    const updateBtn = document.getElementById("Update");
    const cancelBtn = document.getElementById("Cancel");
    const urlInput = document.getElementById("inputUrl");

    if (addBtn) {
        addBtn.addEventListener('click', addData);
    }

    if (updateBtn) {
        updateBtn.addEventListener('click', updateData);
        updateBtn.style.display = 'none'; // Esconder inicialmente
    }

    if (cancelBtn) {
        cancelBtn.addEventListener('click', cancelEdit);
    }

    if (urlInput) {
        urlInput.addEventListener('blur', extractYoutubeId);
    }

    // Configurar submit do formulário
    const form = document.querySelector('form');
    if (form) {
        form.addEventListener('submit', function(e) {
            e.preventDefault();
            if (currentEditId) {
                updateData(e);
            } else {
                addData(e);
            }
        });
    }

    // Carregar dados iniciais
    showData();
    
    console.log('Sistema de Tutoriais inicializado');
});