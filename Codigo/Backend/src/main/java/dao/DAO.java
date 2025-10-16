package dao;

import java.sql.*;
import java.security.*;
import java.math.*;

// Conexão com o banco de dados PostgreSQL no Azure
public class DAO {
    protected Connection conexao;

    public DAO() {
        conexao = null;
    }

    public boolean conectar() {
        String driverName = "org.postgresql.Driver";
        String serverName = "ti2-midas-db.postgres.database.azure.com";
        String mydatabase = "db_midas"; 
        int porta = 5432;

        // 🔹 No Azure, o nome de usuário deve vir com o sufixo do servidor
        String username = "admti2midas@ti2-midas-db";
        String password = "ti2@midasdb";

        String url = "jdbc:postgresql://" + serverName + ":" + porta + "/" + mydatabase 
                   + "?sslmode=require";

        boolean status = false;

        try {
            Class.forName(driverName);
            conexao = DriverManager.getConnection(url, username, password);
            status = (conexao != null);
            System.out.println("✅ Conexão efetuada com sucesso no PostgreSQL Azure!");
        } catch (ClassNotFoundException e) {
            System.err.println(" Driver PostgreSQL não encontrado: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println(" Erro de conexão com o PostgreSQL Azure: " + e.getMessage());
        }

        return status;
    }

    public boolean close() {
        boolean status = false;

        try {
            if (conexao != null && !conexao.isClosed()) {
                conexao.close();
                status = true;
                System.out.println("🔒 Conexão fechada com sucesso.");
            }
        } catch (SQLException e) {
            System.err.println(" Erro ao fechar conexão: " + e.getMessage());
        }
        return status;
    }

    public static String toMD5(String senha) throws Exception {
        MessageDigest m = MessageDigest.getInstance("MD5");
        m.update(senha.getBytes(), 0, senha.length());
        return new BigInteger(1, m.digest()).toString(16);
    }
}
