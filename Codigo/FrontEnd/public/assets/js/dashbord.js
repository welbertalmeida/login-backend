// Configuração da API - Backend Java
const API_BASE_URL = 'http://localhost:3003';
const OBJETIVOS_API_URL = `${API_BASE_URL}/objetivos`;

// Serviço de API
const dashboardService = {
    // Buscar todos os objetivos
    getObjetivos: () => {
        return fetch(OBJETIVOS_API_URL)
            .then(response => {
                if (!response.ok) throw new Error('Erro ao buscar objetivos');
                return response.json();
            });
    },

    // Buscar lançamentos (placeholder - para quando implementarmos este módulo)
    getLancamentos: () => {
        // Por enquanto retorna array vazio - será implementado posteriormente
        return Promise.resolve([]);
    }
};

// Função principal para atualizar o dashboard
async function atualizarDashboard() {
    try {
        showLoading(true);
        
        const [objetivos, lancamentos] = await Promise.all([
            dashboardService.getObjetivos(),
            dashboardService.getLancamentos()
        ]);

        // Atualizar métricas principais
        atualizarMetricasPrincipais(objetivos);

        // Criar gráficos
        criarGraficoProgressoObjetivos(objetivos);
        criarGraficoComparacaoObjetivos(objetivos);
        criarGraficoDistribuicaoObjetivos(objetivos);

        // Se tivermos lançamentos no futuro, podemos adicionar:
        // atualizarMetricasFinanceiras(lancamentos);
        // criarGraficoCategorias(lancamentos);

    } catch (error) {
        console.error('Erro ao atualizar dashboard:', error);
        showNotification('error', 'Erro ao carregar dados do dashboard');
    } finally {
        showLoading(false);
    }
}

// Atualizar métricas principais do dashboard
function atualizarMetricasPrincipais(objetivos) {
    const metricas = calcularMetricasObjetivos(objetivos);
    
    // Atualizar cards de métricas
    document.getElementById("total-objetivos").textContent = metricas.totalObjetivos;
    document.getElementById("objetivos-ativos").textContent = metricas.objetivosAtivos;
    document.getElementById("valor-total-objetivos").textContent = `R$ ${metricas.valorTotal.toLocaleString('pt-BR', { minimumFractionDigits: 2 })}`;
    document.getElementById("valor-arrecadado").textContent = `R$ ${metricas.valorArrecadado.toLocaleString('pt-BR', { minimumFractionDigits: 2 })}`;
    document.getElementById("progresso-medio").textContent = `${metricas.progressoMedio}%`;
}

// Calcular métricas dos objetivos
function calcularMetricasObjetivos(objetivos) {
    if (!objetivos || objetivos.length === 0) {
        return {
            totalObjetivos: 0,
            objetivosAtivos: 0,
            valorTotal: 0,
            valorArrecadado: 0,
            progressoMedio: 0
        };
    }

    const valorTotal = objetivos.reduce((sum, obj) => sum + (obj.valor || 0), 0);
    const valorArrecadado = objetivos.reduce((sum, obj) => sum + (obj.valorInicial || 0), 0);
    const progressoMedio = valorTotal > 0 ? (valorArrecadado / valorTotal) * 100 : 0;

    return {
        totalObjetivos: objetivos.length,
        objetivosAtivos: objetivos.length, // Por enquanto todos são considerados ativos
        valorTotal: valorTotal,
        valorArrecadado: valorArrecadado,
        progressoMedio: progressoMedio.toFixed(1)
    };
}

// Criar gráfico de progresso dos objetivos
function criarGraficoProgressoObjetivos(objetivos) {
    const ctx = document.getElementById("graficoProgressoObjetivos");
    if (!ctx) return;

    // Destruir gráfico anterior se existir
    if (window.progressoChart) {
        window.progressoChart.destroy();
    }

    const dados = prepararDadosProgressoObjetivos(objetivos);

    window.progressoChart = new Chart(ctx, {
        type: "bar",
        data: {
            labels: dados.labels,
            datasets: [{
                label: "Progresso (%)",
                data: dados.progressos,
                backgroundColor: dados.cores,
                borderColor: dados.cores.map(cor => cor.replace('0.8', '1')),
                borderWidth: 1
            }]
        },
        options: {
            responsive: true,
            plugins: {
                title: {
                    display: true,
                    text: "Progresso dos Objetivos"
                },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const objetivo = objetivos[context.dataIndex];
                            return [
                                `Progresso: ${context.raw}%`,
                                `Valor: R$ ${objetivo.valorInicial.toFixed(2)} / R$ ${objetivo.valor.toFixed(2)}`
                            ];
                        }
                    }
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    max: 100,
                    title: {
                        display: true,
                        text: 'Progresso (%)'
                    }
                },
                x: {
                    title: {
                        display: true,
                        text: 'Objetivos'
                    }
                }
            }
        }
    });
}

// Preparar dados para o gráfico de progresso
function prepararDadosProgressoObjetivos(objetivos) {
    const cores = [
        'rgba(76, 175, 80, 0.8)',   // Verde
        'rgba(33, 150, 243, 0.8)',  // Azul
        'rgba(156, 39, 176, 0.8)',  // Roxo
        'rgba(255, 152, 0, 0.8)',   // Laranja
        'rgba(244, 67, 54, 0.8)',   // Vermelho
        'rgba(0, 188, 212, 0.8)',   // Ciano
        'rgba(255, 193, 7, 0.8)',   // Amarelo
        'rgba(139, 195, 74, 0.8)'   // Verde claro
    ];

    return {
        labels: objetivos.map(obj => obj.nome),
        progressos: objetivos.map(obj => {
            if (obj.valor > 0) {
                return ((obj.valorInicial / obj.valor) * 100).toFixed(1);
            }
            return 0;
        }),
        cores: objetivos.map((_, index) => cores[index % cores.length])
    };
}

// Criar gráfico de comparação entre objetivos
function criarGraficoComparacaoObjetivos(objetivos) {
    const ctx = document.getElementById("graficoComparacaoObjetivos");
    if (!ctx) return;

    // Destruir gráfico anterior se existir
    if (window.comparacaoChart) {
        window.comparacaoChart.destroy();
    }

    const dados = prepararDadosComparacaoObjetivos(objetivos);

    window.comparacaoChart = new Chart(ctx, {
        type: "doughnut",
        data: {
            labels: dados.labels,
            datasets: [{
                data: dados.valores,
                backgroundColor: dados.cores,
                borderWidth: 2,
                borderColor: '#ffffff'
            }]
        },
        options: {
            responsive: true,
            plugins: {
                title: {
                    display: true,
                    text: "Distribuição por Objetivo"
                },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const valor = context.raw;
                            const total = dados.valores.reduce((a, b) => a + b, 0);
                            const percentual = ((valor / total) * 100).toFixed(1);
                            return `${context.label}: R$ ${valor.toFixed(2)} (${percentual}%)`;
                        }
                    }
                }
            },
            cutout: '50%'
        }
    });
}

// Preparar dados para gráfico de comparação
function prepararDadosComparacaoObjetivos(objetivos) {
    const cores = [
        '#4CAF50', '#2196F3', '#9C27B0', '#FF9800',
        '#F44336', '#00BCD4', '#FFC107', '#8BC34A'
    ];

    return {
        labels: objetivos.map(obj => obj.nome),
        valores: objetivos.map(obj => obj.valor),
        cores: objetivos.map((_, index) => cores[index % cores.length])
    };
}

// Criar gráfico de distribuição (tipo pizza)
function criarGraficoDistribuicaoObjetivos(objetivos) {
    const ctx = document.getElementById("graficoDistribuicao");
    if (!ctx) return;

    // Destruir gráfico anterior se existir
    if (window.distribuicaoChart) {
        window.distribuicaoChart.destroy();
    }

    const dados = prepararDadosDistribuicao(objetivos);

    window.distribuicaoChart = new Chart(ctx, {
        type: "pie",
        data: {
            labels: ['Concluído', 'Restante'],
            datasets: [{
                data: dados,
                backgroundColor: ['#4CAF50', '#E0E0E0'],
                hoverBackgroundColor: ['#45a049', '#D5D5D5']
            }]
        },
        options: {
            responsive: true,
            plugins: {
                title: {
                    display: true,
                    text: "Progresso Geral"
                },
                tooltip: {
                    callbacks: {
                        label: function(context) {
                            const total = dados.reduce((a, b) => a + b, 0);
                            const percentual = ((context.raw / total) * 100).toFixed(1);
                            return `${context.label}: ${percentual}%`;
                        }
                    }
                }
            }
        }
    });
}

// Preparar dados para gráfico de distribuição
function prepararDadosDistribuicao(objetivos) {
    const valorTotal = objetivos.reduce((sum, obj) => sum + obj.valor, 0);
    const valorArrecadado = objetivos.reduce((sum, obj) => sum + obj.valorInicial, 0);
    const valorRestante = Math.max(0, valorTotal - valorArrecadado);

    return [valorArrecadado, valorRestante];
}

// Função para exibir notificações
function showNotification(type, message) {
    // Implementação similar à que já temos em outros arquivos
    const notification = document.getElementById('notification');
    if (!notification) return;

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
        case 'info':
            icon.className = 'bi bi-info-circle';
            break;
        default:
            icon.className = '';
    }

    setTimeout(() => {
        notification.className = `notification ${type} hidden`;
    }, 5000);
}

// Função para mostrar/ocultar loading
function showLoading(show) {
    const loading = document.getElementById('loadingDashboard');
    const content = document.getElementById('dashboardContent');
    
    if (loading && content) {
        if (show) {
            loading.style.display = 'flex';
            content.style.display = 'none';
        } else {
            loading.style.display = 'none';
            content.style.display = 'block';
        }
    }
}

// Função para atualizar dados em tempo real (opcional)
function iniciarAtualizacaoAutomatica() {
    // Atualizar a cada 30 segundos
    setInterval(atualizarDashboard, 30000);
}

// Inicialização quando a página carrega
document.addEventListener('DOMContentLoaded', function() {
    // Configurar eventos de atualização
    const btnAtualizar = document.getElementById('btn-atualizar');
    if (btnAtualizar) {
        btnAtualizar.addEventListener('click', atualizarDashboard);
    }

    // Carregar dados iniciais
    atualizarDashboard();

    // Iniciar atualização automática (opcional)
    // iniciarAtualizacaoAutomatica();
});

// Exportar funções para uso global (se necessário)
window.atualizarDashboard = atualizarDashboard;