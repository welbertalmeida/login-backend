const API_CARTEIRAS = "http://localhost:3001/carteiras";
const API_LANCAMENTOS = "http://localhost:3001/lancamentos";

const cardsContainer = document.getElementById("cardsContainer");
const saldoAtualEl = document.getElementById("saldoAtual");
const totalReceitasEl = document.getElementById("totalReceitas");
const totalDespesasEl = document.getElementById("totalDespesas");

document.addEventListener("DOMContentLoaded", () => {
  carregarContas();
  carregarResumo();
});

// Função para carregar as contas
async function carregarContas() {
  try {
    const response = await fetch(API_CARTEIRAS);
    if (!response.ok) throw new Error("Erro ao buscar contas");

    const contas = await response.json();
    cardsContainer.innerHTML = "";

    contas.sort((a, b) => a.nomeConta.localeCompare(b.nomeConta));

    contas.forEach(conta => {
      const card = document.createElement("div");
      card.classList.add("card-conta");

      const imagemBanco = conta.imagemBanco || "../../assets/images/bancos/default.png";
      const saldo = conta.saldoPrevisto || conta.saldo || 0;

      card.innerHTML = `
        <div class="card-header">
          <div class="card-header-left" onclick="mostrarDetalhesCarteira('${conta.id}')">
            <div class="icon">
              <img src="${imagemBanco}" alt="Banco" class="bank-logo">
            </div>
            <h5 class="m-0">${conta.nomeConta}</h5>
          </div>
          <div class="card-header-right dropdown">
            <button class="btn btn-link p-0" data-bs-toggle="dropdown" aria-expanded="false">
              <i class="bi bi-three-dots-vertical"></i>
            </button>
            <ul class="dropdown-menu dropdown-menu-end">
              <li><a class="dropdown-item" href="#" onclick="editarConta('${conta.id}')">Editar</a></li>
              <li><a class="dropdown-item text-danger" href="#" onclick="excluirConta('${conta.id}')">Excluir</a></li>
            </ul>
          </div>
        </div>

        <div class="card-body" onclick="mostrarDetalhesCarteira('${conta.id}')">
          <div class="saldo-row">
            <span class="saldo-label">Saldo atual</span>
            <span class="saldo-value">${formatarMoeda(saldo)}</span>
          </div>
        </div>
      `;

      cardsContainer.appendChild(card);
    });
  } catch (error) {
    console.error("Erro ao carregar contas:", error);
  }
}

// Função para exibir detalhes da carteira
async function mostrarDetalhesCarteira(id) {
  try {
    const response = await fetch(`${API_CARTEIRAS}/${id}`);
    if (!response.ok) throw new Error("Erro ao buscar detalhes da conta");

    const conta = await response.json();

    const detalhesHTML = `
      <p><strong>Nome da Conta:</strong> ${conta.nomeConta}</p>
      <p><strong>Descrição:</strong> ${conta.descricaoConta || '---'}</p>
      <p><strong>Meta:</strong> ${conta.meta ? formatarMoeda(conta.meta) : 'Não definida'}</p>
      <p><strong>Tipo:</strong> ${conta.tipo || 'Não informado'}</p>
      <p><strong>Detalhes:</strong> ${conta.detalhes || '---'}</p>
      <p><strong>Saldo Atual:</strong> ${formatarMoeda(conta.saldo)}</p>
      <p><strong>Cor da Conta:</strong> <span style="display:inline-block;width:20px;height:20px;background:${conta.id_cor};border-radius:50%;"></span></p>
    `;

    document.getElementById("detalhesCarteiraConteudo").innerHTML = detalhesHTML;

    const modal = new bootstrap.Modal(document.getElementById('detalhesCarteiraModal'));
    modal.show();
  } catch (error) {
    console.error("Erro ao exibir detalhes da conta:", error);
    alert("Erro ao carregar os detalhes da conta.");
  }
}

// Função para excluir uma conta
async function excluirConta(id) {
  if (!confirm("Tem certeza que deseja excluir esta conta?")) return;

  try {
    const response = await fetch(`${API_CARTEIRAS}/${id}`, {
      method: "DELETE"
    });

    if (!response.ok) throw new Error("Erro ao excluir conta");

    alert("Conta excluída com sucesso!");
    carregarContas();
    carregarResumo();
  } catch (error) {
    console.error("Erro ao excluir conta:", error);
    alert("Erro ao excluir conta.");
  }
}

// Função para editar uma conta (preenche modal)
async function editarConta(id) {
  try {
    const response = await fetch(`${API_CARTEIRAS}/${id}`);
    if (!response.ok) throw new Error("Erro ao buscar conta para edição");

    const conta = await response.json();

    // Preenche os campos do modal de cadastro
    document.getElementById("nomeContaNovaConta").value = conta.nomeConta;
    document.getElementById("saldoInicialNovaConta").value = conta.saldo;
    document.getElementById("descricaoContaNovaConta").value = conta.descricaoConta || '';
    document.getElementById("metaNovaConta").value = conta.meta || '';
    document.getElementById("tipoNovaConta").value = conta.tipo || '';
    document.getElementById("detalhesNovaConta").value = conta.detalhes || '';

    // Seleciona banco
    if (conta.imagemBanco) {
      const bancoRadio = document.querySelector(`input[name='imagemBanco'][value="${conta.imagemBanco}"]`);
      if (bancoRadio) bancoRadio.checked = true;
    }

    // Seleciona cor
    if (conta.id_cor) {
      const corRadio = document.querySelector(`input[name='id_cor'][value="${conta.id_cor}"]`);
      if (corRadio) corRadio.checked = true;
    }

    // Define modo de edição
    document.getElementById('formNovaConta').dataset.editId = id;

    // Abre modal
    const modal = new bootstrap.Modal(document.getElementById('novaContaModal'));
    modal.show();
  } catch (error) {
    console.error("Erro ao carregar conta para edição:", error);
    alert("Erro ao carregar dados para edição.");
  }
}

// Função para carregar o resumo financeiro
async function carregarResumo() {
  try {
    const response = await fetch(API_LANCAMENTOS);
    if (!response.ok) throw new Error("Erro ao buscar lançamentos");

    const lancamentos = await response.json();

    let totalReceitas = 0;
    let totalDespesas = 0;

    lancamentos.forEach(item => {
      if (item.tipo === "receita") totalReceitas += item.valor;
      else if (item.tipo === "despesa") totalDespesas += item.valor;
    });

    const saldoAtual = totalReceitas - totalDespesas;

    saldoAtualEl.textContent = formatarMoeda(saldoAtual);
    totalReceitasEl.textContent = formatarMoeda(totalReceitas);
    totalDespesasEl.textContent = formatarMoeda(totalDespesas);
  } catch (error) {
    console.error("Erro ao carregar resumo:", error);
  }
}

// Função para formatar valores como moeda brasileira
function formatarMoeda(valor) {
  return valor.toLocaleString('pt-BR', {
    style: 'currency',
    currency: 'BRL'
  });
}
