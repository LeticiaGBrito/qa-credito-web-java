# QA Crédito Web — Java

[![Qualidade de Software - Java](https://github.com/LeticiaGBrito/qa-credito-web-java/actions/workflows/qualidade-java.yml/badge.svg?branch=main)](https://github.com/LeticiaGBrito/qa-credito-web-java/actions/workflows/qualidade-java.yml)

Projeto de portfólio de **Quality Engineering**, com uma aplicação Web de simulação de crédito e uma suíte integrada de testes automatizados em Java. Demonstra uma estratégia de qualidade que reúne testes unitários, de API, de contrato, de interface Web, de integração, BDD, performance, cobertura de código, análise estática, integração contínua e empacotamento para deploy.

**Projeto exclusivamente educacional.** As regras são fictícias, não representam políticas reais de concessão de crédito e não têm vínculo com instituições financeiras. Utilize somente dados fictícios.

## Resultados de qualidade

Referência das validações realizadas em dezembro de 2026 na branch `feature/web-api-integration`, incluindo o commit `d2b5f43`. Os números são resultados históricos das execuções realizadas, não indicadores em tempo real.

| Indicador | Resultado validado |
| --- | ---: |
| Total de testes automatizados | **110** |
| Testes aprovados na regressão de CI | **110/110 (100%)** |
| Falhas / ignorados na regressão positiva | **0 / 0** |
| JaCoCo — cobertura de instruções | **87,50%** |
| JaCoCo — cobertura de branches | **94,12%** |
| JaCoCo — cobertura de linhas | **86,16%** |
| Regras de negócio (`AnaliseCreditoService`) | **100% de linhas e branches** |
| SonarQube — cobertura geral na análise local | **88,5%** |
| SonarQube — Quality Gate na análise local | **Aprovado** |
| SonarQube — issues abertas / duplicação | **0 / 0%** |
| Performance | **5 perfis aprovados localmente** |
| Smoke k6 no GitHub Actions | **26/26 checks, 0 falhas HTTP** |
| Proteção da branch `main` | **Ativa; check de qualidade obrigatório** |

A regressão completa foi validada no Windows e no GitHub Actions (Ubuntu, Java 17 e Chrome headless). A execução de qualidade nº 6 concluiu os 110 testes em 15/12/2026. O deploy dessa revisão será conferido após sua integração à `main`; a demonstração pública anteriormente validada estava no commit `30c2653`. Consulte o histórico de [Actions](https://github.com/LeticiaGBrito/qa-credito-web-java/actions) e o [PR de integração](https://github.com/LeticiaGBrito/qa-credito-web-java/pull/1) para acompanhar as versões.

## Demonstração pública

| Recurso | Link |
| --- | --- |
| Simulador Web | [Acessar simulador](https://qa-credito-web-java.onrender.com/simulador) |
| Swagger UI | [Acessar documentação interativa](https://qa-credito-web-java.onrender.com/docs) |
| OpenAPI | [Consultar especificação](https://qa-credito-web-java.onrender.com/openapi.json) |
| Health | [Consultar disponibilidade](https://qa-credito-web-java.onrender.com/health) |

A aplicação está hospedada no Render utilizando Docker e Java 17. O serviço usa o plano gratuito e pode entrar em inatividade; a primeira requisição após esse período pode demorar cerca de 50 segundos ou mais.

Os testes automatizados utilizam uma aplicação local, independente da demonstração pública e dos demais projetos do portfólio. A publicação do código atualizado não é necessária para executar esta suíte.

## Sumário

- [Arquitetura e tecnologias](#arquitetura-e-tecnologias)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Estratégia de testes](#estratégia-de-testes)
- [Pré-requisitos e execução](#pré-requisitos-e-execução)
- [Relatórios e evidências](#relatórios-e-evidências)
- [Cobertura e análise de qualidade](#cobertura-e-análise-de-qualidade)
- [Testes de performance](#testes-de-performance)
- [Integração contínua e proteção da branch](#integração-contínua-e-proteção-da-branch)
- [Aplicação local e API](#aplicação-local-e-api)
- [Docker e hospedagem no Render](#docker-e-hospedagem-no-render)
- [Limites e escopo atual](#limites-e-escopo-atual)

## Arquitetura e tecnologias

O projeto é independente e utiliza o `HttpServer` do JDK para servir a interface Web e a API REST. A regra de negócio está concentrada em `AnaliseCreditoService`, sem dependência de banco de dados ou serviços externos. Os testes exercitam a aplicação em diferentes níveis.

```mermaid
flowchart TD
    WEB[Interface Web / Selenium] --> HTTP[HttpServer / API REST]
    API[RestAssured / Cucumber / k6] --> HTTP
    HTTP --> SERVICE[AnaliseCreditoService]
    SERVICE --> RESULT[ResultadoAnalise]
    UNIT[Testes unitários] --> SERVICE
    CONTRACT[Testes de contrato] --> HTTP
    INTEGRATION[Testes de integração Web e API] --> WEB
    INTEGRATION --> HTTP
```

| Tecnologia | Finalidade |
| --- | --- |
| Java 17, HttpServer e Gson | Aplicação, servidor HTTP e serialização JSON |
| BigDecimal | Representação e comparação de valores monetários |
| HTML, CSS e JavaScript | Interface e validações do formulário |
| Selenium WebDriver 4.51.0 e Selenium Manager | Automação Web e gerenciamento do driver do Chrome |
| JUnit 5.10.0 e JUnit Platform | Organização, parametrização e execução dos testes |
| RestAssured 6.3.0 e JSON Schema Validator | Automação da API e validação de contratos JSON |
| Cucumber JVM 7.14.0 / Gherkin | Cenários BDD Web e API |
| Gradle Wrapper 8.13 | Build, dependências, empacotamento e execução de tarefas |
| Allure | Relatórios de testes, resultados e anexos de evidência (Report 2.30.0) |
| JaCoCo 0.8.13 | Cobertura de código e limites obrigatórios |
| SonarQube Community Build | Análise estática e Quality Gate local |
| Grafana k6 2.4.0 | Smoke, carga, stress, spike e soak |
| OpenAPI 3.1 / Swagger UI | Contrato e documentação interativa da API |
| GitHub Actions | CI, publicação de artefatos e status checks |
| Docker e Render | Empacotamento, execução isolada e hospedagem |

As versões das dependências e dos plugins estão em [`build.gradle`](build.gradle). O Wrapper usa a versão e o SHA-256 definidos em [`gradle-wrapper.properties`](gradle/wrapper/gradle-wrapper.properties).

### Organização da automação

| Padrão ou componente | Aplicação no projeto |
| --- | --- |
| Page Object | `BasePage` e `CreditoPage` centralizam localizadores, esperas e ações Web |
| Factory | `DriverFactory` cria e configura o Chrome, incluindo o modo headless |
| Builder | `SolicitacaoCreditoBuilder` constrói massas de teste reutilizáveis |
| Strategy | `EstrategiaSerializacao`, `SerializacaoPadrao` e `SerializacaoComNulos` controlam a representação JSON |
| API Client | `CreditoApiClient` encapsula as interações com a API |
| Bases e suporte | `BaseApiTest`, `BaseWebTest` e `GerenciadorAplicacao` dão suporte ao ciclo de execução e à aplicação local |
| Extensão de evidências | `EvidenciaFalhaExtension` captura e anexa screenshots quando há navegador disponível |
| BDD | Features em Gherkin, steps Java e runner Cucumber integrado à JUnit Platform |
| Contratos | JSON Schemas versionados em `src/test/resources/schemas` |

A separação favorece reutilização, isolamento dos cenários e manutenção. Os testes Web utilizam sessões de navegador e Page Objects; os testes não exigem credenciais de usuários, banco de dados ou o endereço público do Render.

## Estrutura do projeto

```text
qa-credito-web-java/
├── .github/
│   └── workflows/
│       ├── performance-k6.yml
│       └── qualidade-java.yml
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
├── performance/
│   └── k6/
│       ├── config/
│       │   ├── environment.js
│       │   └── thresholds.js
│       ├── data/
│       │   └── solicitacoes.json
│       ├── scenarios/
│       │   ├── load.js
│       │   ├── smoke.js
│       │   ├── soak.js
│       │   ├── spike.js
│       │   └── stress.js
│       ├── utils/
│       │   ├── checks.js
│       │   ├── credito-client.js
│       │   └── metrics.js
│       └── run-performance.ps1
├── scripts/
│   └── sonarqube/
│       └── iniciar-sonarqube.ps1
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── credito/
│   │   │       ├── AnaliseCreditoService.java
│   │   │       ├── CreditoWebApplication.java
│   │   │       └── ResultadoAnalise.java
│   │   └── resources/
│   │       ├── docs/
│   │       │   ├── openapi.json
│   │       │   └── swagger.html
│   │       └── web/
│   │           └── index.html
│   └── test/
│       ├── java/
│       │   └── credito/
│       │       ├── bdd/
│       │       │   ├── runners/
│       │       │   │   └── RunCucumberTest.java
│       │       │   └── steps/
│       │       │       └── AnaliseCreditoSteps.java
│       │       ├── builders/
│       │       │   └── SolicitacaoCreditoBuilder.java
│       │       ├── clients/
│       │       │   └── CreditoApiClient.java
│       │       ├── config/
│       │       │   └── ConfiguracaoApi.java
│       │       ├── factory/
│       │       │   └── DriverFactory.java
│       │       ├── models/
│       │       │   └── SolicitacaoCredito.java
│       │       ├── pages/
│       │       │   ├── BasePage.java
│       │       │   └── CreditoPage.java
│       │       ├── strategies/
│       │       │   ├── EstrategiaSerializacao.java
│       │       │   ├── SerializacaoComNulos.java
│       │       │   └── SerializacaoPadrao.java
│       │       ├── support/
│       │       │   ├── BaseApiTest.java
│       │       │   ├── BaseWebTest.java
│       │       │   ├── EvidenciaFalhaExtension.java
│       │       │   └── GerenciadorAplicacao.java
│       │       └── tests/
│       │           ├── api/
│       │           │   ├── AnaliseCreditoDadosInvalidosApiTest.java
│       │           │   ├── AnaliseCreditoPositivoApiTest.java
│       │           │   ├── AnaliseCreditoReprovadoApiTest.java
│       │           │   ├── DisponibilidadeApiTest.java
│       │           │   ├── DocumentacaoApiTest.java
│       │           │   ├── ProtocoloHttpApiTest.java
│       │           │   └── SerializacaoApiTest.java
│       │           ├── contract/
│       │           │   └── ContratoApiTest.java
│       │           ├── integration/
│       │           │   └── AnaliseCreditoIntegracaoTest.java
│       │           ├── unit/
│       │           │   ├── AnaliseCreditoServiceTest.java
│       │           │   ├── EstrategiaSerializacaoTest.java
│       │           │   └── SolicitacaoCreditoBuilderTest.java
│       │           └── web/
│       │               ├── AmbienteWebTest.java
│       │               ├── ComportamentoFormularioTest.java
│       │               ├── DadosInvalidosTest.java
│       │               ├── SolicitacaoCreditoTest.java
│       │               └── ValidacaoFormularioTest.java
│       └── resources/
│           ├── features/
│           │   └── analise-credito.feature
│           ├── schemas/
│           │   ├── analise-credito-schema.json
│           │   ├── erro-schema.json
│           │   └── health-schema.json
│           ├── allure.properties
│           └── junit-platform.properties
├── .dockerignore
├── .gitattributes
├── .gitignore
├── build.gradle
├── Dockerfile
├── gradlew
├── gradlew.bat
├── README.md
└── settings.gradle
```

A estrutura apresenta os arquivos versionados no Git. Diretórios
gerados durante a execução, como `build/` e `.gradle/`, não fazem
parte da árvore apresentada.

## Estratégia de testes

A suíte possui **110 execuções de testes**, incluindo casos parametrizados e exemplos de Scenario Outline. Os cenários k6 são executados separadamente e não integram essa contagem.

| Nível | Quantidade | Escopo |
| --- | ---: | --- |
| Unitário | 26 | Regras de negócio, Builder e estratégias de serialização |
| API | 45 | Aprovação, reprovação, dados inválidos, protocolo HTTP, disponibilidade, documentação e serialização |
| Contrato | 4 | Validação dos schemas das respostas de aprovação, reprovação, erro e health |
| Web | 25 | Formulário, regras de negócio, valores inválidos, formatos monetários, limpeza e ambiente Selenium |
| Integração | 6 | Consistência entre resultados Web e API para os mesmos dados |
| BDD | 4 | Exemplos de aprovação e reprovação pela interface Web e pela API |
| **Total** | **110** | |

Os 25 testes Web incluem 24 cenários do simulador e 1 verificação do ambiente Selenium. A cobertura funcional inclui limites exatos, campos obrigatórios, dados nulos e malformados, múltiplos motivos de reprovação, métodos HTTP incorretos, tipo de conteúdo incompatível e limite de tamanho do corpo da requisição.

Os testes de API verificam códigos HTTP e corpos de resposta. Os testes de contrato verificam estruturas JSON com schemas próprios em [`src/test/resources/schemas`](src/test/resources/schemas). Os cenários de integração verificam a consistência dos resultados entre as duas interfaces.

### BDD / Gherkin

A feature [`analise-credito.feature`](src/test/resources/features/analise-credito.feature) possui cenários para Web e API. O runner `credito.bdd.runners.RunCucumberTest` utiliza o engine Cucumber, seleciona a tag `@bdd`, localiza os steps em `credito.bdd.steps` e gera resultados HTML, JSON e Allure.

## Pré-requisitos e execução

- JDK 17 e Google Chrome para a suíte de testes.
- Git para obter o projeto.
- Internet na primeira execução para resolver o Wrapper, dependências e componentes do Selenium Manager.
- k6 instalado e disponível no `PATH` para performance.
- Docker Desktop / Linux containers para validar a imagem; para o SonarQube local, o script fornecido também requer WSL no Windows.

O Gradle é fornecido pelo Wrapper; não é necessário instalar o Gradle separadamente. Docker e k6 não são obrigatórios para rodar a suíte funcional. Os comandos a seguir partem da raiz do projeto.

### Clonar e verificar o ambiente

```powershell
git clone https://github.com/LeticiaGBrito/qa-credito-web-java.git
cd qa-credito-web-java
java -version
.\gradlew.bat --version
```

### Executar a suíte completa e os critérios de cobertura

Windows PowerShell:

```powershell
.\gradlew.bat --no-daemon --console=plain clean check
```

Linux:

```bash
chmod +x gradlew
./gradlew --no-daemon --console=plain clean check
```

O comando `check` inclui os testes, o relatório JaCoCo e a verificação obrigatória dos limites. Se quiser executar apenas os testes, use `test`. O Gradle pode reutilizar resultados `UP-TO-DATE`; use `--rerun-tasks` ou `clean` quando precisar assegurar uma nova execução. `clean` remove a pasta `build` e os relatórios anteriores: preserve as evidências necessárias antes de executá-lo.

### Executar por nível ou por classe

Exemplos para Windows PowerShell (execute somente o nível desejado):

```powershell
.\gradlew.bat test --tests "credito.tests.unit.*"
.\gradlew.bat test --tests "credito.tests.api.*"
.\gradlew.bat test --tests "credito.tests.contract.*"
.\gradlew.bat test --tests "credito.tests.integration.*"
.\gradlew.bat test --tests "credito.bdd.runners.RunCucumberTest"
```

Para os 25 testes Web, incluindo o teste de ambiente:

```powershell
.\gradlew.bat test --tests "credito.tests.web.*"
```

As execuções filtradas não substituem a regressão completa. Gere a cobertura geral executando `clean check` sem filtros. Para executar no Linux, substitua `.\gradlew.bat` por `./gradlew`.

### Execução headless e paralela

A execução padrão é sequencial. `-Pparalelo=true` habilita a configuração de paralelismo do JUnit e do Cucumber, com estratégia fixa de 2 threads em cada engine conforme [`junit-platform.properties`](src/test/resources/junit-platform.properties). O Gradle continua com `maxParallelForks = 1`.

Modo headless sequencial no Windows, preservando a variável anterior:

```powershell
$headlessAnterior = $env:HEADLESS
$env:HEADLESS = "true"
try {
    .\gradlew.bat --no-daemon --console=plain clean check "-Pparalelo=false"
} finally {
    if ($null -eq $headlessAnterior) { Remove-Item Env:HEADLESS -ErrorAction SilentlyContinue }
    else { $env:HEADLESS = $headlessAnterior }
}
```

Para uma execução paralela, mantenha o bloco e substitua a propriedade `-Pparalelo=false` por `-Pparalelo=true`. No Linux, a forma equivalente sequencial é `HEADLESS=true ./gradlew --no-daemon --console=plain clean check -Pparalelo=false`.

No modo headless, o Chrome utiliza uma janela de 1440 × 1000. No modo visível, o navegador é maximizado. O workflow de CI usa headless e sequencial por padrão; também disponibiliza uma opção de paralelismo na execução manual. A execução de CI nº 6 apresentada nesta documentação é a regressão padrão, não uma certificação do modo paralelo remoto.

## Relatórios e evidências

| Relatório / evidência | Caminho local |
| --- | --- |
| Gradle HTML | `build/reports/tests/test/index.html` |
| JUnit XML | `build/test-results/test/` |
| Cucumber HTML | `build/reports/cucumber/cucumber.html` |
| Cucumber JSON | `build/reports/cucumber/cucumber.json` |
| Allure Results | `build/allure-results/` |
| Allure Report | `build/reports/allure-report/allureReport/index.html` |
| JaCoCo HTML | `build/reports/jacoco/test/html/index.html` |
| JaCoCo XML | `build/reports/jacoco/test/jacocoTestReport.xml` |
| JaCoCo CSV | `build/reports/jacoco/test/jacocoTestReport.csv` |
| Screenshots de falhas | `build/evidencias/screenshots/` |
| k6 (execução pelo script) | `build/reports/k6/<cenario>/` |
| Problemas Gradle, quando gerado | `build/reports/problems/problems-report.html` |

### Gerar o Allure Report

Após a regressão, usando os resultados existentes:

```powershell
.\gradlew.bat --no-daemon --console=plain allureReport --clean -x test
```

A opção `--clean` substitui o relatório HTML anterior, não os resultados da suíte. Utilize uma execução limpa para evitar acumular resultados antigos no diretório `build/allure-results`. O relatório gerado deve ser visualizado mantendo a estrutura de arquivos junta; use um servidor HTTP local para visualização se o navegador bloquear recursos em `file://`.

### Captura de falhas

A extensão [EvidenciaFalhaExtension](src/test/java/credito/support/EvidenciaFalhaExtension.java) trata exceções durante a execução ou no `@BeforeEach` do JUnit, quando há navegador disponível. A mesma captura é gravada em PNG e anexada ao Allure. O nome inclui classe, método, etapa e UUID. A captura corresponde à área visível da página e a exceção original é relançada; eventual erro ao salvar a evidência não mascara a falha inicial.

A funcionalidade foi exercitada localmente com uma falha proposital posteriormente removida. Em CI, o artefato de imagens é condicional: uma execução positiva sem screenshot gerado não precisa publicá-lo. A validação negativa remota do JUnit não foi um teste de captura de navegador.

Os relatórios, resultados e capturas gerados não são versionados; no CI, são disponibilizados como artefatos. O acervo local de evidências foi mantido fora do repositório.

## Cobertura e análise de qualidade

### JaCoCo: critérios obrigatórios

| Métrica | Limite mínimo | Resultado validado |
| --- | ---: | ---: |
| Instruções da aplicação | 85% | 87,50% (504/576) |
| Branches da aplicação | 90% | 94,12% (64/68) |
| Linhas da aplicação | 85% | 86,16% (137/159) |
| Linhas de `AnaliseCreditoService` | 100% | 100% (28/28) |
| Branches de `AnaliseCreditoService` | 100% | 100% (22/22) |

```powershell
.\gradlew.bat clean check
```

A configuração também permite gerar o relatório com `jacocoTestReport` e executar a verificação com `jacocoTestCoverageVerification`. A tarefa `check` depende dessa verificação. Se algum limite não for atingido, o build falha. O relatório também inclui métodos, classes e complexidade. Na execução de referência, os três arquivos de classe tiveram cobertura de classes de 100% (3/3); isso não implica cobertura de todas as instruções ou caminhos.

O limite de instruções foi elevado temporariamente a 100% para validar a falha da pipeline; a configuração foi restaurada para 85% após o teste negativo.

### SonarQube: análise local independente

A análise estática foi validada com SonarQube Community Build em uma demonstração local. O resultado de referência apresentou Quality Gate aprovado, cobertura geral de 88,5%, zero issues abertas, zero duplicações e classificações A em segurança, confiabilidade e manutenibilidade. Trata-se do escopo analisado, não de uma auditoria completa de segurança. A análise de New Code configurada não teve seu critério de cobertura avaliado nessa referência; análise de composição de software (SCA) não foi executada.

O plugin SonarQube é carregado fora do GitHub Actions. A pipeline remota utiliza o JaCoCo como critério de cobertura; o Quality Gate do SonarQube é uma validação local separada, não um check obrigatório do PR.

O script [`iniciar-sonarqube.ps1`](scripts/sonarqube/iniciar-sonarqube.ps1) pressupõe um contêiner local previamente criado com o nome `sonarqube`, acessível em `http://localhost:9000`, e Docker Desktop com WSL. Ele configura `vm.max_map_count` no ambiente Docker Desktop, inicia o contêiner caso esteja parado e aguarda a disponibilidade do serviço. Essa configuração altera um parâmetro do kernel WSL e é destinada ao ambiente local de desenvolvimento.

Se o contêiner já estiver configurado, execute no Windows:

```powershell
.\scripts\sonarqube\iniciar-sonarqube.ps1
```

Acesse [http://localhost:9000](http://localhost:9000), configure o projeto `qa-credito-web-java` e o Quality Gate no servidor, e utilize um token de análise criado para sua própria instalação. Não versione nem exiba o token. Com o servidor disponível e `SONAR_TOKEN` configurado apenas na sessão local:

```powershell
.\gradlew.bat --no-daemon --console=plain sonar "-Dsonar.host.url=http://localhost:9000"
```

A configuração importa o XML do JaCoCo e a tarefa `sonar` depende da geração do relatório de cobertura. Ao concluir a análise, remova o token da sessão se ele foi definido somente para essa execução. O ambiente local utilizado para demonstração usa armazenamento de avaliação, não uma instalação SonarQube de produção; o script não provisiona banco de dados nem cria o serviço do zero.

## Testes de performance

Os testes de performance são independentes da suíte JUnit. O projeto utiliza Grafana k6, com dados de solicitação fictícios, configuração centralizada, cliente HTTP, checks e métricas customizadas.

### Cenários implementados

| Cenário | Perfil configurado | Objetivo |
| --- | --- | --- |
| `smoke` | 1 VU, 1 iteração e 6 solicitações | Conferir a disponibilidade e os resultados essenciais |
| `load` | Até 10 VUs; 1m20s de etapas | Verificar o comportamento sob carga definida |
| `stress` | Até 50 VUs; 2m30s de etapas | Avaliar resposta com aumento progressivo de carga |
| `spike` | Até 100 VUs; 1m12s de etapas | Simular aumento e redução bruscos de usuários virtuais |
| `soak` | Até 10 VUs; 10m40s de etapas | Observar sustentação de carga ao longo do tempo |

As durações são a soma das etapas configuradas nos scripts; o tempo total pode incluir finalização de iterações e geração de relatórios. Esses perfis são educacionais, não dimensionamento de produção.

### Thresholds de performance

| Métrica | Critério | Cenários |
| --- | --- | --- |
| `checks` | `rate==1` | Todos |
| `http_req_failed` | `rate==0` | Todos |
| `credito_taxa_sucesso` | `rate==1` | Todos |
| `credito_respostas_inesperadas_total` | `count==0` | Todos |
| `http_req_duration` | `p(95)<500` ms | Load, Stress, Spike e Soak |
| `credito_tempo_resposta` | `p(95)<500` ms | Load, Stress, Spike e Soak |

A configuração está em [`thresholds.js`](performance/k6/config/thresholds.js). Os quatro thresholds do Smoke verificam correção e disponibilidade; o Smoke registra latência, mas não aplica o limite de p95. Os demais perfis também avaliam latência. Uma reprovação de crédito esperada é uma resposta de negócio válida, não uma falha HTTP.

### Execução local no Windows

1. Instale o k6 e confira `k6 version`.
2. Em um terminal, inicie a aplicação com `.\gradlew.bat run` mantendo a porta 8080.
3. Em outro terminal, na raiz do projeto, execute o cenário desejado:

```powershell
.\performance\k6\run-performance.ps1 -Cenario smoke
```

O parâmetro `-Cenario` aceita o nome de um script existente (`smoke`, `load`, `stress`, `spike` ou `soak`). Por exemplo:

```powershell
.\performance\k6\run-performance.ps1 -Cenario load
```

O script verifica o `/health` antes de executar o k6, configura o dashboard, preserva as configurações anteriores de ambiente e gera `relatorio.html`, `resumo.json` e `execucao.txt` em `build/reports/k6/<cenario>/`. A reexecução substitui os três relatórios anteriores daquele cenário. O código de saída do k6 é propagado, e a ausência de evidências também pode marcar o script como falho.

Para uma execução direta (sem o tratamento e a organização dos relatórios pelo script):

```powershell
k6 run -e BASE_URL=http://127.0.0.1:8080 performance/k6/scenarios/smoke.js
```

Por padrão, `environment.js` utiliza `http://127.0.0.1:8080` e `REQUEST_TIMEOUT=30s`. Execute os testes apenas contra ambientes locais ou explicitamente autorizados. Não direcione carga, stress, spike ou soak à demonstração pública do Render.

### Resultado de referência

Os cinco perfis foram validados localmente. O Smoke positivo no GitHub Actions registrou 7 requisições HTTP (1 health e 6 análises), 26/26 checks aprovados, 0 falhas HTTP, 6/6 análises com resultado esperado, p95 HTTP de 49,41 ms e p95 da análise de crédito de 49,97 ms. As métricas pertencem àquela execução em ambiente de CI, não representam desempenho de produção. Uma execução negativa remota violou propositalmente o threshold de iterações (`count>1` com uma iteração), retornando código k6 99 e fazendo o workflow falhar. O threshold artificial foi removido.

## Integração contínua e proteção da branch

### Workflows

| Workflow | Disparo | Verificação |
| --- | --- | --- |
| [`qualidade-java.yml`](.github/workflows/qualidade-java.yml) | Push em `main`, PR com destino `main`, execução manual | Java 17, testes completos, JaCoCo, Allure e artefatos |
| [`performance-k6.yml`](.github/workflows/performance-k6.yml) | Execução manual | Empacota e inicia a aplicação no runner, seleciona perfil k6 e publica resultados |

O job de qualidade utiliza Ubuntu 24.04, Java 17, Chrome em modo headless e a tarefa `clean check`. O parâmetro manual `paralelo` é booleano e inicia como `false`. A validação do Gradle Wrapper precede o build; as referências a GitHub Actions estão fixadas por SHA de commit, as permissões são `contents: read` e o checkout não preserva credenciais. O Wrapper possui checksum da distribuição e foi validado após a atualização.

O workflow k6 seleciona `smoke`, `load`, `stress`, `spike`, `soak` ou `all`, utiliza uma aplicação local em `127.0.0.1:8080`, verifica o health antes e depois dos cenários e disponibiliza os relatórios. Em `all`, os cinco perfis são executados em sequência. Um cenário com threshold violado produz falha no workflow, preservando a publicação dos relatórios quando possível. O Smoke foi validado positiva e negativamente no GitHub Actions; o workflow definitivo, que passou a usar somente acionamento manual e referências por SHA, será revalidado após sua integração à branch padrão.

### Artefatos de CI

| Workflow | Artefatos previstos |
| --- | --- |
| Qualidade | `relatorios-junit`, `relatorios-jacoco`, `allure-results`, `allure-report`, `evidencias-falhas` (quando houver), `problemas-gradle` (quando houver) |
| Performance | `relatorios-performance-k6` |

A retenção configurada é de **14 dias**. A publicação é tentada mesmo em caso de falha, desde que o workflow não seja cancelado e os arquivos tenham sido gerados. O Allure Report é produzido quando há resultados; os relatórios Cucumber são gerados localmente pelo runner e não têm um artefato dedicado no workflow atual.

Para consultar os relatórios, abra a aba **Actions**, selecione o workflow e a execução desejada, baixe os artefatos e extraia os ZIPs preservando a estrutura. A ausência de screenshot em uma execução sem falhas é esperada.

### Proteção da branch e validações negativas

O ruleset `Protect main - Quality Gate` está configurado como ativo: requer PR, resolução de conversas, branch atualizada e aprovação do check `Testes automatizados e qualidade - Java 17`, com origem GitHub Actions. Não possui exceções de bypass, bloqueia force push e deleção da branch protegida. O número de aprovações manuais exigido é zero, por se tratar de um projeto individual; isso não dispensa o check obrigatório.

| Validação negativa | Resultado observado |
| --- | --- |
| JUnit — falha controlada | CI falhou com 1 teste propositalmente reprovado e artefatos disponíveis |
| JaCoCo — limite de instruções elevado | CI falhou por cobertura insuficiente mesmo com 110 testes aprovados |
| k6 — threshold impossível no Smoke | Workflow falhou com o código k6 99 |
| PR com check obrigatório reprovado | Merge bloqueado; [PR nº 2](https://github.com/LeticiaGBrito/qa-credito-web-java/pull/2) fechado sem integração |

As alterações artificiais e as branches de validação foram removidas do fluxo de desenvolvimento. O resultado positivo não garante ausência de defeitos. O workflow de performance e o SonarQube local **não são checks obrigatórios** desse ruleset.

## Aplicação local e API

### Executar manualmente

```powershell
.\gradlew.bat run
```

No Linux, use `./gradlew run`. O servidor permanece em execução até `Ctrl+C`.

| Método | Endpoint local | Finalidade |
| --- | --- | --- |
| GET | [/simulador](http://127.0.0.1:8080/simulador) | Interface HTML |
| GET | [/health](http://127.0.0.1:8080/health) | Disponibilidade da aplicação |
| POST | `/analises-credito` | Analisar uma solicitação fictícia |
| GET | [/docs](http://127.0.0.1:8080/docs) ou `/docs/` | Swagger UI |
| GET | [/openapi.json](http://127.0.0.1:8080/openapi.json) | Especificação OpenAPI |

A raiz `/` retorna HTTP 404. A API tem especificação OpenAPI 3.1.0, com versão da API 1.0.0. O Swagger UI utiliza recursos de CDN; o navegador precisa de internet para carregá-los. O OpenAPI é mantido manualmente e deve refletir alterações no contrato e nos exemplos.

| Variável | Padrão / uso |
| --- | --- |
| `HOST` | `127.0.0.1` local; Docker usa `0.0.0.0` |
| `PORT` | `8080`, configurável para hospedagem |
| `HEADLESS` | `false` na execução local dos testes; `true` no CI |

A suíte automatizada inicia sua própria instância local, com porta disponível, sem depender da execução manual via `run`.

### Regras de negócio fictícias

| Critério | Regra |
| --- | --- |
| Idade | Inteiro de 0 a 120 para uma entrada válida; mínimo de 18 para aprovação |
| Renda mensal | Positiva e com até duas casas decimais; mínimo de R$ 2.000,00 para aprovação |
| Valor solicitado | Positivo, até duas casas decimais e no máximo cinco vezes a renda para aprovação |

Os campos são obrigatórios. A interface aceita vírgula ou ponto decimal, sem separadores de milhares. Na API, envie números JSON com ponto decimal. Quando vários critérios de aprovação falham, os motivos são retornados juntos. Dados válidos que não satisfazem uma regra de negócio retornam HTTP 200 com status `REPROVADO`; entradas inválidas retornam HTTP 400.

Exemplo em PowerShell (dados fictícios):

```powershell
Invoke-RestMethod -Uri "http://127.0.0.1:8080/analises-credito" -Method Post -ContentType "application/json" -Body '{"idade":30,"rendaMensal":5000,"valorSolicitado":1000}' | ConvertTo-Json -Depth 10
```

Resposta esperada:

```json
{
  "status": "APROVADO",
  "motivos": []
}
```

Com idade igual a 17 e os demais valores iguais:

```json
{
  "status": "REPROVADO",
  "motivos": ["Solicitante deve ter pelo menos 18 anos."]
}
```

### Respostas HTTP

| Código | Situação |
| --- | --- |
| 200 | Página, documentação, disponibilidade ou análise retornada |
| 400 | JSON ou dados inválidos |
| 404 | Endpoint inexistente |
| 405 | Método não permitido |
| 413 | Corpo da requisição acima de 65.536 bytes |
| 415 | Content-Type não aceito |
| 500 | Recurso de documentação não encontrado na aplicação |

Os erros tratados pelo servidor usam o campo `erro`. O endpoint `/health` retorna `{"status":"UP"}`; ele informa disponibilidade HTTP e não verifica banco de dados ou serviços externos. No Swagger, expanda `POST /analises-credito`, use **Try it out**, informe dados fictícios, clique em **Execute** e confira o código HTTP e o corpo. A interface Swagger foi conferida manualmente; não há automação E2E dedicada à sua interface visual.

## Docker e hospedagem no Render

O Dockerfile possui build multi-stage com JDK 17 na compilação e JRE 17 no runtime. O build executa `installDist`, a distribuição inclui a aplicação e suas dependências, e o runtime executa `credito.CreditoWebApplication` com usuário e grupo sem privilégios de root (UID/GID 10001). O `.dockerignore` exclui caches, relatórios, arquivos `.env` e outros arquivos locais.

### Construir e validar a imagem local

Exemplo de execução local, com a porta do host 18080 para evitar conflitos com a porta padrão do Gradle:

```powershell
docker build --pull --no-cache -t qa-credito-web-java:local .
docker run -d --name qa-credito-web-java-local -p 127.0.0.1:18080:8080 qa-credito-web-java:local
docker exec qa-credito-web-java-local id
Invoke-RestMethod -Uri "http://127.0.0.1:18080/health"
```

Com o contêiner em execução, acesse [simulador](http://127.0.0.1:18080/simulador), [Swagger](http://127.0.0.1:18080/docs) e [OpenAPI](http://127.0.0.1:18080/openapi.json). Para conferir o estado e os logs:

```powershell
docker inspect qa-credito-web-java-local --format 'Status={{.State.Status}} | RestartCount={{.RestartCount}} | OOMKilled={{.State.OOMKilled}}'
docker logs qa-credito-web-java-local
```

Ao terminar, pare somente o contêiner de aplicação criado no exemplo:

```powershell
docker stop qa-credito-web-java-local
```

Se quiser recriá-lo com o mesmo nome futuramente, remova apenas esse contêiner parado com `docker rm qa-credito-web-java-local`. Não é necessário remover a imagem nem interromper o SonarQube.

A imagem da revisão `d2b5f43` foi reconstruída sem cache de compilação, validada com UID/GID 10001 e submetida a conferências de API, interface Web, Swagger e OpenAPI. O contêiner permaneceu sem reinicializações inesperadas nem OOM durante a validação funcional. O `/health` foi consultado pela aplicação; não há declaração `HEALTHCHECK` nativa no Dockerfile atual.

### Fluxo CI/CD

```mermaid
flowchart TD
    FEATURE[Branch de desenvolvimento] --> PR[Pull Request para main]
    PR --> CI[GitHub Actions: testes e JaCoCo]
    CI -->|Check aprovado e regras atendidas| MERGE[Merge autorizado]
    CI -->|Falha| BLOCK[Merge bloqueado]
    MERGE --> MAINCI[CI na main]
    MAINCI -->|Checks aprovados| RENDER[Auto-Deploy no Render]
    MAINCI -->|Falha| WAIT[Corrigir antes de publicar]
    RENDER --> HEALTH[Health e smoke funcional da versão pública]
```

Configuração conferida no Render: origem GitHub, branch `main`, runtime Docker, Dockerfile na raiz, contexto `.` e `Auto-Deploy: After CI Checks Pass`. O health check do Render aponta para `/health`. O Render é configurado para construir a imagem após os checks de CI na branch vinculada; o workflow não contém Deploy Hook nem credencial de deploy. O PR de desenvolvimento não publica alterações na demonstração ligada à `main` antes da integração. O deploy inicial e deploys automáticos anteriores foram verificados; a nova versão da automação será validada após o próximo merge e deploy. A publicação não substitui a verificação pós-deploy dos endpoints.

## Limites e escopo atual

- Projeto educacional, sem dados reais, autenticação, banco de dados ou integração financeira externa.
- Automação Web validada com Chrome, não uma matriz completa de navegadores e dispositivos.
- Testes de performance executados em ambiente controlado; não representam SLA, capacidade ou benchmark de produção.
- Sem campanha específica de acessibilidade, pentest ou SCA. O SonarQube local é uma análise estática do escopo configurado.
- Os testes automatizados não dependem do Render, nem validam automaticamente a demonstração pública após cada deploy.
- O OpenAPI é mantido manualmente e não expressa todas as particularidades da precisão decimal e das regras de negócio do servidor.
- A disponibilidade do Swagger visual depende da CDN; a captura de evidências depende de um navegador disponível.
- A retenção de artefatos de CI é limitada; arquivos gerados são armazenados fora do código-fonte.
- A hospedagem gratuita pode ficar inativa e apresentar maior latência na primeira requisição.
- Testes aprovados e cobertura elevada não demonstram ausência de defeitos nem cobertura total.

## Autora

Letícia Gonçalves Garcia — QA Sênior / Quality Engineer

[Portfólio](https://leticiagbrito.github.io/) · [GitHub](https://github.com/LeticiaGBrito)
