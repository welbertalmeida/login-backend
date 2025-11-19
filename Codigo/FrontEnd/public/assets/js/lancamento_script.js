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
  }
  
  if (dados.categoria) {
    document.getElementById('categoriaLancamento').value = dados.categoria;
  }
  
  if (dados.data) {
    document.getElementById('dataLancamento').value = dados.data;
  } else {
    // Data atual como padrão
    document.getElementById('dataLancamento').value = new Date().toISOString().split('T')[0];
  }

  // Tentar inferir o tipo baseado na descrição
  if (dados.descricao) {
    const descricaoLower = dados.descricao.toLowerCase();
    const tipoSelect = document.getElementById('tipoLancamento');
    
    if (descricaoLower.includes('receb') || descricaoLower.includes('salário') || descricaoLower.includes('pagamento')) {
      tipoSelect.value = 'receita';
    } else if (descricaoLower.includes('compra') || descricaoLower.includes('fatura') || descricaoLower.includes('pagamento')) {
      tipoSelect.value = 'despesa';
    }
  }

  // Carregar carteiras disponíveis
  carregarCarteiras();
}

function carregarCarteiras() {
  // Implementar carregamento das carteiras do usuário
  // Por enquanto, vamos deixar vazio - você pode implementar isso depois
  const selectCarteira = document.getElementById('carteiraLancamento');
  selectCarteira.innerHTML = '<option value="">Selecione uma carteira...</option>';
  
  // Exemplo de carteira padrão
  const option = document.createElement('option');
  option.value = '1';
  option.textContent = 'Carteira Principal';
  selectCarteira.appendChild(option);
}

function salvarLancamentoInteligente() {
  const form = document.getElementById('formLancamentoInteligente');
  const btnSalvarLancamento = document.getElementById('btnSalvarLancamento');
  
  if (!form.checkValidity()) {
    form.reportValidity();
    return;
  }

  const lancamento = {
    descricao: document.getElementById('descricaoLancamento').value,
    valor: parseFloat(document.getElementById('valorLancamento').value),
    categoria: document.getElementById('categoriaLancamento').value,
    id_carteira: document.getElementById('carteiraLancamento').value,
    tipo: document.getElementById('tipoLancamento').value,
    data: document.getElementById('dataLancamento').value,
    status: true,
    recorrente: false
  };

  btnSalvarLancamento.disabled = true;
  btnSalvarLancamento.innerHTML = '<i class="bi bi-hourglass-split me-1"></i>Salvando...';

  fetch('http://localhost:3003/lancamentos', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify(lancamento)
  })
  .then(response => {
    if (!response.ok) {
      throw new Error('Erro ao salvar lançamento');
    }
    return response.json();
  })
  .then(data => {
    alert('Lançamento salvo com sucesso!');
    
    // Fechar modal e recarregar a tabela
    const modal = bootstrap.Modal.getInstance(document.getElementById('modalRecursoInteligente'));
    modal.hide();
    
    carregarLancamentos();
    
    // Resetar formulário
    form.reset();
    document.getElementById('pdfFile').value = '';
    document.getElementById('pdfPreview').classList.add('d-none');
    document.getElementById('dadosExtraidos').classList.add('d-none');
    btnSalvarLancamento.classList.add('d-none');
  })
  .catch(error => {
    mostrarErro('Erro ao salvar lançamento: ' + error.message);
  })
  .finally(() => {
    btnSalvarLancamento.disabled = false;
    btnSalvarLancamento.innerHTML = '<i class="bi bi-check-circle me-1"></i>Salvar Lançamento';
  });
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