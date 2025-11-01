

# 💰 Midas — Organização Financeira Inteligente  

## 🧭 Visão Geral  
O **Midas** é um sistema desenvolvido para ajudar usuários a alcançarem **maior controle e consciência sobre suas finanças pessoais**.  
O projeto tem como objetivo **facilitar o gerenciamento de gastos** e **promover a educação financeira de forma prática, acessível e inteligente**, integrando funcionalidades como carteiras múltiplas, objetivos personalizados, relatórios automáticos e lembretes de pagamentos【Midassprint3.pdf】.  

O diferencial do Midas está em sua **interface simples**, **alertas preditivos** e **integração com inteligência artificial** (Azure AI Custom Vision) para classificação automática de informações financeiras.  

---

## 👨‍💻 Equipe de Desenvolvimento  

**Alunos integrantes:**  
- Pedro Henrique Cardoso Maia  
- Rondinelly Martins Silva  
- Tiago Santos Nogueira  
- Welbert Junio Afonso de Almeida  

**Professores responsáveis:**  
- Daniel de Oliveira Capanema  
- Cristiano Neves Rodrigues  

---

## ⚙️ Tecnologias Utilizadas  
- 🟦 **Java 17+**  
- ⚡ **Spark Java** (framework para APIs RESTful)  
- 🗄️ **PostgreSQL** (banco de dados relacional)  
- 🌐 **HTML / CSS / JavaScript** (frontend)  
- 🤖 **Azure AI Custom Vision** (reconhecimento inteligente de imagens)  
- 🧩 **Maven** (gerenciamento de dependências)  
- 🧠 **GitHub** (controle de versão)  

---

## 🧩 Estrutura do Projeto  

```
Midas/
├── Backend/
│   ├── src/
│   │   └── main/
│   │       └── java/
│   │           ├── app/
│   │           │   └── Main.java
│   │           ├── controller/
│   │           │   ├── ObjetivoController.java
│   │           │   ├── CarteiraController.java
│   │           │   ├── LancamentoController.java
│   │           │   ├── CalendarioController.java
│   │           │   ├── StaticController.java
│   │           │   └── TutorialController.java
│   │           ├── dao/
│   │           │   ├── DAO.java
│   │           │   ├── CarteiraDAO.java
│   │           │   ├── LancamentoDAO.java
│   │           │   ├── ObjetivoDAO.java
│   │           │   ├── TutorialDAO.java
│   │           │   └── CalendarioDAO.java
│   │           └── model/
│   │               ├── Carteira.java
│   │               ├── Lancamento.java
│   │               ├── Objetivo.java
│   │               ├── Tutorial.java
│   │               ├── Calendario.java
│   │               └── Deposito.java
│   ├── DB/
│   │   └── db_midas.sql
│   └── pom.xml
│
└── FrontEnd/
    ├── db/
    │   └── db.json
    ├── public/
    ├── index.js
    ├── package.json
    └── package-lock.json
```
---

## 🚀 Instruções de Utilização  

### 🔧 Pré-requisitos  
Antes de executar o projeto, verifique se você possui:
- **Java 17 ou superior**
- **PostgreSQL** configurado e rodando
- **Maven** instalado no ambiente

### ▶️ Executando o projeto  

1. Clone o repositório:  
   
   git clone https://github.com/ICEI-PUC-Minas-CC-TI/plmg-cc-ti2-2025-2-g18-midas
   cd plmg-cc-ti2-2025-2-g18-midas


2. Compile e execute:

   mvn clean install
   mvn exec:java -Dexec.mainClass="app.Main"


3. O servidor será iniciado em:
   👉 **[http://localhost:3003](http://localhost:3003)**

---

## 🌐 Endpoints Principais

| Método | Endpoint         | Descrição                      |
| ------ | ---------------- | ------------------------------ |
| GET    | `/health`        | Verifica se a API está ativa   |
| GET    | `/objetivos`     | Lista todos os objetivos       |
| POST   | `/objetivos`     | Cria um novo objetivo          |
| PUT    | `/objetivos/:id` | Atualiza um objetivo existente |
| DELETE | `/objetivos/:id` | Remove um objetivo             |
| GET    | `/carteiras`     | Lista carteiras do usuário     |
| GET    | `/calendario`    | Retorna eventos financeiros    |

---

## 💡 Funcionalidades

   **Cadastro de Carteiras:** controle de finanças pessoais, familiares e profissionais
   
✅ **Criação de Metas e Objetivos:** defina valores e prazos de forma prática

✅ **Lembretes Automáticos:** notificações de contas e vencimentos

   **Relatórios Inteligentes:** visão clara de receitas e despesas    (ainda não integrado)

   **IA Integrada:** leitura de recibos e comprovantes via Azure AI (ainda não integrado)
   
✅ **Alertas Preditivos:** avisos de estouro de orçamento e caixa negativo

---

## 🧠 Próximos Passos

* 🤖 Azure AI Custom Vision (reconhecimento inteligente de imagens)  
* 🔐 Implementar autenticação de usuários
* 📱 Criar interface web responsiva
* 📊 Adicionar gráficos e dashboards financeiros
* ☁️ Hospedar o sistema (Azure Web App)

---

## 📄 Licença

Este projeto está licenciado sob a **Creative Commons BY 4.0 (CC-BY-4.0)**.
Você pode utilizá-lo e modificá-lo, desde que mantenha os créditos dos autores originais.

---

## 📚 Citação

Se utilizar este projeto em trabalhos acadêmicos ou pesquisas, cite como:

> **Maia, P. H. C.; Silva, R. M.; Nogueira, T. S.; Almeida, W. J. A.; Capanema, D. O.; Rodrigues, C. N.**
> *Midas – Organização Financeira Inteligente.*
> PUC Minas, 2025.
> Disponível em: [https://github.com/ICEI-PUC-Minas-CC-TI/plmg-cc-ti2-2025-2-g18-midas](https://github.com/ICEI-PUC-Minas-CC-TI/plmg-cc-ti2-2025-2-g18-midas)
