# ADR-0003: Maven multimódulo com núcleo em Java puro

- **Status:** Aceita
- **Data:** 2026-12-29

> Documento público. Não inclua dados sensíveis nem informações internas de empresas. Veja [`CONTRIBUTING.md`](../../CONTRIBUTING.md).

## Contexto

O roadmap pede um núcleo sem Spring (etapa 2), um starter Spring Boot (etapa 3), talvez um módulo ONNX opcional (etapa 4) e artefatos no Maven Central (etapa 5). O benchmark precisa ler arquivos e imprimir tabelas, o que não é papel do núcleo.

## Decisão

Um projeto Maven multimódulo, Java 25, com o Maven Wrapper. O módulo `core` é Java puro, sem dependência em tempo de execução, e expõe a porta `Verifier`. Cada integração (benchmark, starter, modelo local) é um módulo separado que depende do `core`, nunca o contrário. Uma regra ArchUnit no `core` garante que ele só usa o JDK.

## Alternativas consideradas

- **Gradle:** funciona igual, mas o Maven é o padrão mais comum para publicar no Central e não pede script de build.
- **Módulo único com pacotes:** mais simples hoje, mas quem usasse o núcleo levaria junto as dependências do benchmark e do starter.

## Consequências

- O núcleo é testado só com testes unitários, em milissegundos.
- Quem usa sem Spring depende de um único jar sem dependências.
- Cada módulo novo precisa entrar no `pom.xml` raiz.

## Quando revisar

Se o núcleo precisar de uma biblioteca de terceiros, por exemplo para normalizar texto.
