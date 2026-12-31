# semantic-cache-verifier

Leia o [ROADMAP.md](ROADMAP.md) e o índice [docs/adr/README.md](docs/adr/README.md) antes de mudar algo. Não reabra decisão registrada em ADR: proponha um ADR novo. O repo é público: siga o [CONTRIBUTING.md](CONTRIBUTING.md).

## Comandos

- Gate (antes de declarar pronto): `./mvnw -q verify` na raiz. Inclui a regra ArchUnit do `core`.
- Benchmark: `./benchmark.sh` imprime a tabela no conjunto de desenvolvimento; `--erros` lista os pares errados. `--teste-final` só para medir critério de saída de etapa.
- Revisão do modo sombra: `./revisao.sh sortear` e `./revisao.sh avaliar` (ADR-0004). Dados reais nunca entram no repo.
- TIA: `./mvnw -q test -pl core -Dtest='<Classe>Test'` roda uma classe só.

## Git

- Uma feature branch por mudança coerente, rebase sobre `main` e integração com `git merge --ff-only`. Nada de merge commit.
