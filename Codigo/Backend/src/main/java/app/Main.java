package app;

import controller.ObjetivoController;
import controller.TutorialController;
import controller.LancamentoController;
import controller.CalendarioController;
import controller.CarteiraController;

import static spark.Spark.*;

public class Main {
    public static void main(String[] args) {
        // Configuração do servidor API
        port(3003);
        
        // Configurar CORS para permitir requests do FrontEnd
        enableCORS();
        
        // Configurar controller da API
        ObjetivoController objetivoController = new ObjetivoController();
        TutorialController tutorialController = new TutorialController();
        LancamentoController lancamentoController = new LancamentoController();
        CalendarioController calendarioController = new CalendarioController(); 
        CarteiraController carteiraController = new CarteiraController();
        
        // Configurar rotas da API de objetivos
        objetivoController.configureRoutes();

         // Configurar rotas da API de tutoriais
        tutorialController.configureRoutes();
        
        // Configurar rotas da API de lançamentos
        lancamentoController.configureRoutes();

        // Configurar rotas da API de calendário
        calendarioController.configureRoutes(); 
        // Configurar rotas da API de carteiras
        carteiraController.configureRoutes();
        
        // Rota de health check
        get("/health", (req, res) -> {
            return "{\"status\": \"OK\", \"message\": \"API funcionando\"}";
        });
        
        // Rota padrão da API
        get("/", (req, res) -> {
            return "{\"message\": \"API de Finanças - Use /objetivos para acessar os endpoints\"}";
        });


        
        System.out.println(" API Server is running at http://localhost:3003");
        System.out.println(" Endpoints disponíveis:");
        System.out.println("   GET    /objetivos");
        System.out.println("   GET    /objetivos/:id");
        System.out.println("   POST   /objetivos");
        System.out.println("   PUT    /objetivos/:id");
        System.out.println("   DELETE /objetivos/:id");
        System.out.println("   POST   /objetivos/:id/depositos");
    }
    
    private static void enableCORS() {
        options("/*", (request, response) -> {
            String accessControlRequestHeaders = request.headers("Access-Control-Request-Headers");
            if (accessControlRequestHeaders != null) {
                response.header("Access-Control-Allow-Headers", accessControlRequestHeaders);
            }
            
            String accessControlRequestMethod = request.headers("Access-Control-Request-Method");
            if (accessControlRequestMethod != null) {
                response.header("Access-Control-Allow-Methods", accessControlRequestMethod);
            }
            
            return "OK";
        });
        
        before((request, response) -> {
            response.header("Access-Control-Allow-Origin", "*");
            response.header("Access-Control-Allow-Headers", "*");
            response.header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            response.type("application/json");
        });
    }
}