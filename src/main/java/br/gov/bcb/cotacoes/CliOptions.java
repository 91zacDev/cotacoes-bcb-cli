package br.gov.bcb.cotacoes;

import java.nio.file.Path;
import java.nio.file.Paths;

final class CliOptions {
    final String date; // YYYYMMDD
    final Path outDir;

    private CliOptions(String date, Path outDir) {
        this.date = date;
        this.outDir = outDir;
    }

    static CliOptions parse(String[] args) {
        String date = null;
        Path outDir = null;

        for (String arg : args) {
            if (arg == null) continue;
            if (arg.startsWith("--date=")) {
                date = arg.substring("--date=".length()).trim();
            } else if (arg.startsWith("--out=")) {
                String raw = arg.substring("--out=".length()).trim();
                if (!raw.isEmpty()) {
                    outDir = Paths.get(raw);
                }
            }
        }

        if (date != null && !date.isEmpty() && !DateUtil.isValidYyyyMmDd(date)) {
            throw new IllegalArgumentException("--date deve estar no formato YYYYMMDD e ser uma data válida. Ex: 20260417");
        }

        return new CliOptions((date != null && date.isEmpty()) ? null : date, outDir);
    }
}
