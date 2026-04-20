package br.gov.bcb.cotacoes;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

final class BcbDownloader {

    /**
     * Baixa o fechamento diario do Bacen em CSV.
     * Exemplo de URL: https://www4.bcb.gov.br/Download/fechamento/20260417.csv
     */
    Path downloadFechamentoCsv(String yyyymmdd, Path outDir) throws IOException, InterruptedException {
        if (!DateUtil.isValidYyyyMmDd(yyyymmdd)) {
            throw new IllegalArgumentException("Data invalida: " + yyyymmdd + " (esperado YYYYMMDD)");
        }

        Files.createDirectories(outDir);

        String url = "https://www4.bcb.gov.br/Download/fechamento/" + yyyymmdd + ".csv";
        Path target = outDir.resolve(yyyymmdd + ".csv");

        downloadToFile(url, target);
        return target;
    }

    private static void downloadToFile(String url, Path target) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .header("User-Agent", "Mozilla/5.0")
                .build();

        Path tmp = target.resolveSibling(target.getFileName().toString() + ".part");

        HttpResponse<Path> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofFile(tmp,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING,
                        StandardOpenOption.WRITE)
        );

        int code = response.statusCode();
        if (code < 200 || code >= 300) {
            try { Files.deleteIfExists(tmp); } catch (Exception ignored) {}
            throw new IOException("Falha no download. HTTP " + code + " para " + url);
        }

        Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }
}
