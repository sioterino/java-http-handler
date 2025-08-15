import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

// Um tratador deve implementar a interface HttpHandler
class MeuHandler implements HttpHandler {

    // O método handle é chamado para processar uma requisição.
    // A requisição é representada por um objeto HttpExchange
    @Override
    public void handle(HttpExchange httpExchange) throws IOException {
        // obtém um OutputStream para gerar o corpo da mensagem de resposta
        OutputStream outputStream = httpExchange.getResponseBody();


        URI uri = httpExchange.getRequestURI();
        if (uri.getPath().contains("/favicon.ico")) return;
        Path path = Paths.get("/home/aluno/web" + uri.getPath());

        if (!Files.exists(path)) {
            // 404 -> doesnt exist

            String htmlResponse = "<html><body><h1>404! Path not found!</h1></body></html>";

            Headers headers = httpExchange.getResponseHeaders();
            headers.set("Content-Type", "text/html");

            httpExchange.sendResponseHeaders(404, htmlResponse.length());

            outputStream.write(htmlResponse.getBytes());
            outputStream.flush();
            outputStream.close();

            return;
        }

        if (Files.isDirectory(path)) {

            StringBuilder response = new StringBuilder();
            File dir = path.toFile();

            response.append("<html><body><h1>")
                    .append(uri.getPath())
                    .append("</h1>");

            if (dir.listFiles().length == 0) {
                response.append("<p>Empty dir</p>");

            } else {
                response.append("<ul>");
                for (File file : dir.listFiles()) {
                    String fileName = file.isDirectory() ? file.getName() + "/" : file.getName();
                    response.append("<li><a href=\"")
                            .append(uri.getPath().endsWith("/") ? uri.getPath() : uri.getPath() + "/")
                            .append(fileName)
                            .append("\">")
                            .append(fileName)
                            .append("</a></li>");
                }

                response.append("</ul></body></html>");
            }

            Headers headers = httpExchange.getResponseHeaders();
            headers.set("Content-Type", "text/html");

            String htmlResponse = response.toString();
            httpExchange.sendResponseHeaders(404, htmlResponse.length());

            outputStream.write(htmlResponse.getBytes());
            outputStream.flush();
            outputStream.close();

            return;
        }

        if (Files.isRegularFile(path)) {
            // loads file (.png, .js, .html, .txt) on web
            String contentType = Files.probeContentType(path);
            if (contentType == null)
                contentType = "application/octet-stream";

            byte[] fileBytes = Files.readAllBytes(path);
            Headers headers = httpExchange.getResponseHeaders();
            headers.set("Content-Type", contentType);

            httpExchange.sendResponseHeaders(200, fileBytes.length);
            outputStream.write(fileBytes);
            outputStream.flush();
            outputStream.close();
        }
    }
}

public class Main {

    public static void main(String[] args) throws Exception {
        // Cria um servidor HTTP, que recebe requisições em localhost no port 8080 (e com backlog 0)
        HttpServer srv = HttpServer.create(new InetSocketAddress("localhost", 8080), 0);

        srv.createContext("/", new MeuHandler());

        // Executa o servidor HTTP
        srv.start();

    }
}