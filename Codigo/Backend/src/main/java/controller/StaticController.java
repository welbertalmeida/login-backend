package controller;

import static spark.Spark.*;

public class StaticController {
    
    public void configureRoutes() {
        // As rotas agora apontam diretamente para os arquivos no FrontEnd
        // Não é necessário redirecionar pois o staticFiles já serve os arquivos
        
        // Se precisar de rotas específicas, você pode manter:
        get("/cadastro/lancamento", (req, res) -> {
            res.redirect("/modulos/lancamentos/lancamentos.html");
            return null;
        });
        
        get("/cadastro/despesas", (req, res) -> {
            res.redirect("/modulos/lancamentos/despesas.html");
            return null;
        });
        
        get("/cadastro/receitas", (req, res) -> {
            res.redirect("/modulos/lancamentos/receitas.html");
            return null;
        });
        
        get("/cadastro/tutoriais", (req, res) -> {
            res.redirect("/modulos/tutoriais/tutorial.html");
            return null;
        });
        
        get("/tutoriais", (req, res) -> {
            res.redirect("/modulos/tutoriais/exibicaoTutorial.html");
            return null;
        });
        
        get("/carteiras", (req, res) -> {
            res.redirect("/modulos/carteiras/apresentacaoCarteira.html");
            return null;
        });
        
        get("/cadastro/carteiras", (req, res) -> {
            res.redirect("/modulos/carteiras/cadastroCarteira.html");
            return null;
        });
        
        get("/editar/carteiras", (req, res) -> {
            res.redirect("/modulos/carteiras/editarCarteira.html");
            return null;
        });
        
        get("/grafico/carteiras", (req, res) -> {
            res.redirect("/modulos/carteiras/graficoCarteira.html");
            return null;
        });
        
        get("/objetivos", (req, res) -> {
            res.redirect("/modulos/objetivos/objetivos.html");
            return null;
        });
        
        get("/objetivos/detalhes", (req, res) -> {
            res.redirect("/modulos/objetivos/detalhesObjetivos.html");
            return null;
        });
        
        get("/calendario", (req, res) -> {
            res.redirect("/modulos/calendario/calendario.html");
            return null;
        });
        
        get("/dashbord", (req, res) -> {
            res.redirect("/modulos/dashbord/dashbord.html");
            return null;
        });
    }
}