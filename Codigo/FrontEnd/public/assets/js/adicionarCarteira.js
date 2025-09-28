const formConta = document.getElementById("formNovaConta");

if (formConta) {
  formConta.addEventListener("submit", async (e) => {
    e.preventDefault();

    const editId = formConta.dataset.editId;

    const novaConta = {
      nomeConta: document.getElementById("nomeContaNovaConta").value,
      saldo: parseFloat(document.getElementById("saldoInicialNovaConta").value),
      descricaoConta: document.getElementById("descricaoContaNovaConta").value,
      meta: parseFloat(document.getElementById("metaNovaConta").value) || 0,
      tipo: document.getElementById("tipoNovaConta").value,
      detalhes: document.getElementById("detalhesNovaConta").value,
      imagemBanco: document.querySelector("input[name='imagemBanco']:checked").value,
      id_cor: document.querySelector("input[name='id_cor']:checked").value,
      incluirSaldo: document.getElementById("incluirSaldoNovaConta").checked
    };

    try {
      const url = editId ? `${API_CARTEIRAS}/${editId}` : API_CARTEIRAS;
      const method = editId ? "PUT" : "POST";

      const response = await fetch(url, {
        method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(novaConta),
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(`Erro ao salvar conta: ${errorText}`);
      }

      alert(editId ? "Conta atualizada com sucesso!" : "Conta criada com sucesso!");

      // Limpa o form e remove o editId
      formConta.reset();
      delete formConta.dataset.editId;

      const modal = bootstrap.Modal.getInstance(document.getElementById('novaContaModal'));
      modal.hide();

      carregarContas();
      carregarResumo();
    } catch (error) {
      console.error(error);
      alert("Erro ao salvar conta");
    }
  });
}