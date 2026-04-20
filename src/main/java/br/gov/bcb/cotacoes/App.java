package br.gov.bcb.cotacoes;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Entrada (CLI) do programa.
 *
 * Uso:
 *   java -jar cotacoes-bacem-1.0.0.jar --date=YYYYMMDD --out=C:\\bcb\\downloads
 */
public class App {

    public static void main(String[] args) throws Exception {
        CliOptions options = CliOptions.parse(args);

        Path outDir = options.outDir != null
                ? options.outDir
                : Paths.get(System.getProperty("user.home"), "bcb", "downloads");

        String date = options.date != null ? options.date : DateUtil.lastBusinessDayYyyyMmDd();

        Path savedTo = new BcbDownloader().downloadFechamentoCsv(date, outDir);
        System.out.println("OK: " + savedTo.toAbsolutePath());
    }
}
