# cotacoes-bacem

Programa simples para baixar automaticamente o CSV diario de **fechamento** do Banco Central do Brasil.

- URL base: `https://www4.bcb.gov.br/Download/fechamento/YYYYMMDD.csv`
- O app monta a URL pela data e salva o arquivo localmente.

## O que ele baixa por padrao (automatico)

Se voce rodar **sem** `--date`, o programa baixa o **ultimo dia util**:

- na maioria dos dias: **ontem**
- se hoje for **segunda-feira**: baixa a **ultima sexta-feira**
- se rodar no fim de semana: baixa a **ultima sexta-feira**

> Observacao: isso cobre a sua regra de negocio comum. Nao considera feriados nacionais/locais (se precisar, da para evoluir depois).

## Pre-requisitos

- Windows
- Java 11+ instalado (e `java` no `PATH`)
- Maven (`mvn`) instalado **ou** usar o Maven da IDE

## Estrutura do projeto (sim, ajuda bastante)

Voce *nao e obrigado* a ter “estrutura”, mas um projeto Maven deixa tudo repetivel:

- dependencias e versao do Java ficam declaradas no `pom.xml`
- voce gera um `.jar` executavel (`mvn package`)
- facilita agendar no Windows (aponta para o `.jar`)

## Como compilar

No diretorio do projeto:

```powershell
mvn test
mvn -DskipTests package
```

O `.jar` sera gerado em `target\cotacoes-bacem-1.0.0.jar`.

## Como executar manualmente

Baixar o **ultimo dia util** (automatico):

```powershell
java -jar .\target\cotacoes-bacem-1.0.0.jar
```

Baixar uma **data especifica** e escolher pasta de saida:

```powershell
java -jar .\target\cotacoes-bacem-1.0.0.jar --date=20260417 --out="C:\bcb\downloads"
```

## Agendar para rodar todo dia as 13:30

Eu deixei um script que cria/atualiza uma tarefa no **Agendador de Tarefas**:

```powershell
# 1) Compile o jar
mvn -DskipTests package

# 2) Crie a tarefa (rodara diariamente e vai baixar o ultimo dia util automaticamente)
powershell -ExecutionPolicy Bypass -File .\scripts\install-scheduled-task.ps1 -Time 13:30 -OutDir "$env:USERPROFILE\bcb\downloads"

# 3) Testar na hora
Start-ScheduledTask -TaskName BCB_Cotacoes_Fechamento_Diario
```

### Pontos importantes

1. **Feriados**: a regra atual pula apenas sabado/domingo. Se o Bacen nao publicar por feriado, podemos ajustar para tentar datas anteriores ate encontrar um arquivo existente.
2. **Permissoes**: a tarefa precisa de permissao pra gravar na pasta de saida.
3. **Java no PATH**: o agendador chama `java`. Se sua maquina nao tiver Java no PATH, ajuste o script pra apontar para `C:\Program Files\Java\...\bin\java.exe`.
4. **Rede/Proxy**: se houver proxy corporativo, talvez seja necessario configurar `JAVA_TOOL_OPTIONS` ou propriedades do Java.

## Proximos upgrades (se quiser)

- Salvar sempre com nome fixo `fechamento.csv` **e** mover o antigo para um historico.
- Log em arquivo (para auditoria no agendador).
- Baixar automaticamente o "ultimo arquivo disponivel" no sentido estrito: tentar ontem, anteontem, ... ate achar um HTTP 200 (cobre feriados).
