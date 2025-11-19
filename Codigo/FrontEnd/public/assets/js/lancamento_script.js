let azureDocumentIntelligence = null;

document.addEventListener("DOMContentLoaded", () => {
  carregarLancamentos();
  configurarRecursoInteligente();
  inicializarAzureDocumentIntelligence();
});

function carregarLancamentos() {
  const tbody = document.getElementById("lancamentosTableBody");
  const totalReceitasEl = document.getElementById("totalReceitas");
  const totalDespesasEl = document.getElementById("totalDespesas");
  const saldoAtualEl = document.getElementById("saldoAtual");
  const balancoMensalEl = document.getElementById("balancoMensal");

  Promise.all([
    fetch("http://localhost:3003/lancamentos?tipo=receita").then(res => res.json()),
    fetch("http://localhost:3003/lancamentos?tipo=despesa").then(res => res.json())
  ]).then(([receitas, despesas]) => {
    tbody.innerHTML = "";

    let totalReceitas = 0;
    let totalDespesas = 0;

    [...receitas, ...despesas].forEach(item => {
      const valor = parseFloat(item.valor) || 0;

      if (item.tipo === "receita") totalReceitas += valor;
      else totalDespesas += valor;

      const situacaoIcon = item.tipo === "receita" 
        ? '<i class="bi bi-check-circle-fill text-success"></i>'
        : '<i class="bi bi-x-circle-fill text-danger"></i>';

      const row = `
        <tr>
          <td>${situacaoIcon}</td>
          <td>${item.descricao}</td>
          <td>${item.categoria}</td>
          <td>${item.id_carteira || "-"}</td>
          <td class="${item.tipo === 'receita' ? 'text-success' : 'text-danger'}">
            R$ ${valor.toFixed(2)}
          </td>
          <td>
            <button class="btn btn-sm btn-outline-danger" onclick="excluirLancamento(${item.id})">
              <i class="bi bi-trash"></i>
            </button>
          </td>
        </tr>
      `;
      tbody.insertAdjacentHTML("beforeend", row);
    });

    const saldo = totalReceitas - totalDespesas;

    totalReceitasEl.textContent = `R$ ${totalReceitas.toFixed(2)}`;
    totalDespesasEl.textContent = `R$ ${totalDespesas.toFixed(2)}`;
    saldoAtualEl.textContent = `R$ ${saldo.toFixed(2)}`;
    balancoMensalEl.textContent = `R$ ${(totalReceitas - totalDespesas).toFixed(2)}`;
  }).catch(err => {
    console.error("Erro ao carregar lançamentos:", err);
  });
}

function excluirLancamento(id) {
  if (!confirm("Deseja realmente excluir este lançamento?")) return;

  fetch(`http://localhost:3003/lancamentos/${id}`, {
    method: "DELETE"
  })
    .then(response => {
      if (!response.ok) throw new Error("Erro ao excluir lançamento");
      alert("Lançamento excluído com sucesso!");
      carregarLancamentos(); // recarrega tabela
    })
    .catch(err => {
      console.error("Erro ao excluir lançamento:", err);
      alert("Erro ao excluir lançamento.");
    });
}

//Sistema inteligente 

function configurarRecursoInteligente() {
    const pdfFileInput = document.getElementById('pdfFile');
    const btnProcessarPDF = document.getElementById('btnProcessarPDF');
    const btnSalvarLancamento = document.getElementById('btnSalvarLancamento');
    const pdfPreview = document.getElementById('pdfPreview');
    const dadosExtraidos = document.getElementById('dadosExtraidos');
    const statusProcessamento = document.getElementById('statusProcessamento');
    const mensagemErro = document.getElementById('mensagemErro');

    // Habilitar botão quando um arquivo for selecionado
    pdfFileInput.addEventListener('change', function() {
        const file = this.files[0];
        if (file) {
            btnProcessarPDF.disabled = false;
            
            // Mostrar preview do PDF
            const fileURL = URL.createObjectURL(file);
            document.getElementById('pdfViewer').src = fileURL;
            pdfPreview.classList.remove('d-none');
            
            // Resetar estado
            dadosExtraidos.classList.add('d-none');
            statusProcessamento.classList.add('d-none');
            mensagemErro.classList.add('d-none');
            btnSalvarLancamento.classList.add('d-none');
        } else {
            btnProcessarPDF.disabled = true;
            pdfPreview.classList.add('d-none');
        }
    });

    // Processar PDF quando clicar no botão
    btnProcessarPDF.addEventListener('click', processarPDF);

    // Salvar lançamento
    btnSalvarLancamento.addEventListener('click', salvarLancamentoInteligente);

    // Configurar validação em tempo real da carteira
    configurarValidacaoCarteiraTempoReal();

    // Carregar sugestões quando o modal for aberto
    document.getElementById('modalRecursoInteligente').addEventListener('show.bs.modal', function() {
        carregarCarteiras();
    });
}

function processarPDF() {
  const fileInput = document.getElementById('pdfFile');
  const file = fileInput.files[0];
  const statusProcessamento = document.getElementById('statusProcessamento');
  const mensagemErro = document.getElementById('mensagemErro');
  const dadosExtraidos = document.getElementById('dadosExtraidos');
  const btnSalvarLancamento = document.getElementById('btnSalvarLancamento');

  if (!file) {
    mostrarErro('Por favor, selecione um arquivo PDF.');
    return;
  }

  // Mostrar status de processamento
  statusProcessamento.classList.remove('d-none');
  mensagemErro.classList.add('d-none');
  dadosExtraidos.classList.add('d-none');
  btnSalvarLancamento.classList.add('d-none');

  // Criar FormData para enviar o arquivo
  const formData = new FormData();
  formData.append('pdf', file);

  // Fazer requisição para o backend processar o PDF
  fetch('http://localhost:3003/document-intelligence/processar', {
    method: 'POST',
    body: formData
  })
  .then(response => {
    if (!response.ok) {
      throw new Error('Erro ao processar o documento');
    }
    return response.json();
  })
  .then(data => {
    // Esconder status e mostrar dados extraídos
    statusProcessamento.classList.add('d-none');
    
    if (data.success) {
      preencherFormularioComDadosExtraidos(data.dados);
      dadosExtraidos.classList.remove('d-none');
      btnSalvarLancamento.classList.remove('d-none');
    } else {
      mostrarErro(data.error || 'Erro ao extrair dados do PDF.');
    }
  })
  .catch(error => {
    statusProcessamento.classList.add('d-none');
    mostrarErro('Erro ao processar PDF: ' + error.message);
  });
}

function preencherFormularioComDadosExtraidos(dados) {
    // Preencher os campos do formulário com os dados extraídos
    if (dados.valor) {
        document.getElementById('valorLancamento').value = dados.valor;
    }
    
    if (dados.descricao) {
        document.getElementById('descricaoLancamento').value = dados.descricao;
    } else if (dados.estabelecimento) {
        document.getElementById('descricaoLancamento').value = `Compra em ${dados.estabelecimento}`;
    }
    
    if (dados.categoria) {
        document.getElementById('categoriaLancamento').value = dados.categoria;
    }
    
    if (dados.data) {
        document.getElementById('dataLancamento').value = dados.data;
    } else {
        document.getElementById('dataLancamento').value = new Date().toISOString().split('T')[0];
    }

    // Tentar inferir o tipo
    if (dados.descricao || dados.estabelecimento) {
        const descricaoLower = (dados.descricao || dados.estabelecimento || '').toLowerCase();
        const tipoSelect = document.getElementById('tipoLancamento');
        
        if (descricaoLower.includes('receb') || descricaoLower.includes('salário') || descricaoLower.includes('depósito')) {
            tipoSelect.value = 'receita';
        } else if (descricaoLower.includes('compra') || descricaoLower.includes('fatura') || descricaoLower.includes('pagamento')) {
            tipoSelect.value = 'despesa';
        }
    }

    // Sugerir carteira automaticamente
    sugerirCarteira(dados);

    // Carregar sugestões de carteiras
    carregarCarteiras();
}
// Versão melhorada com loading
async function carregarCarteiras() {
    const datalist = document.getElementById('carteirasSugestoes');
    const feedback = document.getElementById('carteiraFeedback');
    
    try {
        feedback.textContent = 'Carregando carteiras...';
        feedback.className = 'form-text text-info';
        
        const response = await fetch('http://localhost:3003/carteiras?usuarioId=1');
        
        if (!response.ok) {
            throw new Error('Erro ao carregar carteiras');
        }
        
        const carteiras = await response.json();
        
        // Limpa as sugestões anteriores
        datalist.innerHTML = '';
        
        // Adiciona as carteiras como sugestões
        carteiras.forEach(carteira => {
            const option = document.createElement('option');
            option.value = carteira.nome_conta;
            option.setAttribute('data-id', carteira.id);
            datalist.appendChild(option);
        });
        
        feedback.textContent = `${carteiras.length} carteira(s) disponível(eis)`;
        feedback.className = 'form-text text-success';
        
        console.log('Sugestões de carteiras carregadas:', carteiras);
        
    } catch (error) {
        console.error('Erro ao carregar sugestões de carteiras:', error);
        feedback.textContent = 'Erro ao carregar carteiras';
        feedback.className = 'form-text text-danger';
    }
}

async function validarCarteira(nomeCarteira) {
    try {
        const response = await fetch('http://localhost:3003/carteiras?usuarioId=1');
        
        if (!response.ok) {
            throw new Error('Erro ao buscar carteiras');
        }
        
        const carteiras = await response.json();
        
        // Busca a carteira pelo nome (case insensitive)
        const carteiraExistente = carteiras.find(c => 
            c.nome_conta.toLowerCase() === nomeCarteira.toLowerCase()
        );
        
        if (carteiraExistente) {
            return {
                existe: true,
                id: carteiraExistente.id,
                carteira: carteiraExistente
            };
        } else {
            return {
                existe: false,
                id: null,
                carteira: null
            };
        }
        
    } catch (error) {
        console.error('Erro ao validar carteira:', error);
        throw error;
    }
}

function sugerirCarteira(dados) {
    const inputCarteira = document.getElementById('carteiraLancamento');
    const feedback = document.getElementById('carteiraFeedback');
    
    // Tenta inferir a carteira baseada no estabelecimento ou categoria
    if (dados.estabelecimento) {
        const estabelecimento = dados.estabelecimento.toLowerCase();
        
        // Sugere baseado no estabelecimento
        if (estabelecimento.includes('banco') || estabelecimento.includes('banc')) {
            inputCarteira.value = 'Banco';
        } else if (estabelecimento.includes('cartão') || estabelecimento.includes('cred')) {
            inputCarteira.value = 'Cartão de Crédito';
        } else {
            inputCarteira.value = dados.estabelecimento;
        }
    } else if (dados.categoria && dados.categoria !== 'outros') {
        inputCarteira.value = dados.categoria.charAt(0).toUpperCase() + dados.categoria.slice(1);
    } else {
        inputCarteira.value = 'Carteira Principal';
    }
    
    // Valida a sugestão automaticamente
    setTimeout(async () => {
        const carteiraNome = inputCarteira.value.trim();
        if (carteiraNome) {
            try {
                const validacao = await validarCarteira(carteiraNome);
                if (validacao.existe) {
                    feedback.textContent = `✅ Carteira "${validacao.carteira.nome_conta}" encontrada`;
                    feedback.className = 'form-text text-success';
                } else {
                    feedback.textContent = `ℹ️ Sugestão: "${carteiraNome}" - digite uma carteira existente`;
                    feedback.className = 'form-text text-info';
                }
            } catch (error) {
                // Ignora erros na validação automática
            }
        }
    }, 1000);
}

// Função para validar carteira em tempo real
function configurarValidacaoCarteiraTempoReal() {
    const inputCarteira = document.getElementById('carteiraLancamento');
    const feedback = document.getElementById('carteiraFeedback');
    
    let timeoutId;
    
    inputCarteira.addEventListener('input', function() {
        clearTimeout(timeoutId);
        const carteiraNome = this.value.trim();
        
        if (carteiraNome.length === 0) {
            feedback.textContent = 'Digite o nome da carteira';
            feedback.className = 'form-text text-muted';
            return;
        }
        
        if (carteiraNome.length < 2) {
            feedback.textContent = 'Digite pelo menos 2 caracteres';
            feedback.className = 'form-text text-warning';
            return;
        }
        
        // Debounce: espera 500ms após a última digitação
        timeoutId = setTimeout(async () => {
            try {
                feedback.textContent = 'Verificando carteira...';
                feedback.className = 'form-text text-info';
                
                const validacao = await validarCarteira(carteiraNome);
                
                if (validacao.existe) {
                    feedback.textContent = `✅ Carteira "${validacao.carteira.nome_conta}" encontrada`;
                    feedback.className = 'form-text text-success';
                } else {
                    feedback.textContent = `❌ Carteira "${carteiraNome}" não encontrada. Use uma carteira existente.`;
                    feedback.className = 'form-text text-danger';
                }
                
            } catch (error) {
                feedback.textContent = 'Erro ao verificar carteira';
                feedback.className = 'form-text text-danger';
            }
        }, 500);
    });
}


// Modifique APENAS a função salvarLancamentoInteligente no lancamento_script.js
async function salvarLancamentoInteligente() {
    const form = document.getElementById('formLancamentoInteligente');
    const btnSalvarLancamento = document.getElementById('btnSalvarLancamento');
    const inputCarteira = document.getElementById('carteiraLancamento');
    const feedback = document.getElementById('carteiraFeedback');
    
    const carteiraNome = inputCarteira.value.trim();
    
    // Validações básicas
    if (!carteiraNome) {
        mostrarErro('Por favor, digite o nome da carteira.');
        inputCarteira.focus();
        return;
    }
    
    if (!form.checkValidity()) {
        form.reportValidity();
        return;
    }

    btnSalvarLancamento.disabled = true;
    btnSalvarLancamento.innerHTML = '<i class="bi bi-hourglass-split me-1"></i>Validando carteira...';

    try {
        // Valida se a carteira existe
        const validacao = await validarCarteira(carteiraNome);
        
        if (!validacao.existe) {
            throw new Error(`Carteira "${carteiraNome}" não encontrada. Use uma carteira existente.`);
        }

        // Prepara o lançamento
        const lancamento = {
            descricao: document.getElementById('descricaoLancamento').value,
            valor: parseFloat(document.getElementById('valorLancamento').value),
            categoria: document.getElementById('categoriaLancamento').value,
            id_carteira: validacao.id, // Usa o ID da carteira validada
            tipo: document.getElementById('tipoLancamento').value,
            data: document.getElementById('dataLancamento').value,
            status: true,
            recorrente: false
        };

        console.log('Salvando lançamento:', lancamento);

        btnSalvarLancamento.innerHTML = '<i class="bi bi-hourglass-split me-1"></i>Salvando lançamento...';

        // Salva o lançamento
        const response = await fetch('http://localhost:3003/lancamentos', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(lancamento)
        });

        if (!response.ok) {
            const errorData = await response.json();
            throw new Error(errorData.error || 'Erro ao salvar lançamento');
        }

        const data = await response.json();
        
        // Feedback de sucesso
        feedback.textContent = `✅ Lançamento salvo na carteira "${validacao.carteira.nome_conta}"`;
        feedback.className = 'form-text text-success';
        
        setTimeout(() => {
            // Fechar modal
            const modal = bootstrap.Modal.getInstance(document.getElementById('modalRecursoInteligente'));
            modal.hide();
            
            // Recarregar a tabela de lançamentos
            carregarLancamentos();
            
            // Resetar tudo
            form.reset();
            document.getElementById('pdfFile').value = '';
            document.getElementById('pdfPreview').classList.add('d-none');
            document.getElementById('dadosExtraidos').classrelist.add('d-none');
            btnSalvarLancamento.classList.add('d-none');
            feedback.textContent = '';
        }, 1500);
        
    } catch (error) {
        console.error('Erro detalhado:', error);
        mostrarErro(error.message);
        feedback.textContent = `❌ ${error.message}`;
        feedback.className = 'form-text text-danger';
    } finally {
        btnSalvarLancamento.disabled = false;
        btnSalvarLancamento.innerHTML = '<i class="bi bi-check-circle me-1"></i>Salvar Lançamento';
    }
}

function mostrarErro(mensagem) {
  const mensagemErro = document.getElementById('mensagemErro');
  mensagemErro.textContent = mensagem;
  mensagemErro.classList.remove('d-none');
}

function inicializarAzureDocumentIntelligence() {
  // Configure suas credenciais do Azure aqui
  const endpoint = `https://midas-ia03.cognitiveservices.azure.com/`;
  const apiKey = `8E8vzLrfD2qSs3UHAkxsqSEO7Q7DT965xu9liabnWwsVX6WfbrFHJQQJ99BKACZoyfiXJ3w3AAALACOGLV0v`;
  
  azureDocumentIntelligence = new AzureDocumentIntelligence(endpoint, apiKey);
  console.log('Azure Document Intelligence inicializado');
}

// Modifique a função processarPDF para usar o Azure Document Intelligence
async function processarPDF() {
  const fileInput = document.getElementById('pdfFile');
  const file = fileInput.files[0];
  const statusProcessamento = document.getElementById('statusProcessamento');
  const mensagemErro = document.getElementById('mensagemErro');
  const dadosExtraidos = document.getElementById('dadosExtraidos');
  const btnSalvarLancamento = document.getElementById('btnSalvarLancamento');

  if (!file) {
    mostrarErro('Por favor, selecione um arquivo PDF.');
    return;
  }

  if (!azureDocumentIntelligence) {
    mostrarErro('Serviço de processamento de documentos não inicializado.');
    return;
  }

  // Mostrar status de processamento
  statusProcessamento.classList.remove('d-none');
  mensagemErro.classList.add('d-none');
  dadosExtraidos.classList.add('d-none');
  btnSalvarLancamento.classList.add('d-none');

  try {
    const resultado = await azureDocumentIntelligence.processDocument(file);
    
    // Esconder status
    statusProcessamento.classList.add('d-none');
    
    if (resultado.success) {
      preencherFormularioComDadosExtraidos(resultado.dados);
      dadosExtraidos.classList.remove('d-none');
      btnSalvarLancamento.classList.remove('d-none');
    } else {
      mostrarErro(resultado.error || 'Erro ao extrair dados do PDF.');
    }
  } catch (error) {
    statusProcessamento.classList.add('d-none');
    mostrarErro('Erro ao processar PDF: ' + error.message);
  }
}