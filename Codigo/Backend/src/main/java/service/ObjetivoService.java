package service;

import dao.ObjetivoDAO;
import model.Objetivo;
import spark.Request;
import spark.Response;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class ObjetivoService {

    private final ObjetivoDAO dao = new ObjetivoDAO();

    // Caminho base para os HTMLs (ajuste se necessário)
    private static final String CAMINHO_HTML = "../FrontEnd/public/modulos/objetivos/";

    // === Carrega HTML externo ===
    private String carregarHTML(String arquivo) throws Exception {
        String caminho = CAMINHO_HTML + arquivo;
        return Files.readString(Paths.get(caminho));
    }

    private String substituir(String template, String marcador, String valor) {
        return template.replace(marcador, valor);
    }

    // === Listar todos os objetivos ===
    public Object listar(Request req, Response res) {
        try {
            List<Objetivo> lista = dao.get();

            StringBuilder linhas = new StringBuilder();
            for (Objetivo o : lista) {
                linhas.append("<tr>")
                      .append("<td>").append(o.getId()).append("</td>")
                      .append("<td>").append(o.getNome()).append("</td>")
                      .append("<td>").append(o.getValorInicial()).append("</td>")
                      .append("<td>").append(o.getValor()).append("</td>")
                      .append("<td>").append(o.getData()).append("</td>")
                      .append("<td>").append(o.getCor()).append("</td>")
                      .append("<td>").append(o.getDescricao()).append("</td>")
                      .append("<td>").append(o.getIcone()).append("</td>")
                      .append("<td>")
                      .append("<a href='/objetivos/editar/").append(o.getId()).append("'>Editar</a> | ")
                      .append("<a href='/objetivos/excluir/").append(o.getId()).append("'>Excluir</a>")
                      .append("</td>")
                      .append("</tr>");
            }

            String html = carregarHTML("objetivos.html");
            return substituir(html, "{{tabelaObjetivos}}", linhas.toString());

        } catch (Exception e) {
            res.status(500);
            return "Erro ao listar objetivos: " + e.getMessage();
        }
    }

    // === Exibir formulário de novo objetivo ===
    public Object formNovo(Request req, Response res) {
        try {
            String html = carregarHTML("detalhes.html");

            return html.replace("{{tituloPagina}}", "Novo Objetivo")
                       .replace("{{action}}", "/objetivos/criar")
                       .replace("{{id}}", "")
                       .replace("{{idReadonly}}", "")
                       .replace("{{nome}}", "")
                       .replace("{{valor}}", "")
                       .replace("{{valorInicial}}", "")
                       .replace("{{data}}", "")
                       .replace("{{cor}}", "#000000")
                       .replace("{{descricao}}", "")
                       .replace("{{icone}}", "");
        } catch (Exception e) {
            res.status(500);
            return "Erro ao abrir formulário: " + e.getMessage();
        }
    }

    // === Criar novo objetivo ===
    public Object criar(Request req, Response res) {
        try {
            String nome = req.queryParams("nome");
            double valor = Double.parseDouble(req.queryParams("valor"));
            double valorInicial = Double.parseDouble(req.queryParams("valorInicial"));
            String data = req.queryParams("data");
            String cor = req.queryParams("cor");
            String descricao = req.queryParams("descricao");
            String icone = req.queryParams("icone");

            Objetivo obj = new Objetivo(0, nome, valor, valorInicial, data, cor, descricao, icone);
            dao.insert(obj);

            res.redirect("/objetivos");
            return null;
        } catch (Exception e) {
            res.status(500);
            return "Erro ao criar objetivo: " + e.getMessage();
        }
    }

    // === Exibir formulário de edição ===
    public Object formEditar(Request req, Response res) {
        try {
            int id = Integer.parseInt(req.params("id"));
            Objetivo o = dao.get(id);

            if (o == null) {
                res.status(404);
                return "Objetivo não encontrado.";
            }

            String html = carregarHTML("detalhes.html");
            return html.replace("{{tituloPagina}}", "Editar Objetivo")
                       .replace("{{action}}", "/objetivos/atualizar/" + id)
                       .replace("{{id}}", String.valueOf(o.getId()))
                       .replace("{{idReadonly}}", "readonly")
                       .replace("{{nome}}", o.getNome())
                       .replace("{{valor}}", String.valueOf(o.getValor()))
                       .replace("{{valorInicial}}", String.valueOf(o.getValorInicial()))
                       .replace("{{data}}", o.getData())
                       .replace("{{cor}}", o.getCor())
                       .replace("{{descricao}}", o.getDescricao())
                       .replace("{{icone}}", o.getIcone());
        } catch (Exception e) {
            res.status(500);
            return "Erro ao abrir formulário: " + e.getMessage();
        }
    }

    // === Atualizar objetivo ===
    public Object atualizar(Request req, Response res) {
        try {
            int id = Integer.parseInt(req.params("id"));
            String nome = req.queryParams("nome");
            double valor = Double.parseDouble(req.queryParams("valor"));
            double valorInicial = Double.parseDouble(req.queryParams("valorInicial"));
            String data = req.queryParams("data");
            String cor = req.queryParams("cor");
            String descricao = req.queryParams("descricao");
            String icone = req.queryParams("icone");

            Objetivo obj = new Objetivo(id, nome, valor, valorInicial, data, cor, descricao, icone);
            dao.update(obj);

            res.redirect("/objetivos");
            return null;
        } catch (Exception e) {
            res.status(500);
            return "Erro ao atualizar objetivo: " + e.getMessage();
        }
    }

    // === Excluir objetivo ===
    public Object excluir(Request req, Response res) {
        try {
            int id = Integer.parseInt(req.params("id"));
            dao.delete(id);

            res.redirect("/objetivos");
            return null;
        } catch (Exception e) {
            res.status(500);
            return "Erro ao excluir objetivo: " + e.getMessage();
        }
    }
}
