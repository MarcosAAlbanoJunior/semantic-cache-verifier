# Roadmap

Verificador de cache semântico em português do Brasil, para a JVM. Recebe duas perguntas e responde se a resposta de uma pode ser reaproveitada para a outra.

> **Repositório público e open source.** Não inclua dados pessoais, credenciais nem informações de empregadores ou clientes. Veja [`CONTRIBUTING.md`](CONTRIBUTING.md).

As etapas avançam por critério de saída, não por data. As decisões e seus motivos ficam em [`docs/adr`](docs/adr).

## 1. Benchmark

- [x] Ampliar os 90 pares iniciais para cerca de 400, no domínio de suporte de e-commerce
- [ ] Incluir pares escritos por outras pessoas, sempre com situações fictícias
- [x] Separar 30% dos pares como teste final, sem consultá-los durante o desenvolvimento
- [x] Registrar a linha de base com o Kmemo ([resultados](docs/resultados.md))

**Critério de saída:** um comando gera a tabela de resultados.

## 2. Regras em Java 25

- [x] Núcleo sem dependência de Spring
- [x] Resultado com motivo: aprovada ou rejeitada, e por qual regra
- [x] Regras de negação, tempo, ação oposta e números, e também de troca de termo, direção, condição acrescentada e troca pontual ([resultados](docs/resultados.md))

**Critério de saída:** empatar ou superar o Kmemo com vocabulário português no conjunto de teste final.

## 3. Integração

- [x] Starter Spring Boot ([como usar](spring-boot-starter/README.md))
- [x] Modo sombra: registra a decisão sem alterar a resposta
- [x] Decisões visíveis no trace do OpenTelemetry, sem o texto das perguntas por padrão

**Critério de saída:** cerca de 100 decisões reais revisadas fora do repositório, dentro do limite de falsas aprovações do [ADR-0004](docs/adr/0004-limite-de-falsas-aprovacoes.md).

## 4. Modelo local (condicional)

- [ ] Avaliar um modelo ONNX nos casos que as regras deixam passar
- [ ] Medir latência p95 e memória na JVM

**Critério de entrada no projeto:** cortar pelo menos metade das falsas aprovações restantes, com perda pequena de paráfrases. Se entrar, será um módulo opcional.

## 5. Publicação

- [ ] README com resultados, comparação e erros conhecidos
- [ ] Artefatos no Maven Central
- [ ] Dataset público

## Fora do escopo

- Armazenar respostas ou substituir a biblioteca de cache
- Perguntas que dependem do usuário ou do histórico da conversa
- Outros idiomas
