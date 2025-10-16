package app;

import static spark.Spark.*;
import service.ObjetivoService;

public class AplicacaoObjetivo {
    public static void main(String[] args) throws Exception {
        // Instancia o service de Objetivos
        ObjetivoService service = new ObjetivoService();

        // Configura pasta estática para servir arquivos públicos (CSS, JS, HTML)
        // O caminho relativo parte do diretório Backend
        staticFiles.externalLocation("../FrontEnd/public");

        // === Rotas principais ===
        // Página inicial com lista de objetivos
        get("/objetivos", service::listar);

        // Formulário para novo objetivo
        get("/objetivos/novo", service::formNovo);

        // Criar novo objetivo (método POST)
        post("/objetivos/criar", service::criar);

        // Formulário para edição de objetivo
        get("/objetivos/editar/:id", service::formEditar);

        // Atualizar objetivo existente (método POST)
        post("/objetivos/atualizar/:id", service::atualizar);

        // Excluir objetivo
        get("/objetivos/excluir/:id", service::excluir);

        // Porta padrão do Spark
        port(4567);

        System.out.println(" Servidor rodando em: http://localhost:4567/objetivos");
    }
}
