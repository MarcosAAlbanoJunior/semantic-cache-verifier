#!/usr/bin/env bash
# Gera a tabela de resultados do benchmark. Rode da raiz do repo.
#   ./benchmark.sh                 conjunto de desenvolvimento
#   ./benchmark.sh --teste-final   conjunto de teste final (só para critério de saída)
#   ./benchmark.sh --erros         lista os pares errados dos verificadores Java (no teste final, só ids)
#   ./benchmark.sh --arquivo <jsonl> [--por-perfil]   mede outro arquivo, com uma linha por perfil
# Inclui a linha de base do Kmemo se benchmark/kmemo/.venv existir (veja benchmark/kmemo/avaliar.py).
set -euo pipefail
cd "$(dirname "$0")"
./mvnw -q -B -pl benchmark -am package -DskipTests 2>&1 | grep -v '^SLF4J' || true
java -jar benchmark/target/benchmark.jar "$@"
if [[ " $* " != *" --erros "* && -x benchmark/kmemo/.venv/bin/python ]]; then
  benchmark/kmemo/.venv/bin/python benchmark/kmemo/avaliar.py --sem-cabecalho "$@"
fi
